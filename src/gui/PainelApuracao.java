package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import modelo.Candidato;
import modelo.Urna;
import servico.Sistema;

// Tela de apuração: encerra a urna, mostra os votos de cada candidato, brancos, nulos,
// total geral, a porcentagem e o vencedor (RF2.5 e RF2.7), e gera o boletim TXT (RF2.6).
public class PainelApuracao extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final Sistema sistema;
    private final Avisos avisos;

    private final JComboBox<Urna> comboUrnas = Estilo.comboDeUrnas("apuracaoUrnas");
    private final DefaultTableModel tabela = new DefaultTableModel(
            new Object[] {"Candidato", "Votos", "%"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int coluna) {
            return coluna == 1 ? Integer.class : String.class;   // votos alinhados à direita
        }
    };
    private final JLabel textoVencedor = new JLabel(" ");
    private final JButton botaoEncerrar = Estilo.botao("Encerrar urna e apurar", "apuracaoEncerrar");
    private final JButton botaoBoletim = Estilo.botao("Gerar boletim (TXT)", "apuracaoBoletim");

    private boolean atualizando;

    public PainelApuracao(Sistema sistema, Navegador navegador, Avisos avisos) {
        this.sistema = sistema;
        this.avisos = avisos;

        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        add(Estilo.titulo("Apuração"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        JPanel escolha = new JPanel(new BorderLayout(10, 0));
        escolha.add(Estilo.rotulo("Urna:"), BorderLayout.WEST);
        escolha.add(comboUrnas, BorderLayout.CENTER);
        centro.add(escolha, BorderLayout.NORTH);

        JTable grade = new JTable(tabela);
        grade.setName("tabelaApuracao");
        grade.setFont(Estilo.FONTE);
        grade.setRowHeight(26);
        grade.getTableHeader().setFont(Estilo.FONTE_NEGRITO);
        JScrollPane rolagem = new JScrollPane(grade);
        rolagem.setColumnHeaderView(grade.getTableHeader());
        centro.add(rolagem, BorderLayout.CENTER);

        textoVencedor.setName("textoVencedor");
        textoVencedor.setFont(Estilo.FONTE_NEGRITO);
        centro.add(textoVencedor, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton voltar = Estilo.botao("Voltar", "apuracaoVoltar");
        voltar.addActionListener(e -> navegador.mostrarMenu());
        botaoEncerrar.addActionListener(e -> encerrar());
        botaoBoletim.addActionListener(e -> gerarBoletim());
        botoes.add(botaoEncerrar);
        botoes.add(botaoBoletim);
        botoes.add(voltar);
        add(botoes, BorderLayout.SOUTH);

        comboUrnas.addActionListener(e -> {
            if (!atualizando) {
                mostrar();
            }
        });
    }

    // Chamado pela janela antes de mostrar a tela.
    public void atualizar() {
        atualizando = true;
        Estilo.preencherUrnas(comboUrnas, sistema.getUrnas());
        atualizando = false;
        mostrar();
    }

    private void mostrar() {
        tabela.setRowCount(0);
        textoVencedor.setText(" ");
        Urna urna = (Urna) comboUrnas.getSelectedItem();

        if (urna == null) {
            textoVencedor.setText("Nenhuma urna cadastrada.");
            botaoEncerrar.setEnabled(false);
            botaoBoletim.setEnabled(false);
            return;
        }
        botaoEncerrar.setEnabled(!urna.isEncerrada());
        botaoBoletim.setEnabled(urna.isEncerrada());

        if (!urna.isEncerrada()) {
            textoVencedor.setText("Urna aberta. Encerre a urna para ver o resultado.");
            return;
        }

        Map<Candidato, Integer> resultado = urna.contabilizarVotos();
        for (Map.Entry<Candidato, Integer> linha : resultado.entrySet()) {
            tabela.addRow(new Object[] {linha.getKey().toString(), linha.getValue(),
                formatarPorcentagem(urna.percentualDe(linha.getKey()))});
        }
        tabela.addRow(new Object[] {"Brancos", urna.contarBrancos(), ""});
        tabela.addRow(new Object[] {"Nulos", urna.contarNulos(), ""});
        tabela.addRow(new Object[] {"TOTAL GERAL", urna.getTotalVotos(), ""});

        textoVencedor.setText(textoDoVencedor(urna, resultado));
    }

    private String textoDoVencedor(Urna urna, Map<Candidato, Integer> resultado) {
        List<Candidato> vencedores = urna.vencedores();
        if (vencedores.isEmpty()) {
            return "Nenhum voto válido: sem vencedor.";
        }
        if (vencedores.size() == 1) {
            Candidato vencedor = vencedores.get(0);
            return "Vencedor: " + vencedor + " com " + resultado.get(vencedor)
                    + " voto(s) (" + formatarPorcentagem(urna.percentualDe(vencedor)) + ")";
        }
        List<String> nomes = new ArrayList<>();
        for (Candidato c : vencedores) {
            nomes.add(c.toString());
        }
        return "Empate entre: " + String.join("; ", nomes);
    }

    private static String formatarPorcentagem(double valor) {
        return String.format(PT_BR, "%.1f%%", valor);
    }

    private void encerrar() {
        Urna urna = (Urna) comboUrnas.getSelectedItem();
        if (urna == null) {
            return;
        }
        if (!avisos.confirmar("Encerrar a urna " + urna.getId()
                + "? Depois disso ela não aceita mais votos.")) {
            return;
        }
        try {
            sistema.encerrarUrna(urna);
            atualizar();
        } catch (SQLException e) {
            avisos.erro("Não foi possível encerrar a urna: " + e.getMessage());
        }
    }

    private void gerarBoletim() {
        Urna urna = (Urna) comboUrnas.getSelectedItem();
        if (urna == null) {
            return;
        }
        try {
            String arquivo = sistema.gerarBoletim(urna);
            avisos.informacao("Boletim gravado em:\n" + arquivo);
        } catch (IOException e) {
            avisos.erro("Não foi possível gravar o boletim: " + e.getMessage());
        }
    }
}
