package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.TipoTrabalho;

import java.math.BigDecimal;

public class TrabalhoAcademico extends Material {

    private static final long serialVersionUID = 1L;

    private TipoTrabalho tipo;
    private String orientador;

    public TrabalhoAcademico(int id, String titulo, int ano, TipoTrabalho tipo, String orientador) {
        super(id, titulo, ano);
        this.tipo = tipo;
        this.orientador = orientador;
    }

    @Override
    public int getPrazoMaximo() {
        return 15;
    }

    @Override
    public BigDecimal getMultaDiaria() {
        return new BigDecimal("1.50");
    }

    @Override
    public boolean permiteEmprestimo(Leitor leitor) {
        return leitor.podeLevarTrabalhoAcademico();
    }

    public TipoTrabalho getTipo() {
        return tipo;
    }

    public String getOrientador() {
        return orientador;
    }

    public void setOrientador(String orientador) {
        this.orientador = orientador;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + tipo.getDescricao() + ", orientação de " + orientador;
    }
}
