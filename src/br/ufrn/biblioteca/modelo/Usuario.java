package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.Perfil;

import java.io.Serializable;

public abstract class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private final String login;
    private String senha;

    public Usuario(int id, String nome, String login, String senha) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
    }

    public boolean confereSenha(String senhaDigitada) {
        return senha.equals(senhaDigitada);
    }

    public abstract Perfil getPerfil();

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public String toString() {
        return id + " - " + nome + " (" + getPerfil().getDescricao() + ", login: " + login + ")";
    }
}
