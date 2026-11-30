package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.AcessoNegadoException;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Reserva;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;

import java.math.BigDecimal;
import java.util.ArrayList;

public class MenuLeitor extends Menu {

    public MenuLeitor(Biblioteca biblioteca, EmprestimoServico emprestimoServico, ReservaServico reservaServico,
                      AutenticacaoServico autenticacao, Entrada entrada) {
        super(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
    }

    private Leitor leitor() {
        return autenticacao.getUsuarioLogado().getLeitor();
    }

    @Override
    protected String[] getOpcoes() {
        return new String[] {"Buscar por título", "Meus empréstimos", "Renovar empréstimo", "Reservar",
                "Cancelar reserva", "Minhas multas"};
    }

    @Override
    protected boolean executar(int opcao) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.LEITOR);
        switch (opcao) {
            case 1 -> buscarPorTitulo();
            case 2 -> meusEmprestimos();
            case 3 -> renovar();
            case 4 -> reservar();
            case 5 -> cancelarReserva();
            case 6 -> minhasMultas();
        }
        return true;
    }

    private void meusEmprestimos() {
        ArrayList<Emprestimo> emprestimos = biblioteca.emprestimosDe(leitor());
        if (emprestimos.isEmpty()) {
            System.out.println("Você ainda não fez nenhum empréstimo.");
            return;
        }
        for (Emprestimo emprestimo : emprestimos) {
            System.out.println(emprestimo);
        }
        System.out.println("Ativos: " + biblioteca.emprestimosAtivosDe(leitor()).size() + " de "
                + leitor().getLimiteEmprestimos() + ".");
    }

    private void renovar() throws BibliotecaException {
        Emprestimo emprestimo = lerEmprestimo();
        if (emprestimo.getLeitor() != leitor()) {
            throw new AcessoNegadoException("Esse empréstimo não é seu.");
        }
        emprestimoServico.renovar(emprestimo);
        salvar();
        System.out.println("Empréstimo renovado. Nova devolução até "
                + DataSistema.formatar(emprestimo.getDataPrevista()) + ".");
    }

    private void reservar() throws BibliotecaException {
        Material material = lerMaterial();
        Reserva reserva = reservaServico.reservar(leitor(), material);
        salvar();
        System.out.println("Reserva " + reserva.getId() + " registrada. Você está na fila de "
                + material.getTitulo() + ".");
    }

    private void cancelarReserva() throws BibliotecaException {
        boolean temAtiva = false;
        for (Reserva reserva : biblioteca.reservasDe(leitor())) {
            if (reserva.getStatus().estaAtiva()) {
                System.out.println(reserva);
                temAtiva = true;
            }
        }
        if (!temAtiva) {
            System.out.println("Você não tem reservas ativas.");
            return;
        }
        Reserva reserva = lerReserva();
        if (reserva.getLeitor() != leitor()) {
            throw new AcessoNegadoException("Essa reserva não é sua.");
        }
        reservaServico.cancelar(reserva);
        salvar();
        System.out.println("Reserva " + reserva.getId() + " cancelada.");
    }

    private void minhasMultas() {
        ArrayList<Multa> multas = biblioteca.multasDe(leitor());
        if (multas.isEmpty()) {
            System.out.println("Você não tem multas.");
            return;
        }
        BigDecimal totalPendente = new BigDecimal("0.00");
        for (Multa multa : multas) {
            System.out.println(multa);
            if (multa.estaPendente()) {
                totalPendente = totalPendente.add(multa.getValor());
            }
        }
        System.out.println("Total pendente: R$ " + totalPendente + ". O pagamento é feito no balcão.");
    }
}
