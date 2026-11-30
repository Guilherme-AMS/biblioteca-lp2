package br.ufrn.biblioteca.vinculos;

import br.ufrn.biblioteca.modelo.Vinculo;

public class VinculoAluno extends Vinculo {

    private static final long serialVersionUID = 1L;

    private final String matricula;
    private String curso;
    private boolean ativo;

    public VinculoAluno(String matricula, String curso) {
        this(matricula, curso, true);
    }

    public VinculoAluno(String matricula, String curso, boolean ativo) {
        this.matricula = matricula;
        this.curso = curso;
        this.ativo = ativo;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 3;
    }

    @Override
    public int getPrazoDias() {
        return 14;
    }

    @Override
    public int getMaxRenovacoes() {
        return 2;
    }

    // Aluno trancado ou formado continua cadastrado, mas não leva livro.
    @Override
    public boolean podeEmprestar() {
        return ativo;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        String situacao = ativo ? "vínculo ativo" : "sem vínculo";
        return "Aluno de " + curso + ", matrícula " + matricula + ", " + situacao;
    }
}
