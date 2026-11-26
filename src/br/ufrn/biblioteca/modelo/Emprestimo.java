package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.StatusEmprestimo;
import br.ufrn.biblioteca.servico.DataSistema;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final Leitor leitor;
    private final Exemplar exemplar;
    private final LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;
    private int renovacoes;
    private StatusEmprestimo status;

    public Emprestimo(int id, Leitor leitor, Exemplar exemplar, LocalDate dataEmprestimo, LocalDate dataPrevista) {
        this.id = id;
        this.leitor = leitor;
        this.exemplar = exemplar;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataPrevista;
        this.renovacoes = 0;
        this.status = StatusEmprestimo.ATIVO;
    }

    public boolean estaAtrasado() {
        return status == StatusEmprestimo.ATIVO && DataSistema.getHoje().isAfter(dataPrevista);
    }

    // Depois da devolução, o atraso fica congelado na data em que o exemplar voltou.
    public int diasDeAtraso() {
        LocalDate referencia = status == StatusEmprestimo.DEVOLVIDO ? dataDevolucao : DataSistema.getHoje();
        long dias = ChronoUnit.DAYS.between(dataPrevista, referencia);
        return dias > 0 ? (int) dias : 0;
    }

    public void renovar(int dias) {
        dataPrevista = DataSistema.getHoje().plusDays(dias);
        renovacoes++;
    }

    public void registrarDevolucao() {
        dataDevolucao = DataSistema.getHoje();
        status = StatusEmprestimo.DEVOLVIDO;
    }

    public boolean estaAtivo() {
        return status == StatusEmprestimo.ATIVO;
    }

    public int getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public int getRenovacoes() {
        return renovacoes;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    @Override
    public String toString() {
        String texto = id + " - " + exemplar.getMaterial().getTitulo() + " (" + exemplar.getCodigoTombo()
                + "), " + leitor.getNome() + ", devolução até " + DataSistema.formatar(dataPrevista);
        if (status == StatusEmprestimo.DEVOLVIDO) {
            return texto + ", devolvido em " + DataSistema.formatar(dataDevolucao);
        }
        if (estaAtrasado()) {
            return texto + ", atrasado " + diasDeAtraso() + " dia(s)";
        }
        return texto;
    }
}
