package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import modelo.Candidato;
import modelo.Urna;
import servico.Sistema;

// Cadastro de eleitores, candidatos e urnas (RF2.1 e RF2.2), em três abas.
public class PainelCadastros extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final int ABA_ELEITOR = 0;
    public static final int ABA_CANDIDATO = 1;
    public static final int ABA_URNA = 2;

    private final Sistema sistema;
    private final Avisos avisos;

    private final JTabbedPane abas = new JTabbedPane();

    private final JTextField eleitorNome = Estilo.campo(24, "eleitorNome");
    private final JTextField eleitorCpf = Estilo.campo(24, "eleitorCpf");
    private final JTextField eleitorTitulo = Estilo.campo(24, "eleitorTitulo");

    private final JTextField candidatoNome = Estilo.campo(24, "candidatoNome");
    private final JTextField candidatoCpf = Estilo.campo(24, "candidatoCpf");
    private final JTextField candidatoTitulo = Estilo.campo(24, "candidatoTitulo");
    private final JTextField candidatoNumero = Estilo.campo(24, "candidatoNumero");
    private final JTextField candidatoCargo = Estilo.campo(24, "candidatoCargo");

    private final JTextField urnaSecao = Estilo.campo(24, "urnaSecao");
    private final DefaultListModel<Candidato> candidatosDisponiveis = new DefaultListModel<>();
    private final JList<Candidato> listaCandidatos = new JList<>(candidatosDisponiveis);

    public PainelCadastros(Sistema sistema, Navegador navegador, Avisos avisos) {
        this.sistema = sistema;
        this.avisos = avisos;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        add(Estilo.titulo("Cadastros"), BorderLayout.NORTH);

        abas.setFont(Estilo.FONTE_NEGRITO);
        abas.setName("abas");
        abas.addTab("Eleitor", montarAbaEleitor());
        abas.addTab("Candidato", montarAbaCandidato());
        abas.addTab("Urna", montarAbaUrna());
        add(abas, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton voltar = Estilo.botao("Voltar", "cadastrosVoltar");
        voltar.addActionListener(e -> navegador.mostrarMenu());
        rodape.add(voltar);
        add(rodape, BorderLayout.SOUTH);
    }

    // Chamado pela janela antes de mostrar a tela.
    public void atualizar(int aba) {
        abas.setSelectedIndex(aba);
        candidatosDisponiveis.clear();
        for (Candidato c : sistema.getCandidatos()) {
            candidatosDisponiveis.addElement(c);
        }
    }

    private JPanel montarAbaEleitor() {
        JPanel form = Estilo.formulario();
        Estilo.linha(form, 0, "Nome:", eleitorNome);
        Estilo.linha(form, 1, "CPF:", eleitorCpf);
        Estilo.linha(form, 2, "Título de eleitor:", eleitorTitulo);

        JButton salvar = Estilo.botao("Salvar eleitor", "salvarEleitor");
        salvar.addActionListener(e -> salvarEleitor());
        Estilo.linha(form, 3, "", salvar);
        return form;
    }

    private JPanel montarAbaCandidato() {
        JPanel form = Estilo.formulario();
        Estilo.linha(form, 0, "Nome:", candidatoNome);
        Estilo.linha(form, 1, "CPF:", candidatoCpf);
        Estilo.linha(form, 2, "Título de eleitor:", candidatoTitulo);
        Estilo.linha(form, 3, "Número:", candidatoNumero);
        Estilo.linha(form, 4, "Cargo:", candidatoCargo);

        JButton salvar = Estilo.botao("Salvar candidato", "salvarCandidato");
        salvar.addActionListener(e -> salvarCandidato());
        Estilo.linha(form, 5, "", salvar);
        return form;
    }

    private JPanel montarAbaUrna() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.add(Estilo.rotulo("Seção (ex.: 0042):"), BorderLayout.WEST);
        topo.add(urnaSecao, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        listaCandidatos.setFont(Estilo.FONTE);
        listaCandidatos.setName("listaCandidatos");
        JPanel meio = new JPanel(new BorderLayout(0, 6));
        meio.add(Estilo.rotulo("Candidatos que concorrem nesta urna (use Ctrl para escolher vários):"),
                BorderLayout.NORTH);
        meio.add(new JScrollPane(listaCandidatos), BorderLayout.CENTER);
        painel.add(meio, BorderLayout.CENTER);

        JButton salvar = Estilo.botao("Salvar urna", "salvarUrna");
        salvar.addActionListener(e -> salvarUrna());
        JPanel baixo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        baixo.add(salvar);
        painel.add(baixo, BorderLayout.SOUTH);
        return painel;
    }

    private void salvarEleitor() {
        try {
            sistema.cadastrarEleitor(eleitorNome.getText(), eleitorCpf.getText(),
                    eleitorTitulo.getText());
            avisos.informacao("Eleitor cadastrado e gravado no banco.");
            eleitorNome.setText("");
            eleitorCpf.setText("");
            eleitorTitulo.setText("");
        } catch (IllegalArgumentException e) {
            avisos.erro(e.getMessage());
        } catch (SQLException e) {
            avisos.erro("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void salvarCandidato() {
        int numero;
        try {
            numero = Integer.parseInt(candidatoNumero.getText().trim());
        } catch (NumberFormatException e) {
            avisos.erro("O número do candidato deve ser um número inteiro.");
            return;
        }
        try {
            sistema.cadastrarCandidato(candidatoNome.getText(), candidatoCpf.getText(),
                    candidatoTitulo.getText(), numero, candidatoCargo.getText());
            avisos.informacao("Candidato cadastrado e gravado no banco.");
            candidatoNome.setText("");
            candidatoCpf.setText("");
            candidatoTitulo.setText("");
            candidatoNumero.setText("");
            candidatoCargo.setText("");
            atualizar(ABA_CANDIDATO);   // a lista da aba "Urna" passa a incluir o novo candidato
        } catch (IllegalArgumentException e) {
            avisos.erro(e.getMessage());
        } catch (SQLException e) {
            avisos.erro("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void salvarUrna() {
        List<Candidato> escolhidos = listaCandidatos.getSelectedValuesList();
        try {
            Urna urna = sistema.cadastrarUrna(urnaSecao.getText(), escolhidos);
            avisos.informacao("Urna " + urna.getId() + " cadastrada e gravada no banco.");
            urnaSecao.setText("");
            listaCandidatos.clearSelection();
        } catch (IllegalArgumentException e) {
            avisos.erro(e.getMessage());
        } catch (SQLException e) {
            avisos.erro("Erro no banco de dados: " + e.getMessage());
        }
    }
}
