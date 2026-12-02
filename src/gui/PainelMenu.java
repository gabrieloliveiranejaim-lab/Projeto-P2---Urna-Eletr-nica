package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

// Menu principal.
public class PainelMenu extends JPanel {

    private static final long serialVersionUID = 1L;

    public PainelMenu(Navegador navegador, Runnable sair) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        add(Estilo.titulo("Urna Eletrônica"), BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 12));
        botoes.setBorder(BorderFactory.createEmptyBorder(10, 160, 10, 160));

        JButton eleitor = Estilo.botao("Cadastrar eleitor", "menuEleitor");
        eleitor.addActionListener(e -> navegador.mostrarCadastros(PainelCadastros.ABA_ELEITOR));

        JButton candidato = Estilo.botao("Cadastrar candidato", "menuCandidato");
        candidato.addActionListener(e -> navegador.mostrarCadastros(PainelCadastros.ABA_CANDIDATO));

        JButton urna = Estilo.botao("Cadastrar urna", "menuUrna");
        urna.addActionListener(e -> navegador.mostrarCadastros(PainelCadastros.ABA_URNA));

        JButton votar = Estilo.botao("Votar", "menuVotar");
        votar.addActionListener(e -> navegador.mostrarIdentificacao());

        JButton encerrar = Estilo.botao("Encerrar urna / Apuração", "menuApuracao");
        encerrar.addActionListener(e -> navegador.mostrarApuracao());

        JButton fechar = Estilo.botao("Sair", "menuSair");
        fechar.addActionListener(e -> sair.run());

        botoes.add(eleitor);
        botoes.add(candidato);
        botoes.add(urna);
        botoes.add(votar);
        botoes.add(encerrar);
        botoes.add(fechar);
        add(botoes, BorderLayout.CENTER);
    }
}
