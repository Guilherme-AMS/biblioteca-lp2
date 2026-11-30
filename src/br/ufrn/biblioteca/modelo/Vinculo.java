package br.ufrn.biblioteca.modelo;

import java.io.Serializable;


// O vínculo é o papel da classe Pessoa na Biblioteca, facilitando a definição das regras de empréstimo.
  
public abstract class Vinculo implements Serializable {

    private static final long serialVersionUID = 1L;

    public abstract int getLimiteEmprestimos();

    public abstract int getPrazoDias();

    public abstract int getMaxRenovacoes();

    public boolean podeEmprestar() {
        return true;
    }

    public boolean podeLevarTrabalhoAcademico() {
        return false;
    }
}
