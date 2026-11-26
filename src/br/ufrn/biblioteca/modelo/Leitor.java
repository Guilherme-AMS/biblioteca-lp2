package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.Perfil;

public abstract class Leitor extends Usuario {

    private static final long serialVersionUID = 1L;

    public Leitor(int id, String nome, String login, String senha) {
        super(id, nome, login, senha);
    }

    public abstract int getLimiteEmprestimos();

    public abstract int getPrazoDias();

    public abstract int getMaxRenovacoes();

    public boolean podeEmprestar() {
        return true;
    }

    public boolean podeLevarTrabalhoAcademico() {
        return false;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.LEITOR;
    }
}
