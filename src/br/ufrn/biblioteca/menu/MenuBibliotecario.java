package br.ufrn.biblioteca.menu;

import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.enums.TipoTrabalho;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;
import br.ufrn.biblioteca.modelo.Autor;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Livro;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Periodico;
import br.ufrn.biblioteca.modelo.Reserva;
import br.ufrn.biblioteca.modelo.TrabalhoAcademico;
import br.ufrn.biblioteca.modelo.Usuario;
import br.ufrn.biblioteca.modelo.Vinculo;
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;
import br.ufrn.biblioteca.vinculos.VinculoAluno;
import br.ufrn.biblioteca.vinculos.VinculoComunidade;
import br.ufrn.biblioteca.vinculos.VinculoProfessor;

public class MenuBibliotecario extends Menu {

    public MenuBibliotecario(Biblioteca biblioteca, EmprestimoServico emprestimoServico,
                             ReservaServico reservaServico, AutenticacaoServico autenticacao, Entrada entrada) {
        super(biblioteca, emprestimoServico, reservaServico, autenticacao, entrada);
    }

    private static final String[] OPCOES_ACERVO = {"Cadastrar material", "Listar materiais", "Alterar material",
            "Remover material", "Cadastrar exemplar", "Listar exemplares", "Alterar exemplar", "Remover exemplar"};

    private static final String[] OPCOES_LEITORES = {"Cadastrar leitor", "Listar leitores", "Alterar leitor",
            "Remover leitor"};

    @Override
    protected String[] getOpcoes() {
        return new String[] {"Acervo", "Leitores", "Emprestar", "Devolver", "Renovar", "Reservar",
                "Cancelar reserva", "Pagar multa", "Buscar por título"};
    }

