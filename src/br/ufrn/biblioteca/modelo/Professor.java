package br.ufrn.biblioteca.modelo;

public class Professor extends Leitor {

    private static final long serialVersionUID = 1L;

    private final String siape;
    private String departamento;

    public Professor(int id, String nome, String login, String senha, String siape, String departamento) {
        super(id, nome, login, senha);
        this.siape = siape;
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

    public String getSiape() {
        return siape;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public String toString() {
        return super.toString() + " - Professor do " + departamento + ", SIAPE " + siape;
    }
}
