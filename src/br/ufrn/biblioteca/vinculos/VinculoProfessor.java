package br.ufrn.biblioteca.vinculos;

import br.ufrn.biblioteca.modelo.Vinculo;

public class VinculoProfessor extends Vinculo {

    private static final long serialVersionUID = 1L;

    private String departamento;

    public VinculoProfessor(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 5;
    }

    @Override
    public int getPrazoDias() {
        return 30;
    }

    @Override
    public int getMaxRenovacoes() {
        return 3;
    }

    @Override
    public boolean podeLevarTrabalhoAcademico() {
        return true;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public String toString() {
        return "Professor do " + departamento;
    }
}
