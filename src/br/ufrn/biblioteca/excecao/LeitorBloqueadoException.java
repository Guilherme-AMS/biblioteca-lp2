package br.ufrn.biblioteca.excecao;

public class LeitorBloqueadoException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public LeitorBloqueadoException(String mensagem) {
        super(mensagem);
    }
}
