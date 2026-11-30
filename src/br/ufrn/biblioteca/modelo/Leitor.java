package br.ufrn.biblioteca.modelo;

public class Leitor extends Pessoa {

    private static final long serialVersionUID = 1L;

    public Leitor(int id, String nome, String cpf, String endereco, String siape, Vinculo vinculo) {
        super(id, nome, cpf, endereco, siape, vinculo);
    }
    public int getLimiteEmprestimos() {
        return getVinculo().getLimiteEmprestimos();
    }
    public int getPrazoDias() {
        return getVinculo().getPrazoDias();
    }
    public int getMaxRenovacoes() {
        return getVinculo().getMaxRenovacoes();
    }
    public boolean podeEmprestar() {
        return getVinculo().podeEmprestar();
    }
    public boolean podeLevarTrabalhoAcademico() {
        return getVinculo().podeLevarTrabalhoAcademico();
    }
}
