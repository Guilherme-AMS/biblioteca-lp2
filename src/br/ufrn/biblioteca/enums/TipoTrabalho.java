package br.ufrn.biblioteca.enums;

public enum TipoTrabalho {
    TCC("TCC"),
    DISSERTACAO("Dissertação"),
    TESE("Tese");

    private final String descricao;

    TipoTrabalho(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
