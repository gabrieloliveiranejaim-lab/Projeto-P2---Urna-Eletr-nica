package gui;

// As caixas de mensagem do programa. Os erros aparecem numa caixa e o programa continua.
public interface Avisos {

    void erro(String mensagem);

    void aviso(String mensagem);

    void informacao(String mensagem);

    boolean confirmar(String pergunta);
}
