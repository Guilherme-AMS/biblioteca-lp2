package br.ufrn.biblioteca.excecao;

public class LimiteEmprestimosException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public LimiteEmprestimosException(String mensagem) {
        super(mensagem);
    }
}
