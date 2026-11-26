package br.ufrn.biblioteca.modelo;

import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.excecao.ExemplarIndisponivelException;
import br.ufrn.biblioteca.excecao.TransicaoEstadoInvalidaException;

import java.io.Serializable;
import java.math.BigDecimal;

public class Exemplar implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codigoTombo;
    private final Material material;
    private EstadoExemplar estado;
    private BigDecimal valorReposicao;
    private Leitor leitorDaReserva;

    public Exemplar(String codigoTombo, Material material, BigDecimal valorReposicao) {
        this.codigoTombo = codigoTombo;
        this.material = material;
        this.valorReposicao = valorReposicao;
        this.estado = EstadoExemplar.DISPONIVEL;
    }

    private void mudarEstado(EstadoExemplar novo) throws TransicaoEstadoInvalidaException {
        if (!estado.podeMudarPara(novo)) {
            throw new TransicaoEstadoInvalidaException("O exemplar " + codigoTombo + " está "
                    + estado.getDescricao().toLowerCase() + " e não pode passar para "
                    + novo.getDescricao().toLowerCase() + ".");
        }
        estado = novo;
    }

    public void emprestar(Leitor leitor) throws ExemplarIndisponivelException, TransicaoEstadoInvalidaException {
        if (estado == EstadoExemplar.RESERVADO && leitor != leitorDaReserva) {
            throw new ExemplarIndisponivelException("O exemplar " + codigoTombo + " está separado para "
                    + leitorDaReserva.getNome() + ".");
        }
        if (estado != EstadoExemplar.DISPONIVEL && estado != EstadoExemplar.RESERVADO) {
            throw new ExemplarIndisponivelException("O exemplar " + codigoTombo + " está "
                    + estado.getDescricao().toLowerCase() + ".");
        }
        mudarEstado(EstadoExemplar.EMPRESTADO);
        leitorDaReserva = null;
    }

    public void devolver() throws TransicaoEstadoInvalidaException {
        mudarEstado(EstadoExemplar.DISPONIVEL);
    }

    public void devolverParaReserva(Leitor leitor) throws TransicaoEstadoInvalidaException {
        mudarEstado(EstadoExemplar.RESERVADO);
        leitorDaReserva = leitor;
    }

    // Usado quando a reserva que segurava este exemplar é cancelada.
    public void liberarReserva() throws TransicaoEstadoInvalidaException {
        mudarEstado(EstadoExemplar.DISPONIVEL);
        leitorDaReserva = null;
    }

    // Quando quem estava esperando desiste, o exemplar continua separado, só que para o próximo da fila.
    public void repassarReserva(Leitor proximo) throws ExemplarIndisponivelException {
        if (estado != EstadoExemplar.RESERVADO) {
            throw new ExemplarIndisponivelException("O exemplar " + codigoTombo + " não está reservado.");
        }
        leitorDaReserva = proximo;
    }

    public void enviarParaManutencao() throws TransicaoEstadoInvalidaException {
        mudarEstado(EstadoExemplar.EM_MANUTENCAO);
    }

    public void retornarDaManutencao() throws TransicaoEstadoInvalidaException {
        mudarEstado(EstadoExemplar.DISPONIVEL);
    }

    public String getCodigoTombo() {
        return codigoTombo;
    }

    public Material getMaterial() {
        return material;
    }

    public EstadoExemplar getEstado() {
        return estado;
    }

    public BigDecimal getValorReposicao() {
        return valorReposicao;
    }

    public void setValorReposicao(BigDecimal valorReposicao) {
        this.valorReposicao = valorReposicao;
    }

    public Leitor getLeitorDaReserva() {
        return leitorDaReserva;
    }

    @Override
    public String toString() {
        return codigoTombo + " - " + material.getTitulo() + " [" + estado.getDescricao() + "]";
    }
}
