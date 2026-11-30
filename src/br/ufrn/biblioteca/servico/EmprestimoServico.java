package br.ufrn.biblioteca.servico;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.StatusReserva;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.excecao.ExemplarIndisponivelException;
import br.ufrn.biblioteca.excecao.LeitorBloqueadoException;
import br.ufrn.biblioteca.excecao.LimiteEmprestimosException;
import br.ufrn.biblioteca.excecao.RenovacaoNaoPermitidaException;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Reserva;

import java.math.BigDecimal;
import java.util.ArrayList;

public class EmprestimoServico {

    private final Biblioteca biblioteca;

    public EmprestimoServico(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
    }

    public Emprestimo emprestar(Leitor leitor, Exemplar exemplar) throws BibliotecaException {
        Material material = exemplar.getMaterial();
        if (!leitor.podeEmprestar()) {
            throw new LeitorBloqueadoException(leitor.getNome()
                    + " está sem vínculo ativo ou com o cadastro vencido.");
        }
        if (biblioteca.leitorEstaBloqueado(leitor)) {
            throw new LeitorBloqueadoException(leitor.getNome()
                    + " tem multa pendente ou empréstimo atrasado.");
        }
        ArrayList<Emprestimo> ativos = biblioteca.emprestimosAtivosDe(leitor);
        if (ativos.size() >= leitor.getLimiteEmprestimos()) {
            throw new LimiteEmprestimosException(leitor.getNome() + " já está com " + ativos.size()
                    + " empréstimos. O limite é " + leitor.getLimiteEmprestimos() + ".");
        }
        if (biblioteca.leitorEstaComMaterial(leitor, material)) {
            throw new ExemplarIndisponivelException(leitor.getNome() + " já está com um exemplar de "
                    + material.getTitulo() + ".");
        }
        if (!material.permiteEmprestimo(leitor)) {
            throw new ExemplarIndisponivelException(material.getTitulo()
                    + " só pode ser emprestado para professores.");
        }
        exemplar.emprestar(leitor);

        int prazo = Math.min(leitor.getPrazoDias(), material.getPrazoMaximo());
        Emprestimo emprestimo = new Emprestimo(biblioteca.gerarId(), leitor, exemplar,
                DataSistema.getHoje(), DataSistema.getHoje().plusDays(prazo));
        biblioteca.adicionarEmprestimo(emprestimo);
        atenderReservaDoLeitor(leitor, material);
        return emprestimo;
    }

    private void atenderReservaDoLeitor(Leitor leitor, Material material) {
        for (Reserva reserva : biblioteca.getReservas()) {
            if (reserva.getLeitor() == leitor && reserva.getMaterial() == material
                    && reserva.getStatus() == StatusReserva.AGUARDANDO_RETIRADA) {
                reserva.atender();
            }
        }
    }

    // Retorna a multa gerada, ou null quando a devolução foi no prazo.
    public Multa devolver(Exemplar exemplar) throws BibliotecaException {
        Emprestimo emprestimo = biblioteca.buscarEmprestimoAtivo(exemplar);
        if (emprestimo == null) {
            throw new ExemplarIndisponivelException("O exemplar " + exemplar.getCodigoTombo()
                    + " não está emprestado.");
        }
        emprestimo.registrarDevolucao();

        Multa multa = null;
        int dias = emprestimo.diasDeAtraso();
        if (dias > 0) {
            BigDecimal valor = exemplar.getMaterial().getMultaDiaria().multiply(BigDecimal.valueOf(dias));
            multa = new Multa(biblioteca.gerarId(), emprestimo, valor);
            biblioteca.adicionarMulta(multa);
        }

        Reserva proxima = biblioteca.primeiraReservaNaFila(exemplar.getMaterial());
        if (proxima != null) {
            proxima.disponibilizar();
            exemplar.devolverParaReserva(proxima.getLeitor());
        } else {
            exemplar.devolver();
        }
        return multa;
    }

    public void renovar(Emprestimo emprestimo) throws BibliotecaException {
        Leitor leitor = emprestimo.getLeitor();
        Material material = emprestimo.getExemplar().getMaterial();
        if (!emprestimo.estaAtivo()) {
            throw new RenovacaoNaoPermitidaException("Esse empréstimo já foi devolvido.");
        }
        if (!material.podeRenovar()) {
            throw new RenovacaoNaoPermitidaException(material.getTitulo() + " não pode ser renovado.");
        }
        if (emprestimo.estaAtrasado()) {
            throw new RenovacaoNaoPermitidaException("O empréstimo está atrasado. Devolva o exemplar primeiro.");
        }
        if (biblioteca.leitorEstaBloqueado(leitor)) {
            throw new RenovacaoNaoPermitidaException(leitor.getNome()
                    + " tem multa pendente ou empréstimo atrasado.");
        }
        if (emprestimo.getRenovacoes() >= leitor.getMaxRenovacoes()) {
            throw new RenovacaoNaoPermitidaException(leitor.getNome() + " já renovou "
                    + emprestimo.getRenovacoes() + " vez(es). O limite é " + leitor.getMaxRenovacoes() + ".");
        }
        if (biblioteca.primeiraReservaNaFila(material) != null) {
            throw new RenovacaoNaoPermitidaException("Há gente na fila de reserva de " + material.getTitulo() + ".");
        }
        emprestimo.renovar(Math.min(leitor.getPrazoDias(), material.getPrazoMaximo()));
    }

    public void pagarMulta(Multa multa) throws BibliotecaException {
        multa.pagar();
    }
    public void perdoarMulta(Multa multa, String motivo) throws BibliotecaException {
        multa.perdoar(motivo);
    }
}
