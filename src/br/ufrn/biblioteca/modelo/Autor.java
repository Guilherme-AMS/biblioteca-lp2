package br.ufrn.biblioteca.modelo;

import java.io.Serializable;

public class Autor implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private String nacionalidade;

    public Autor(String nome, String nacionalidade) {
        this.nome = nome;
        this.nacionalidade = nacionalidade;
    }

    public String getNome() {
        return nome;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    @Override
    public String toString() {
        return nome + " (" + nacionalidade + ")";
    }
}
