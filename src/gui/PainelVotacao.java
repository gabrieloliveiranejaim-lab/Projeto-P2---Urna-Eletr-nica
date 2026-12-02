package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import modelo.Candidato;
import modelo.Eleitor;
import modelo.EleitorJaVotouException;
import modelo.TipoVoto;
import modelo.Urna;
import modelo.UrnaEncerradaException;
import servico.Sistema;

// Tela de votação (RF2.3 e RF2.4): campo do número, candidato escolhido na tela
// e os botões Confirma, Corrige e Branco.
public class PainelVotacao extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Sistema sistema;
    private final Navegador navegador;
    private final Avisos avisos;

    private final JLabel textoInfo = Estilo.rotulo(" ");
    private final JTextField campoNumero = Estilo.campo(8, "campoNumero");
    private final JLabel textoCandidato = new JLabel(" ", SwingConstants.CENTER);

    private Urna urna;
    private Eleitor eleitor;
    private boolean branco;

    public PainelVotacao(Sistema sistema, Navegador navegador, Avisos avisos) {
        this.sistema = sistema;
        this.navegador = navegador;
        this.avisos = avisos;

        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        add(Estilo.titulo("Votação"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(0, 1, 0, 10));
        centro.add(textoInfo);

        JPanel linhaNumero = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        linhaNumero.add(Estilo.rotulo("Número:"));
        campoNumero.setFont(Estilo.FONTE_TITULO);
        linhaNumero.add(campoNumero);
        centro.add(linhaNumero);

        textoCandidato.setName("textoCandidato");
        textoCandidato.setFont(Estilo.FONTE_TITULO);
        textoCandidato.setBorder(BorderFactory.createTitledBorder("Candidato escolhido"));
        centro.add(textoCandidato);
        add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton confirma = Estilo.botao("Confirma", "votacaoConfirma");
        confirma.addActionListener(e -> confirmar());
        JButton corrige = Estilo.botao("Corrige", "votacaoCorrige");
        corrige.addActionListener(e -> corrigir());
        JButton votoBranco = Estilo.botao("Branco", "votacaoBranco");
        votoBranco.addActionListener(e -> marcarBranco());
        JButton cancelar = Estilo.botao("Cancelar", "votacaoCancelar");
        cancelar.addActionListener(e -> navegador.mostrarMenu());
        botoes.add(confirma);
        botoes.add(corrige);
        botoes.add(votoBranco);
        botoes.add(cancelar);
        add(botoes, BorderLayout.SOUTH);

        // Enquanto o eleitor digita, a tela já mostra o candidato daquele número.
        campoNumero.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarCandidato();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarCandidato();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarCandidato();
            }
        });
    }

    // Chamado pela janela antes de mostrar a tela.
    public void iniciar(Urna urna, Eleitor eleitor) {
        this.urna = urna;
        this.eleitor = eleitor;
        textoInfo.setText("Urna " + urna.getId() + " (seção " + urna.getSecao()
                + ")   |   Eleitor: " + eleitor.getNome());
        corrigir();
    }

    // Corrige: apaga o que foi escolhido e deixa votar de novo.
    private void corrigir() {
        branco = false;
        campoNumero.setEnabled(true);
        campoNumero.setText("");
        atualizarCandidato();
        campoNumero.requestFocusInWindow();
    }

    // Branco: o voto em branco fica escolhido, mas só vale quando apertar Confirma.
    private void marcarBranco() {
        branco = true;
        campoNumero.setText("");
        campoNumero.setEnabled(false);
        atualizarCandidato();
    }

    private void atualizarCandidato() {
        if (urna == null) {
            return;
        }
        if (branco) {
            textoCandidato.setText("VOTO EM BRANCO");
            return;
        }
        String texto = campoNumero.getText().trim();
        if (texto.isEmpty()) {
            textoCandidato.setText("Digite o número do candidato");
            return;
        }
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            textoCandidato.setText("Digite apenas números");
            return;
        }
        Candidato candidato = urna.buscarPorNumero(numero);
        if (candidato == null) {
            textoCandidato.setText("Número inexistente: o voto será NULO");
        } else {
            textoCandidato.setText(candidato.getNome() + " - " + candidato.getCargo());
        }
    }

    private void confirmar() {
        try {
            if (branco) {
                sistema.votarEmBranco(urna, eleitor);
            } else {
                String texto = campoNumero.getText().trim();
                if (texto.isEmpty()) {
                    avisos.erro("Digite o número do candidato ou use o botão Branco.");
                    return;
                }
                int numero;
                try {
                    numero = Integer.parseInt(texto);
                } catch (NumberFormatException e) {
                    avisos.erro("Digite apenas números.");
                    return;
                }
                TipoVoto tipo = sistema.votarPorNumero(urna, eleitor, numero);
                if (tipo == TipoVoto.NULO) {
                    avisos.aviso("Número inexistente. O voto foi contado como NULO.");
                }
            }
            avisos.informacao("Voto registrado. Obrigado!");
            navegador.mostrarIdentificacao();   // pronto para o próximo eleitor
        } catch (EleitorJaVotouException | UrnaEncerradaException e) {
            avisos.erro(e.getMessage());
            navegador.mostrarMenu();
        } catch (SQLException e) {
            avisos.erro("Não foi possível gravar o voto: " + e.getMessage());
            navegador.mostrarMenu();
        }
    }
}
