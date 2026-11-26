package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.StatusMulta;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;

import java.io.Serializable;
import java.math.BigDecimal;

public class Multa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final Emprestimo emprestimo;
    private final BigDecimal valor;
    private StatusMulta status;
    private String motivoPerdao;

    public Multa(int id, Emprestimo emprestimo, BigDecimal valor) {
        this.id = id;
        this.emprestimo = emprestimo;
        this.valor = valor;
        this.status = StatusMulta.PENDENTE;
    }

    private void verificarPendente() throws DadoInvalidoException {
        if (status != StatusMulta.PENDENTE) {
            throw new DadoInvalidoException("A multa " + id + " já está " + status.toString().toLowerCase() + ".");
        }
    }

    public void pagar() throws DadoInvalidoException {
        verificarPendente();
        status = StatusMulta.PAGA;
    }

    public void perdoar(String motivo) throws DadoInvalidoException {
        verificarPendente();
        if (motivo == null || motivo.isBlank()) {
            throw new DadoInvalidoException("Informe o motivo do perdão.");
        }
        status = StatusMulta.PERDOADA;
        motivoPerdao = motivo;
    }

    public boolean estaPendente() {
        return status == StatusMulta.PENDENTE;
    }

    public int getId() {
        return id;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public StatusMulta getStatus() {
        return status;
    }

    public String getMotivoPerdao() {
        return motivoPerdao;
    }

    @Override
    public String toString() {
        String texto = id + " - R$ " + valor + ", " + emprestimo.getLeitor().getNome() + ", "
                + emprestimo.getExemplar().getMaterial().getTitulo() + " [" + status + "]";
        if (status == StatusMulta.PERDOADA) {
            return texto + ", motivo: " + motivoPerdao;
        }
        return texto;
    }
}
