package br.ufrn.biblioteca.modelo;

public class Aluno extends Leitor {

    private static final long serialVersionUID = 1L;

    private final String matricula;
    private String curso;
    private boolean vinculoAtivo;

    public Aluno(int id, String nome, String login, String senha, String matricula, String curso) {
        this(id, nome, login, senha, matricula, curso, true);
    }

    public Aluno(int id, String nome, String login, String senha, String matricula, String curso,
                 boolean vinculoAtivo) {
        super(id, nome, login, senha);
        this.matricula = matricula;
        this.curso = curso;
        this.vinculoAtivo = vinculoAtivo;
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
        return vinculoAtivo;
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

    public boolean isVinculoAtivo() {
        return vinculoAtivo;
    }

    public void setVinculoAtivo(boolean vinculoAtivo) {
        this.vinculoAtivo = vinculoAtivo;
    }

    @Override
    public String toString() {
        String situacao = vinculoAtivo ? "vínculo ativo" : "sem vínculo";
        return super.toString() + " - Aluno de " + curso + ", matrícula " + matricula + ", " + situacao;
    }
}
