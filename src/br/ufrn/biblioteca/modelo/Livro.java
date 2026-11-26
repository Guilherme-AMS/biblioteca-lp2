package br.ufrn.biblioteca.modelo;

import java.math.BigDecimal;

public class Livro extends Material {

    private static final long serialVersionUID = 1L;

    private final String isbn;
    private String editora;
    private int edicao;

    public Livro(int id, String titulo, int ano, String isbn, String editora, int edicao) {
        super(id, titulo, ano);
        this.isbn = isbn;
        this.editora = editora;
        this.edicao = edicao;
    }

    @Override
    public int getPrazoMaximo() {
        return 30;
    }

    @Override
    public BigDecimal getMultaDiaria() {
        return new BigDecimal("1.00");
    }

    public String getIsbn() {
        return isbn;
    }

    public String getEditora() {
        return editora;
    }

    public void setEditora(String editora) {
        this.editora = editora;
    }

    public int getEdicao() {
        return edicao;
    }

    public void setEdicao(int edicao) {
        this.edicao = edicao;
    }

    @Override
    public String toString() {
        return super.toString() + " - Livro, " + edicao + "ª ed., " + editora + ", ISBN " + isbn;
    }
}
