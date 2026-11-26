package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.StatusReserva;
import br.ufrn.biblioteca.excecao.ReservaInvalidaException;
import br.ufrn.biblioteca.servico.DataSistema;

import java.io.Serializable;
import java.time.LocalDate;

public class Reserva implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int DIAS_PARA_RETIRAR = 2;

    private final int id;
    private final Leitor leitor;
    private final Material material;
    private final LocalDate dataReserva;
    private LocalDate prazoRetirada;
    private StatusReserva status;

    public Reserva(int id, Leitor leitor, Material material) {
        this.id = id;
        this.leitor = leitor;
        this.material = material;
        this.dataReserva = DataSistema.getHoje();
        this.status = StatusReserva.NA_FILA;
    }

    public void disponibilizar() {
        status = StatusReserva.AGUARDANDO_RETIRADA;
        prazoRetirada = DataSistema.getHoje().plusDays(DIAS_PARA_RETIRAR);
    }

    public void atender() {
        status = StatusReserva.ATENDIDA;
    }

    public void cancelar() throws ReservaInvalidaException {
        if (!status.estaAtiva()) {
            throw new ReservaInvalidaException("A reserva " + id + " já foi encerrada.");
        }
        status = StatusReserva.CANCELADA;
    }

    public int getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public Material getMaterial() {
        return material;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    public LocalDate getPrazoRetirada() {
        return prazoRetirada;
    }

    public StatusReserva getStatus() {
        return status;
    }

    @Override
    public String toString() {
        String texto = id + " - " + material.getTitulo() + ", " + leitor.getNome() + ", feita em "
                + DataSistema.formatar(dataReserva) + " [" + status + "]";
        if (status == StatusReserva.AGUARDANDO_RETIRADA) {
            return texto + ", retirar até " + DataSistema.formatar(prazoRetirada);
        }
        return texto;
    }
}
