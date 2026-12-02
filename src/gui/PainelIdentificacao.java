package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import modelo.Eleitor;
import modelo.EleitorJaVotouException;
import modelo.EleitorNaoEncontradoException;
import modelo.Urna;
import modelo.UrnaEncerradaException;
import servico.Sistema;

// Tela de identificação do eleitor (título ou CPF).
public class PainelIdentificacao extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Sistema sistema;
    private final Navegador navegador;
    private final Avisos avisos;

    private final JComboBox<Urna> comboUrnas = Estilo.comboDeUrnas("comboUrnas");
    private final JTextField campoDocumento = Estilo.campo(24, "campoDocumento");

    public PainelIdentificacao(Sistema sistema, Navegador navegador, Avisos avisos) {
        this.sistema = sistema;
        this.navegador = navegador;
        this.avisos = avisos;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        add(Estilo.titulo("Identificação do eleitor"), BorderLayout.NORTH);

        JPanel form = Estilo.formulario();
        Estilo.linha(form, 0, "Urna:", comboUrnas);
        Estilo.linha(form, 1, "Título de eleitor ou CPF:", campoDocumento);
        add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton voltar = Estilo.botao("Voltar", "identificacaoVoltar");
        voltar.addActionListener(e -> navegador.mostrarMenu());
        JButton entrar = Estilo.botao("Entrar", "identificacaoEntrar");
        entrar.addActionListener(e -> entrar());
        botoes.add(voltar);
        botoes.add(entrar);
        add(botoes, BorderLayout.SOUTH);

        campoDocumento.addActionListener(e -> entrar());   // Enter também entra
    }

    // Chamado pela janela antes de mostrar a tela.
    public void atualizar() {
        Estilo.preencherUrnas(comboUrnas, sistema.getUrnas());
        campoDocumento.setText("");
    }

    private void entrar() {
        Urna urna = (Urna) comboUrnas.getSelectedItem();
        if (urna == null) {
            avisos.erro("Cadastre uma urna antes de votar.");
            return;
        }
        try {
            Eleitor eleitor = sistema.iniciarVotacao(urna, campoDocumento.getText());
            campoDocumento.setText("");
            navegador.mostrarVotacao(urna, eleitor);
        } catch (UrnaEncerradaException | EleitorNaoEncontradoException
                 | EleitorJaVotouException e) {
            avisos.erro(e.getMessage());   // o programa continua na mesma tela
        }
    }
}
