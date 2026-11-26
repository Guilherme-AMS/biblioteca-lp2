package br.ufrn.biblioteca.servico;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.enums.StatusReserva;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.excecao.ReservaInvalidaException;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Reserva;

public class ReservaServico {

    private final Biblioteca biblioteca;

    public ReservaServico(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
    }

    public Reserva reservar(Leitor leitor, Material material) throws BibliotecaException {
        if (biblioteca.leitorEstaBloqueado(leitor)) {
            throw new ReservaInvalidaException(leitor.getNome() + " tem multa pendente ou empréstimo atrasado.");
        }
        if (!material.permiteEmprestimo(leitor)) {
            throw new ReservaInvalidaException(material.getTitulo() + " só pode ser emprestado para professores.");
        }
        if (temExemplarDisponivel(material)) {
            throw new ReservaInvalidaException("Há exemplar de " + material.getTitulo()
                    + " disponível. Não precisa reservar.");
        }
        if (biblioteca.leitorEstaComMaterial(leitor, material)) {
            throw new ReservaInvalidaException(leitor.getNome() + " já está com " + material.getTitulo() + ".");
        }
        if (temReservaAtiva(leitor, material)) {
            throw new ReservaInvalidaException(leitor.getNome() + " já tem reserva de " + material.getTitulo() + ".");
        }
        Reserva reserva = new Reserva(biblioteca.gerarId(), leitor, material);
        biblioteca.adicionarReserva(reserva);
        return reserva;
    }

    private boolean temExemplarDisponivel(Material material) {
        for (Exemplar exemplar : biblioteca.getExemplares()) {
            if (exemplar.getMaterial() == material && exemplar.getEstado() == EstadoExemplar.DISPONIVEL) {
                return true;
            }
        }
        return false;
    }

    private boolean temReservaAtiva(Leitor leitor, Material material) {
        for (Reserva reserva : biblioteca.getReservas()) {
            if (reserva.getLeitor() == leitor && reserva.getMaterial() == material
                    && reserva.getStatus().estaAtiva()) {
                return true;
            }
        }
        return false;
    }

    // Se a reserva já segurava um exemplar, ele passa para o próximo da fila ou volta para a estante.
    public void cancelar(Reserva reserva) throws BibliotecaException {
        boolean seguravaExemplar = reserva.getStatus() == StatusReserva.AGUARDANDO_RETIRADA;
        reserva.cancelar();
        if (!seguravaExemplar) {
            return;
        }
        Exemplar exemplar = exemplarSeparadoPara(reserva);
        if (exemplar == null) {
            return;
        }
        Reserva proxima = biblioteca.primeiraReservaNaFila(reserva.getMaterial());
        if (proxima != null) {
            proxima.disponibilizar();
            exemplar.repassarReserva(proxima.getLeitor());
        } else {
            exemplar.liberarReserva();
        }
    }

    private Exemplar exemplarSeparadoPara(Reserva reserva) {
        for (Exemplar exemplar : biblioteca.getExemplares()) {
            if (exemplar.getMaterial() == reserva.getMaterial()
                    && exemplar.getEstado() == EstadoExemplar.RESERVADO
                    && exemplar.getLeitorDaReserva() == reserva.getLeitor()) {
                return exemplar;
            }
        }
        return null;
    }
}
