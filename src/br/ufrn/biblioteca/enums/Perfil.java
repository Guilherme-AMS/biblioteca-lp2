package br.ufrn.biblioteca.enums;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    BIBLIOTECARIO("Bibliotecário"),
    LEITOR("Leitor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
