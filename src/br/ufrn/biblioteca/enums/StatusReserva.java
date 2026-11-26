package br.ufrn.biblioteca.enums;

public enum StatusReserva {
    NA_FILA,
    AGUARDANDO_RETIRADA,
    ATENDIDA,
    CANCELADA;

    public boolean estaAtiva() {
        return this == NA_FILA || this == AGUARDANDO_RETIRADA;
    }
}
