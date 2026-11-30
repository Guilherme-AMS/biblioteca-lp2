package br.ufrn.biblioteca.vinculos;

import br.ufrn.biblioteca.modelo.Vinculo;
import br.ufrn.biblioteca.servico.DataSistema;

import java.time.LocalDate;

public class VinculoComunidade extends Vinculo {

    private static final long serialVersionUID = 1L;

    private LocalDate validadeCadastro;

    public VinculoComunidade(LocalDate validadeCadastro) {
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

    public LocalDate getValidadeCadastro() {
        return validadeCadastro;
    }

    public void setValidadeCadastro(LocalDate validadeCadastro) {
        this.validadeCadastro = validadeCadastro;
    }

    @Override
    public String toString() {
        return "Comunidade, cadastro válido até " + DataSistema.formatar(validadeCadastro);
    }
}
