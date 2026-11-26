package br.ufrn.biblioteca.modelo;

import java.math.BigDecimal;

public class Periodico extends Material {

    private static final long serialVersionUID = 1L;

    private final String issn;
    private int volume;
    private int numero;

    public Periodico(int id, String titulo, int ano, String issn, int volume, int numero) {
        super(id, titulo, ano);
        this.issn = issn;
        this.volume = volume;
        this.numero = numero;
    }

    @Override
    public int getPrazoMaximo() {
        return 3;
    }

    @Override
    public BigDecimal getMultaDiaria() {
        return new BigDecimal("2.00");
    }

    // Periódico tem muita procura e prazo curto, então não se renova.
    @Override
    public boolean podeRenovar() {
        return false;
    }

    public String getIssn() {
        return issn;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    @Override
    public String toString() {
        return super.toString() + " - Periódico, v. " + volume + ", n. " + numero + ", ISSN " + issn;
    }
}
