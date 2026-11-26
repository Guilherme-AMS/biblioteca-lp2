package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.dados.ArquivoBiblioteca;
import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Reserva;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;

import java.util.ArrayList;

public abstract class Menu {

    protected final Biblioteca biblioteca;
    protected final EmprestimoServico emprestimoServico;
    protected final ReservaServico reservaServico;
    protected final AutenticacaoServico autenticacao;
    protected final Entrada entrada;

    public Menu(Biblioteca biblioteca, EmprestimoServico emprestimoServico, ReservaServico reservaServico,
                AutenticacaoServico autenticacao, Entrada entrada) {
        this.biblioteca = biblioteca;
        this.emprestimoServico = emprestimoServico;
        this.reservaServico = reservaServico;
        this.autenticacao = autenticacao;
        this.entrada = entrada;
    }

    public void exibir() {
        while (true) {
            String[] opcoes = getOpcoes();
            int opcao = escolherOpcao("Menu principal", opcoes, "Sair");
            if (opcao == 0) {
                autenticacao.sair();
                return;
            }
            if (opcao < 1 || opcao > opcoes.length) {
                System.out.println("Opção inválida.");
                entrada.pausar();
                continue;
            }
            abrirTela(opcoes[opcao - 1]);
            boolean pausar = true;
            try {
                pausar = executar(opcao);
            } catch (BibliotecaException e) {
                System.out.println(e.getMessage());
            }
            if (pausar) {
                entrada.pausar();
            }
        }
    }

    protected abstract String[] getOpcoes();

    // Retorna false quando a opção abriu um submenu, que já cuida das próprias telas.
    protected abstract boolean executar(int opcao) throws BibliotecaException;

    protected void abrirTela(String titulo) {
        Tela.abrir(autenticacao.getUsuarioLogado(), titulo);
    }

    protected int escolherOpcao(String titulo, String[] opcoes, String textoSaida) {
        abrirTela(titulo);
        for (int i = 0; i < opcoes.length; i++) {
            System.out.println(" " + (i + 1) + " - " + opcoes[i]);
        }
        System.out.println(" 0 - " + textoSaida);
        System.out.println();
        return entrada.lerInteiro("Escolha: ");
    }

    protected void salvar() {
        ArquivoBiblioteca.salvar(biblioteca);
    }

    protected void buscarPorTitulo() {
        String trecho = entrada.lerTexto("Título ou parte dele: ");
        ArrayList<Material> encontrados = biblioteca.buscarPorTitulo(trecho);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum material encontrado com \"" + trecho + "\".");
            return;
        }
        for (Material material : encontrados) {
            ArrayList<Exemplar> exemplares = biblioteca.exemplaresDe(material);
            int disponiveis = 0;
            for (Exemplar exemplar : exemplares) {
                if (exemplar.getEstado() == EstadoExemplar.DISPONIVEL) {
                    disponiveis++;
                }
            }
            System.out.println(material + " | " + disponiveis + " de " + exemplares.size() + " disponível(is)");
        }
    }

    protected Leitor lerLeitor() throws DadoInvalidoException {
        int id = entrada.lerInteiro("Id do leitor: ");
        Leitor leitor = biblioteca.buscarLeitorPorId(id);
        if (leitor == null) {
            throw new DadoInvalidoException("Não existe leitor com id " + id + ".");
        }
        return leitor;
    }

    protected Material lerMaterial() throws DadoInvalidoException {
        int id = entrada.lerInteiro("Id do material: ");
        Material material = biblioteca.buscarMaterialPorId(id);
        if (material == null) {
            throw new DadoInvalidoException("Não existe material com id " + id + ".");
        }
        return material;
    }

    protected Exemplar lerExemplar() throws DadoInvalidoException {
        String tombo = entrada.lerTexto("Código de tombo: ");
        Exemplar exemplar = biblioteca.buscarExemplarPorTombo(tombo);
        if (exemplar == null) {
            throw new DadoInvalidoException("Não existe exemplar com o tombo " + tombo + ".");
        }
        return exemplar;
    }

    protected Emprestimo lerEmprestimo() throws DadoInvalidoException {
        int id = entrada.lerInteiro("Id do empréstimo: ");
        Emprestimo emprestimo = biblioteca.buscarEmprestimoPorId(id);
        if (emprestimo == null) {
            throw new DadoInvalidoException("Não existe empréstimo com id " + id + ".");
        }
        return emprestimo;
    }

    protected Reserva lerReserva() throws DadoInvalidoException {
        int id = entrada.lerInteiro("Id da reserva: ");
        Reserva reserva = biblioteca.buscarReservaPorId(id);
        if (reserva == null) {
            throw new DadoInvalidoException("Não existe reserva com id " + id + ".");
        }
        return reserva;
    }

    protected Multa lerMulta() throws DadoInvalidoException {
        int id = entrada.lerInteiro("Id da multa: ");
        Multa multa = biblioteca.buscarMultaPorId(id);
        if (multa == null) {
            throw new DadoInvalidoException("Não existe multa com id " + id + ".");
        }
        return multa;
    }
}