    @Override
    protected boolean executar(int opcao) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        switch (opcao) {
            case 1 -> {
                menuAcervo();
                return false;
            }
            case 2 -> {
                menuLeitores();
                return false;
            }
            case 3 -> emprestar();
            case 4 -> devolver();
            case 5 -> renovar();
            case 6 -> reservar();
            case 7 -> cancelarReserva();
            case 8 -> pagarMulta();
            case 9 -> buscarPorTitulo();
        }
        return true;
    }

    // Devolve o número escolhido já conferido, ou 0 para voltar.
    private int escolherNoSubmenu(String titulo, String[] opcoes) {
        while (true) {
            int opcao = escolherOpcao(titulo, opcoes, "Voltar");
            if (opcao >= 0 && opcao <= opcoes.length) {
                if (opcao > 0) {
                    abrirTela(titulo + " > " + opcoes[opcao - 1]);
                }
                return opcao;
            }
            System.out.println("Opção inválida.");
            entrada.pausar();
        }
    }

    // Acervo

    private void menuAcervo() {
        while (true) {
            int opcao = escolherNoSubmenu("Acervo", OPCOES_ACERVO);
            if (opcao == 0) {
                return;
            }
            try {
                switch (opcao) {
                    case 1 -> cadastrarMaterial();
                    case 2 -> listarMateriais();
                    case 3 -> alterarMaterial();
                    case 4 -> removerMaterial();
                    case 5 -> cadastrarExemplar();
                    case 6 -> listarExemplares();
                    case 7 -> alterarExemplar();
                    case 8 -> removerExemplar();
                }
            } catch (BibliotecaException e) {
                System.out.println(e.getMessage());
            }
            entrada.pausar();
        }
    }

    private void cadastrarMaterial() throws DadoInvalidoException {
        System.out.println("1 - Livro  2 - Periódico  3 - Trabalho acadêmico");
        int tipo = entrada.lerInteiro("Tipo: ");
        if (tipo < 1 || tipo > 3) {
            throw new DadoInvalidoException("Tipo de material inválido.");
        }
        String titulo = entrada.lerTexto("Título: ");
        int ano = entrada.lerInteiro("Ano: ");
        int id = biblioteca.gerarId();
        Material material = switch (tipo) {
            case 1 -> new Livro(id, titulo, ano, entrada.lerTexto("ISBN: "), entrada.lerTexto("Editora: "),
                    entrada.lerInteiro("Edição: "));
            case 2 -> new Periodico(id, titulo, ano, entrada.lerTexto("ISSN: "), entrada.lerInteiro("Volume: "),
                    entrada.lerInteiro("Número: "));
            default -> new TrabalhoAcademico(id, titulo, ano, lerTipoTrabalho(), entrada.lerTexto("Orientador: "));
        };
        int quantidade = entrada.lerInteiro("Quantos autores? ");
        if (quantidade < 1) {
            throw new DadoInvalidoException("O material precisa ter pelo menos um autor.");
        }
        for (int i = 1; i <= quantidade; i++) {
            material.adicionarAutor(obterAutor(i));
        }
        biblioteca.adicionarMaterial(material);
        salvar();
        System.out.println("Material cadastrado com id " + id + ".");
    }

    private TipoTrabalho lerTipoTrabalho() throws DadoInvalidoException {
        TipoTrabalho[] tipos = TipoTrabalho.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + " - " + tipos[i].getDescricao());
        }
        int opcao = entrada.lerInteiro("Tipo do trabalho: ");
        if (opcao < 1 || opcao > tipos.length) {
            throw new DadoInvalidoException("Tipo de trabalho inválido.");
        }
        return tipos[opcao - 1];
    }

    // Reaproveita o autor que já está cadastrado, para não repetir o mesmo nome na lista.
    private Autor obterAutor(int numero) {
        String nome = entrada.lerTexto("Nome do autor " + numero + ": ");
        for (Autor autor : biblioteca.getAutores()) {
            if (autor.getNome().equalsIgnoreCase(nome)) {
                return autor;
            }
        }
        Autor novo = new Autor(nome, entrada.lerTexto("Nacionalidade: "));
        biblioteca.adicionarAutor(novo);
        return novo;
    }

    private void listarMateriais() {
        if (biblioteca.getMateriais().isEmpty()) {
            System.out.println("Nenhum material cadastrado.");
            return;
        }
        for (Material material : biblioteca.getMateriais()) {
            System.out.println(material);
        }
    }

    private void alterarMaterial() throws DadoInvalidoException {
        Material material = lerMaterial();
        String titulo = entrada.lerTextoOpcional("Novo título (Enter para manter): ");
        if (!titulo.isEmpty()) {
            material.setTitulo(titulo);
        }
        int ano = entrada.lerInteiro("Novo ano (0 para manter): ");
        if (ano != 0) {
            material.setAno(ano);
        }
        salvar();
        System.out.println("Material alterado: " + material.getTitulo() + " (" + material.getAno() + ").");
    }

    private void removerMaterial() throws DadoInvalidoException {
        Material material = lerMaterial();
        biblioteca.removerMaterial(material);
        salvar();
        System.out.println(material.getTitulo() + " foi removido, junto com seus exemplares.");
    }

    private void cadastrarExemplar() throws DadoInvalidoException {
        String tombo = entrada.lerTexto("Código de tombo: ");
        Material material = lerMaterial();
        Exemplar exemplar = new Exemplar(tombo, material, entrada.lerDecimal("Valor de reposição: "));
        biblioteca.adicionarExemplar(exemplar);
        salvar();
        System.out.println("Exemplar " + tombo + " cadastrado para " + material.getTitulo() + ".");
    }

    private void listarExemplares() {
        if (biblioteca.getExemplares().isEmpty()) {
            System.out.println("Nenhum exemplar cadastrado.");
            return;
        }
        for (Exemplar exemplar : biblioteca.getExemplares()) {
            System.out.println(exemplar);
        }
    }

    private void alterarExemplar() throws BibliotecaException {
        Exemplar exemplar = lerExemplar();
        System.out.println("1 - Valor de reposição  2 - Enviar para manutenção  3 - Retornar da manutenção");
        int opcao = entrada.lerInteiro("Opção: ");
        switch (opcao) {
            case 1 -> exemplar.setValorReposicao(entrada.lerDecimal("Novo valor de reposição: "));
            case 2 -> exemplar.enviarParaManutencao();
            case 3 -> exemplar.retornarDaManutencao();
            default -> throw new DadoInvalidoException("Opção inválida.");
        }
        salvar();
        System.out.println("Exemplar atualizado: " + exemplar + ", reposição R$ " + exemplar.getValorReposicao() + ".");
    }

    private void removerExemplar() throws DadoInvalidoException {
        Exemplar exemplar = lerExemplar();
        biblioteca.removerExemplar(exemplar);
        salvar();
        System.out.println("Exemplar " + exemplar.getCodigoTombo() + " removido.");
    }

    // Leitores

    private void menuLeitores() {
        while (true) {
            int opcao = escolherNoSubmenu("Leitores", OPCOES_LEITORES);
            if (opcao == 0) {
                return;
            }
            try {
                switch (opcao) {
                    case 1 -> cadastrarLeitor();
                    case 2 -> listarLeitores();
                    case 3 -> alterarLeitor();
                    case 4 -> removerLeitor();
                }
            } catch (BibliotecaException e) {
                System.out.println(e.getMessage());
            }
            entrada.pausar();
        }
    }

    private void cadastrarLeitor() throws DadoInvalidoException {
        System.out.println("1 - Aluno  2 - Professor  3 - Membro da comunidade");
        int tipo = entrada.lerInteiro("Tipo: ");
        if (tipo < 1 || tipo > 3) {
            throw new DadoInvalidoException("Tipo de leitor inválido.");
        }
        String nome = entrada.lerTexto("Nome: ");
        String cpf = entrada.lerTexto("CPF: ");
        String endereco = entrada.lerTexto("Endereço: ");
        String siape = null;
        Vinculo vinculo;
        switch (tipo) {
            case 1:
                 vinculo = new VinculoAluno(entrada.lerTexto("Matrícula: "), entrada.lerTexto("Curso: "));
            case 2:
                siape = entrada.lerTexto("SIAPE: ");
                vinculo = new VinculoProfessor(entrada.lerTexto("Departamento: "));
            default:
                 vinculo = new VinculoComunidade(entrada.lerData("Validade do cadastro (dd/mm/aaaa): "));
        }
        // cria acesso ao leitor da comunidade, c aso seja desejado
        String login = null;
        String senha = null;
        if (entrada.lerSimNao("Criar acesso ao sistema para essa pessoa? (s/n): ")) {
            login = lerLoginLivre();
            senha = entrada.lerTexto("Senha: ");
        }
        Leitor leitor = new Leitor(biblioteca.gerarId(), nome, cpf, endereco, siape, vinculo);
        biblioteca.adicionarPessoa(leitor);
        if (login != null) {
            biblioteca.adicionarUsuario(new Usuario(leitor, login, senha, Perfil.LEITOR));
        }
        salvar();
        String acesso = login != null ? " Acesso criado com o login " + login + "." : " Sem acesso ao sistema.";
        System.out.println(nome + " cadastrado(a) com id " + leitor.getId() + "." + acesso);
    }

    // checagem de login antes de salvar para verificar se esta livre ou nao esta pela metade.
    private String lerLoginLivre() throws DadoInvalidoException {
        String login = entrada.lerTexto("Login: ");
        if (biblioteca.buscarUsuarioPorLogin(login) != null) {
            throw new DadoInvalidoException("Já existe um usuário com o login " + login + ".");
        }
        return login;
    }

    private void listarLeitores() {
        if (biblioteca.listarLeitores().isEmpty()) {
            System.out.println("Nenhum leitor cadastrado.");
            return;
        }
        for (Leitor leitor : biblioteca.listarLeitores()) {
            Usuario acesso = biblioteca.buscarUsuarioDaPessoa(leitor);
            String login = acesso != null ? " [login: " + acesso.getLogin() + "]" : " [SEM ACESSO]";
            String situacao = biblioteca.leitorEstaBloqueado(leitor) ? " [BLOQUEADO]" : "";
            System.out.println(leitor + login + situacao);
        }
    }

    private void alterarLeitor() throws BibliotecaException {
        Leitor leitor = lerLeitor();
        String nome = entrada.lerTextoOpcional("Novo nome (Enter para manter): ");
        if (!nome.isEmpty()) {
            leitor.setNome(nome);
        }
        String endereco = entrada.lerTextoOpcional("Novo endereço (Enter para manter): ");
        if (!endereco.isEmpty()) {
            leitor.setEndereco(endereco);
        }
        Vinculo vinculo = leitor.getVinculo();
        if (vinculo instanceof VinculoAluno) {
            VinculoAluno aluno = (VinculoAluno) vinculo;
            String curso = entrada.lerTextoOpcional("Novo curso (Enter para manter): ");
            if (!curso.isEmpty()) {
                aluno.setCurso(curso);
            }
            aluno.setAtivo(entrada.lerSimNao("Vínculo ativo? (s/n): "));
        } else if (vinculo instanceof VinculoProfessor) {
            String departamento = entrada.lerTextoOpcional("Novo departamento (Enter para manter): ");
            if (!departamento.isEmpty()) {
                ((VinculoProfessor) vinculo).setDepartamento(departamento);
            }
        } else if (vinculo instanceof VinculoComunidade) {
            if (entrada.lerSimNao("Alterar a validade do cadastro? (s/n): ")) {
                ((VinculoComunidade) vinculo).setValidadeCadastro(entrada.lerData("Nova validade (dd/mm/aaaa): "));
            }
        }
        if (biblioteca.buscarUsuarioDaPessoa(leitor) == null
                && entrada.lerSimNao("Essa pessoa não tem acesso ao sistema. Criar agora? (s/n): ")) {
            String login = lerLoginLivre();
            String senha = entrada.lerTexto("Senha: ");
            biblioteca.adicionarUsuario(new Usuario(leitor, login, senha, Perfil.LEITOR));
        }
        salvar();
        System.out.println("Cadastro atualizado: " + leitor);
    }

    private void removerLeitor() throws DadoInvalidoException {
        Leitor leitor = lerLeitor();
        biblioteca.removerLeitor(leitor);
        salvar();
        System.out.println(leitor.getNome() + " foi removido(a).");
    }

    // Circulação

    private void emprestar() throws BibliotecaException {
        Leitor leitor = lerLeitor();
        Exemplar exemplar = lerExemplar();
        Emprestimo emprestimo = emprestimoServico.emprestar(leitor, exemplar);
        salvar();
        System.out.println("Empréstimo registrado. Devolução até "
                + DataSistema.formatar(emprestimo.getDataPrevista()) + ".");
    }

    private void devolver() throws BibliotecaException {
        Exemplar exemplar = lerExemplar();
        Multa multa = emprestimoServico.devolver(exemplar);
        salvar();
        String resultado = "Devolução registrada.";
        if (multa != null) {
            resultado += " Multa de R$ " + multa.getValor() + " por " + multa.getEmprestimo().diasDeAtraso()
                    + " dia(s) de atraso.";
        }
        if (exemplar.getEstado() == EstadoExemplar.RESERVADO) {
            resultado += " O exemplar ficou separado para " + exemplar.getLeitorDaReserva().getNome() + ".";
        }
        System.out.println(resultado);
    }

    private void renovar() throws BibliotecaException {
        Emprestimo emprestimo = lerEmprestimo();
        emprestimoServico.renovar(emprestimo);
        salvar();
        System.out.println("Empréstimo renovado. Nova devolução até "
                + DataSistema.formatar(emprestimo.getDataPrevista()) + ".");
    }

    private void reservar() throws BibliotecaException {
        Leitor leitor = lerLeitor();
        Material material = lerMaterial();
        Reserva reserva = reservaServico.reservar(leitor, material);
        salvar();
        System.out.println("Reserva " + reserva.getId() + " registrada para " + leitor.getNome() + " em "
                + material.getTitulo() + ".");
    }

    private void cancelarReserva() throws BibliotecaException {
        Reserva reserva = lerReserva();
        reservaServico.cancelar(reserva);
        salvar();
        System.out.println("Reserva " + reserva.getId() + " cancelada.");
    }

    private void pagarMulta() throws BibliotecaException {
        Multa multa = lerMulta();
        emprestimoServico.pagarMulta(multa);
        salvar();
        System.out.println("Multa de R$ " + multa.getValor() + " paga por " + multa.getEmprestimo().getLeitor().getNome() + ".");
    }
}
