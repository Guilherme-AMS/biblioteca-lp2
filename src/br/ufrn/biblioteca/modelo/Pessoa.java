package br.ufrn.biblioteca.modelo;

import java.io.Serializable;

public class Pessoa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private final String cpf;
    private String endereco;
    private final String siape;
    private Vinculo vinculo;

    // O siape só existe para os bibliotecários e professores; para os demais, NULL.
    public Pessoa(int id, String nome, String cpf, String endereco, String siape, Vinculo vinculo) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf.replaceAll("\\D", "");
        this.endereco = endereco;
        this.siape = siape;
        this.vinculo = vinculo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getCpfFormatado() {
        if (cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getSiape() {
        return siape;
    }

    public Vinculo getVinculo() {
        return vinculo;
    }

    public void setVinculo(Vinculo vinculo) {
        this.vinculo = vinculo;
    }

    @Override
    public String toString() {
        String texto = id + " - " + nome + " (CPF " + getCpfFormatado() + ") - " + vinculo;
        if (siape != null) {
            texto += ", SIAPE " + siape;
        }
        return texto + ", " + endereco;
    }
}
