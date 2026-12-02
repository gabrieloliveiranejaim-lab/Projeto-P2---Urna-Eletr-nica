package app;

import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import dao.BancoDados;
import gui.JanelaPrincipal;
import servico.Sistema;

// Ponto de partida do programa com telas.
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se não der, usa o visual padrão do Java
        }

        final Sistema sistema;
        try {
            // Na primeira execução o banco e as tabelas são criados.
            sistema = new Sistema(new BancoDados("banco/urna.db"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível abrir o banco de dados:\n" + e.getMessage()
                    + "\n\nConfira se o driver do SQLite (.jar) está na pasta driver.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new JanelaPrincipal(sistema).setVisible(true));
    }
}
