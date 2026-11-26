package br.ufrn.biblioteca.excecao;

public class LoginInvalidoException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public LoginInvalidoException(String mensagem) {
        super(mensagem);
    }
}
