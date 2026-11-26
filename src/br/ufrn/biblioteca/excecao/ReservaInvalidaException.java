package br.ufrn.biblioteca.excecao;

public class ReservaInvalidaException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public ReservaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
