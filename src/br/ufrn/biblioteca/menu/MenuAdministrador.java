package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;
import br.ufrn.biblioteca.modelo.Administrador;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;

public class MenuAdministrador extends MenuBibliotecario {

    public MenuAdministrador(Biblioteca biblioteca, EmprestimoServico emprestimoServico,
                             ReservaServico reservaServico, AutenticacaoServico autenticacao, Entrada entrada) {
        super(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
    }

    @Override
    protected String[] getOpcoes() {
        String[] doBibliotecario = super.getOpcoes();
        String[] todas = new String[doBibliotecario.length + 2];
        for (int i = 0; i < doBibliotecario.length; i++) {
            todas[i] = doBibliotecario[i];
        }
        todas[doBibliotecario.length] = "Perdoar multa";
        todas[doBibliotecario.length + 1] = "Avançar data do sistema";
        return todas;
    }

    @Override
    protected boolean executar(int opcao) throws BibliotecaException {
        switch (opcao) {
            case 10 -> perdoarMulta();
            case 11 -> avancarData();
            default -> {
                return super.executar(opcao);
            }
        }
        return true;
    }

    private void perdoarMulta() throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.ADMINISTRADOR);
        Administrador administrador = (Administrador) autenticacao.getUsuarioLogado();
        Multa multa = lerMulta();
        administrador.perdoarMulta(multa, entrada.lerTexto("Motivo do perdão: "));
        salvar();
        System.out.println("Multa de R$ " + multa.getValor() + " de " + multa.getEmprestimo().getLeitor().getNome()
                + " foi perdoada.");
    }

    private void avancarData() throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.ADMINISTRADOR);
        int dias = entrada.lerInteiro("Quantos dias avançar? ");
        if (dias < 1) {
            throw new DadoInvalidoException("Informe um número de dias maior que zero.");
        }
        DataSistema.avancarDias(dias);
        System.out.println("A data do sistema agora é " + DataSistema.formatar(DataSistema.getHoje()) + ".");
    }
}
