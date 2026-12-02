package servico;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dao.BancoDados;
import dao.Boletim;
import modelo.Candidato;
import modelo.Eleitor;
import modelo.EleitorJaVotouException;
import modelo.EleitorNaoEncontradoException;
import modelo.TipoVoto;
import modelo.Urna;
import modelo.UrnaEncerradaException;

// Camada de serviço: junta o modelo e o banco de dados.
// As telas só conversam com esta classe, nunca direto com o SQL.
public class Sistema {

    private final BancoDados banco;
    private final List<Eleitor> eleitores = new ArrayList<>();
    private final List<Candidato> candidatos = new ArrayList<>();
    private final List<Urna> urnas = new ArrayList<>();

    public Sistema(BancoDados banco) throws SQLException {
        this.banco = banco;
        recarregar();
    }

    // Lê tudo do banco e coloca nas listas. Também é usado quando uma gravação falha,
    // para a memória voltar a ser igual ao que está gravado.
    public void recarregar() throws SQLException {
        eleitores.clear();
        candidatos.clear();
        urnas.clear();
        banco.carregarTudo(eleitores, candidatos, urnas);
    }

    public void fechar() {
        banco.fechar();
    }

    public List<Eleitor> getEleitores() {
        return Collections.unmodifiableList(eleitores);
    }

    public List<Candidato> getCandidatos() {
        return Collections.unmodifiableList(candidatos);
    }

    public List<Urna> getUrnas() {
        return Collections.unmodifiableList(urnas);
    }

    // ---------- cadastros (RF2.1 e RF2.2) ----------
    // Dados inválidos ou repetidos lançam IllegalArgumentException (a mensagem vai para a tela).

    public Eleitor cadastrarEleitor(String nome, String cpf, String titulo) throws SQLException {
        Eleitor eleitor = new Eleitor(limpar(nome), limpar(cpf), limpar(titulo));
        verificarDocumentosLivres(eleitor.getCpf(), eleitor.getTituloEleitor());
        banco.salvarEleitor(eleitor);   // grava primeiro; se falhar, não entra na lista
        eleitores.add(eleitor);
        return eleitor;
    }

    public Candidato cadastrarCandidato(String nome, String cpf, String titulo,
                                        int numero, String cargo) throws SQLException {
        Candidato candidato = new Candidato(limpar(nome), limpar(cpf), limpar(titulo),
                numero, limpar(cargo));
        verificarDocumentosLivres(candidato.getCpf(), candidato.getTituloEleitor());
        if (buscarCandidato(numero) != null) {
            throw new IllegalArgumentException("Já existe um candidato com o número " + numero + ".");
        }
        banco.salvarCandidato(candidato);
        candidatos.add(candidato);
        eleitores.add(candidato);       // todo candidato também é eleitor
        return candidato;
    }

    public Urna cadastrarUrna(String secao, List<Candidato> escolhidos) throws SQLException {
        String secaoLimpa = limpar(secao);
        if (secaoLimpa.isEmpty()) {
            throw new IllegalArgumentException("A seção é obrigatória.");
        }
        if (escolhidos == null || escolhidos.isEmpty()) {
            throw new IllegalArgumentException("Escolha ao menos um candidato para a urna.");
        }
        Urna urna = new Urna(proximoIdUrna(), secaoLimpa, escolhidos);
        banco.salvarUrna(urna);
        urnas.add(urna);
        return urna;
    }

    // ---------- votação (RF2.3 e RF2.4) ----------

    // Tela de identificação: confere a urna, o cadastro do eleitor e o "já votou".
    public Eleitor iniciarVotacao(Urna urna, String tituloOuCpf)
            throws UrnaEncerradaException, EleitorNaoEncontradoException, EleitorJaVotouException {
        urna.verificarAberta();
        Eleitor eleitor = identificar(tituloOuCpf);
        eleitor.verificarSePodeVotar();
        return eleitor;
    }

    // Ordem de um voto: 1) o eleitor confere se pode votar; 2) a urna cria o voto;
    // 3) só então o eleitor é marcado; 4) voto e "já votou" são gravados juntos (RN2.5).
    // Número que não existe vira voto NULO (devolve o tipo para a tela avisar).
    public TipoVoto votarPorNumero(Urna urna, Eleitor eleitor, int numero)
            throws EleitorJaVotouException, UrnaEncerradaException, SQLException {
        eleitor.verificarSePodeVotar();
        Candidato candidato = urna.buscarPorNumero(numero);
        TipoVoto tipo = urna.votar(numero);
        eleitor.registrarVoto();
        gravarVoto(urna, eleitor, tipo, candidato);
        return tipo;
    }

    public void votarEmBranco(Urna urna, Eleitor eleitor)
            throws EleitorJaVotouException, UrnaEncerradaException, SQLException {
        eleitor.verificarSePodeVotar();
        urna.votarBranco();
        eleitor.registrarVoto();
        gravarVoto(urna, eleitor, TipoVoto.BRANCO, null);
    }

    private void gravarVoto(Urna urna, Eleitor eleitor, TipoVoto tipo, Candidato candidato)
            throws SQLException {
        try {
            banco.registrarVoto(urna, eleitor, tipo, candidato);
        } catch (SQLException e) {
            try {
                recarregar();   // a memória volta a ser igual ao banco
            } catch (SQLException e2) {
                e.addSuppressed(e2);
            }
            throw e;
        }
    }

    // ---------- encerramento e boletim (RF2.5 e RF2.6) ----------

    public void encerrarUrna(Urna urna) throws SQLException {
        if (!urna.isEncerrada()) {
            banco.encerrarUrna(urna.getId());   // grava primeiro no banco
            urna.encerrar();
        }
    }

    // Grava o boletim TXT e devolve o caminho do arquivo.
    public String gerarBoletim(Urna urna) throws IOException {
        return Boletim.gravar(urna);
    }

    // ---------- buscas ----------

    public Eleitor identificar(String tituloOuCpf) throws EleitorNaoEncontradoException {
        Eleitor eleitor = buscarEleitor(limpar(tituloOuCpf));
        if (eleitor == null) {
            throw new EleitorNaoEncontradoException(
                    "Título ou CPF '" + limpar(tituloOuCpf) + "' não cadastrado.");
        }
        return eleitor;
    }

    private Eleitor buscarEleitor(String tituloOuCpf) {
        for (Eleitor e : eleitores) {
            if (e.getTituloEleitor().equals(tituloOuCpf) || e.getCpf().equals(tituloOuCpf)) {
                return e;
            }
        }
        return null;
    }

    private Candidato buscarCandidato(int numero) {
        for (Candidato c : candidatos) {
            if (c.getNumero() == numero) {
                return c;
            }
        }
        return null;
    }

    private void verificarDocumentosLivres(String cpf, String titulo) {
        if (buscarEleitor(cpf) != null || buscarEleitor(titulo) != null) {
            throw new IllegalArgumentException("Já existe um eleitor com esse CPF ou título.");
        }
    }

    private int proximoIdUrna() {
        int maior = 0;
        for (Urna u : urnas) {
            if (u.getId() > maior) {
                maior = u.getId();
            }
        }
        return maior + 1;
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
