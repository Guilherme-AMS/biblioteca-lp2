package br.ufrn.biblioteca.excecao;

public class RenovacaoNaoPermitidaException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public RenovacaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
