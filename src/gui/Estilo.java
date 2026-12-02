package gui;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import modelo.Urna;

// Ajudas para as telas ficarem com o mesmo visual.
final class Estilo {

    static final Font FONTE = new Font("SansSerif", Font.PLAIN, 15);
    static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 15);
    static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 26);

    private Estilo() {
    }

    static JLabel titulo(String texto) {
        JLabel rotulo = new JLabel(texto, SwingConstants.CENTER);
        rotulo.setFont(FONTE_TITULO);
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        return rotulo;
    }

    static JLabel rotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(FONTE);
        return rotulo;
    }

    static JButton botao(String texto, String nome) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_NEGRITO);
        botao.setName(nome);
        return botao;
    }

    static JTextField campo(int colunas, String nome) {
        JTextField campo = new JTextField(colunas);
        campo.setFont(FONTE);
        campo.setName(nome);
        return campo;
    }

    // Uma linha de formulário: rótulo à esquerda, campo à direita.
    static void linha(JPanel formulario, int numeroDaLinha, String texto, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = numeroDaLinha;
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        formulario.add(rotulo(texto), c);

        c.gridx = 1;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(campo, c);
    }

    static JPanel formulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return formulario;
    }

    static JComboBox<Urna> comboDeUrnas(String nome) {
        JComboBox<Urna> combo = new JComboBox<>();
        combo.setFont(FONTE);
        combo.setName(nome);
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean comFoco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, comFoco);
                if (valor instanceof Urna) {
                    Urna u = (Urna) valor;
                    setText("Urna " + u.getId() + " (seção " + u.getSecao() + ", "
                            + (u.isEncerrada() ? "encerrada" : "aberta") + ")");
                }
                return this;
            }
        });
        return combo;
    }

    // Recoloca as urnas no combo e tenta manter a que estava escolhida.
    static void preencherUrnas(JComboBox<Urna> combo, List<Urna> urnas) {
        Urna anterior = (Urna) combo.getSelectedItem();
        combo.removeAllItems();
        for (Urna u : urnas) {
            combo.addItem(u);
        }
        if (anterior != null) {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i).getId() == anterior.getId()) {
                    combo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
}
