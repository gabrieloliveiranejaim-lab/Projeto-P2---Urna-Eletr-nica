package gui;

import modelo.Eleitor;
import modelo.Urna;

// Como uma tela pede para ir para outra. Quem implementa é a janela principal.
public interface Navegador {

    void mostrarMenu();

    void mostrarCadastros(int aba);

    void mostrarIdentificacao();

    void mostrarVotacao(Urna urna, Eleitor eleitor);

    void mostrarApuracao();
}
