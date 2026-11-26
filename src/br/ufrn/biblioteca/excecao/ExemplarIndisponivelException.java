package br.ufrn.biblioteca.excecao;

public class ExemplarIndisponivelException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public ExemplarIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
