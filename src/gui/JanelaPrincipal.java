package gui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import modelo.Eleitor;
import modelo.Urna;
import servico.Sistema;

// A janela do programa. Mostra uma tela de cada vez (menu, cadastros, identificação,
// votação e apuração) e mostra as caixas de mensagem.
public class JanelaPrincipal extends JFrame implements Navegador, Avisos {

    private static final long serialVersionUID = 1L;

    private final Sistema sistema;
    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);

    private final PainelCadastros cadastros;
    private final PainelIdentificacao identificacao;
    private final PainelVotacao votacao;
    private final PainelApuracao apuracao;

    public JanelaPrincipal(Sistema sistema) {
        super("Urna Eletrônica");
        this.sistema = sistema;

        cadastros = new PainelCadastros(sistema, this, this);
        identificacao = new PainelIdentificacao(sistema, this, this);
        votacao = new PainelVotacao(sistema, this, this);
        apuracao = new PainelApuracao(sistema, this, this);

        conteudo.add(new PainelMenu(this, this::sair), "menu");
        conteudo.add(cadastros, "cadastros");
        conteudo.add(identificacao, "identificacao");
        conteudo.add(votacao, "votacao");
        conteudo.add(apuracao, "apuracao");
        setContentPane(conteudo);

        setPreferredSize(new Dimension(860, 620));
        pack();
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });
    }

    private void sair() {
        sistema.fechar();   // fecha a conexão com o banco
        dispose();
    }

    // ---------- Navegador ----------

    @Override
    public void mostrarMenu() {
        cartas.show(conteudo, "menu");
    }

    @Override
    public void mostrarCadastros(int aba) {
        cadastros.atualizar(aba);
        cartas.show(conteudo, "cadastros");
    }

    @Override
    public void mostrarIdentificacao() {
        identificacao.atualizar();
        cartas.show(conteudo, "identificacao");
    }

    @Override
    public void mostrarVotacao(Urna urna, Eleitor eleitor) {
        votacao.iniciar(urna, eleitor);
        cartas.show(conteudo, "votacao");
    }

    @Override
    public void mostrarApuracao() {
        apuracao.atualizar();
        cartas.show(conteudo, "apuracao");
    }

    // ---------- Avisos (caixas de mensagem) ----------

    @Override
    public void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void informacao(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public boolean confirmar(String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(this, pergunta, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }
}
