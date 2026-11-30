package br.ufrn.biblioteca.vinculos;

import br.ufrn.biblioteca.modelo.Vinculo;

public class VinculoBibliotecario extends Vinculo {

    private static final long serialVersionUID = 1L;

    private String turno;

    public VinculoBibliotecario(String turno) {
        this.turno = turno;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 0;
    }

    @Override
    public int getPrazoDias() {
        return 0;
    }

    @Override
    public int getMaxRenovacoes() {
        return 0;
    }

    @Override
    public boolean podeEmprestar() {
        return false;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    @Override
    public String toString() {
        return "Servidor, turno " + turno;
    }
}
