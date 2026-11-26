package br.ufrn.biblioteca.excecao;

public class TransicaoEstadoInvalidaException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public TransicaoEstadoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
