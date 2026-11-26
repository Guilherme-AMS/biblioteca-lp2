package br.ufrn.biblioteca.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;

public abstract class Material implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String titulo;
    private int ano;
    private ArrayList<Autor> autores;

    public Material(int id, String titulo, int ano) {
        this.id = id;
        this.titulo = titulo;
        this.ano = ano;
        this.autores = new ArrayList<>();
    }

    public abstract int getPrazoMaximo();

    public abstract BigDecimal getMultaDiaria();

    public boolean podeRenovar() {
        return true;
    }

    public boolean permiteEmprestimo(Leitor leitor) {
        return true;
    }

    public void adicionarAutor(Autor autor) {
        autores.add(autor);
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public ArrayList<Autor> getAutores() {
        return autores;
    }

    private String nomesDosAutores() {
        String nomes = "";
        for (int i = 0; i < autores.size(); i++) {
            if (i > 0) {
                nomes += ", ";
            }
            nomes += autores.get(i).getNome();
        }
        return nomes;
    }

    @Override
    public String toString() {
        return id + " - " + titulo + " (" + ano + "), de " + nomesDosAutores();
    }
}
