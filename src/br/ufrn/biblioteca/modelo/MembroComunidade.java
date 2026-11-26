package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.servico.DataSistema;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MembroComunidade extends Leitor {

    private static final long serialVersionUID = 1L;

    private String endereco;
    private LocalDate validadeCadastro;

    public MembroComunidade(int id, String nome, String login, String senha, String endereco,
                            LocalDate validadeCadastro) {
        super(id, nome, login, senha);
        this.endereco = endereco;
        this.validadeCadastro = validadeCadastro;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 2;
    }

    @Override
    public int getPrazoDias() {
        return 7;
    }

    @Override
    public int getMaxRenovacoes() {
        return 1;
    }

    // Usa a data do sistema, e não LocalDate.now(), para que o avanço de dias também vença o cadastro.
    @Override
    public boolean podeEmprestar() {
        return !DataSistema.getHoje().isAfter(validadeCadastro);
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public LocalDate getValidadeCadastro() {
        return validadeCadastro;
    }

    public void setValidadeCadastro(LocalDate validadeCadastro) {
        this.validadeCadastro = validadeCadastro;
    }

    @Override
    public String toString() {
        String validade = validadeCadastro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return super.toString() + " - Comunidade, cadastro válido até " + validade;
    }
}
