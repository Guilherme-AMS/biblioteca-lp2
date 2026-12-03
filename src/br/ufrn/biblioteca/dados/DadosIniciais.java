package br.ufrn.biblioteca.dados;

import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.enums.TipoTrabalho;
import br.ufrn.biblioteca.excecao.BibliotecaException;
import br.ufrn.biblioteca.modelo.Autor;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Livro;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Periodico;
import br.ufrn.biblioteca.modelo.Pessoa;
import br.ufrn.biblioteca.modelo.Reserva;
import br.ufrn.biblioteca.modelo.TrabalhoAcademico;
import br.ufrn.biblioteca.modelo.Usuario;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.vinculos.VinculoAluno;
import br.ufrn.biblioteca.vinculos.VinculoBibliotecario;
import br.ufrn.biblioteca.vinculos.VinculoComunidade;
import br.ufrn.biblioteca.vinculos.VinculoProfessor;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DadosIniciais {

    public static Biblioteca criar() throws BibliotecaException {
        Biblioteca b = new Biblioteca();
        LocalDate hoje = DataSistema.getHoje();

        // Bibliotecários e administrador
        Pessoa ana = new Pessoa(b.gerarId(), "Ana Souza", "111.111.111-11", "Rua do Sol, 10, Natal", "1000001",
                new VinculoBibliotecario("Integral"));
        b.adicionarPessoa(ana);
        b.adicionarUsuario(new Usuario(ana, "admin", "admin123", Perfil.ADMINISTRADOR));

        Pessoa carlos = new Pessoa(b.gerarId(), "Carlos Lima", "222.222.222-22", "Av. Salgado Filho, 200, Natal",
                "1000002", new VinculoBibliotecario("Manhã"));
        b.adicionarPessoa(carlos);
        b.adicionarUsuario(new Usuario(carlos, "bib", "bib123", Perfil.BIBLIOTECARIO));

        // Leitores
        Leitor maria = new Leitor(b.gerarId(), "Maria Oliveira", "333.333.333-33", "Rua das Palmeiras, 30, Natal",
                null, new VinculoAluno("20230012345", "Tecnologia da Informação"));
        b.adicionarPessoa(maria);
        b.adicionarUsuario(new Usuario(maria, "maria", "123", Perfil.LEITOR));

        Leitor joao = new Leitor(b.gerarId(), "João Pereira", "444.444.444-44", "Rua dos Coqueiros, 50, Natal",
                "1234567", new VinculoProfessor("DIMAp"));
        b.adicionarPessoa(joao);
        b.adicionarUsuario(new Usuario(joao, "joao", "123", Perfil.LEITOR));

        Leitor pedro = new Leitor(b.gerarId(), "Pedro Santos", "555.555.555-55", "Rua das Flores, 100, Natal", null,
                new VinculoComunidade(hoje.plusMonths(6)));
        b.adicionarPessoa(pedro);
        b.adicionarUsuario(new Usuario(pedro, "pedro", "123", Perfil.LEITOR));

        Leitor carla = new Leitor(b.gerarId(), "Carla Mendes", "777.777.777-77", "Av. Prudente de Morais, 420, Natal",
                null, new VinculoAluno("20240098765", "Engenharia de Software"));
        b.adicionarPessoa(carla);
        b.adicionarUsuario(new Usuario(carla, "carla", "123", Perfil.LEITOR));

        // Aluno sem vínculo ativo (matrícula trancada)
        Leitor rafael = new Leitor(b.gerarId(), "Rafael Costa", "888.888.888-88", "Rua Potengi, 85, Natal", null,
                new VinculoAluno("20220054321", "Ciência da Computação", false));
        b.adicionarPessoa(rafael);
        b.adicionarUsuario(new Usuario(rafael, "rafael", "123", Perfil.LEITOR));

        // Leitor sem conta de acesso
        b.adicionarPessoa(new Leitor(b.gerarId(), "Lucas Ferreira", "666.666.666-66", "Rua do Mar, 5, Natal", null,
                new VinculoComunidade(hoje.plusMonths(6))));

        // Autores
        Autor machado = new Autor("Machado de Assis", "Brasileira");
        Autor deitel = new Autor("Paul Deitel", "Americana");
        Autor lucas = new Autor("Lucas Mendes", "Brasileira");
        Autor martin = new Autor("Robert C. Martin", "Americana");
        Autor elmasri = new Autor("Ramez Elmasri", "Egípcia");
        b.adicionarAutor(machado);
        b.adicionarAutor(deitel);
        b.adicionarAutor(lucas);
        b.adicionarAutor(martin);
        b.adicionarAutor(elmasri);

        // Materiais
        Material domCasmurro = new Livro(b.gerarId(), "Dom Casmurro", 1899, "978-8535910667", "Penguin", 1);
        domCasmurro.adicionarAutor(machado);

        Material bras = new Livro(b.gerarId(), "Memórias Póstumas de Brás Cubas", 1881, "978-8535911664",
                "Penguin", 1);
        bras.adicionarAutor(machado);

        Material java = new Livro(b.gerarId(), "Java: Como Programar", 2016, "978-8543004792", "Pearson", 10);
        java.adicionarAutor(deitel);

        Material revista = new Periodico(b.gerarId(), "Revista Brasileira de Informática na Educação", 2024,
                "1414-5685", 32, 1);
        revista.adicionarAutor(new Autor("Comissão Editorial SBC", "Brasileira"));

        Material tcc = new TrabalhoAcademico(b.gerarId(), "Sistema de Gestão de Bibliotecas em Java", 2024,
                TipoTrabalho.TCC, "Profa. Beatriz Costa");
        tcc.adicionarAutor(lucas);

        Material cleanCode = new Livro(b.gerarId(), "Código Limpo", 2009, "978-8576082675", "Alta Books", 1);
        cleanCode.adicionarAutor(martin);

        Material bancoDados = new Livro(b.gerarId(), "Sistemas de Banco de Dados", 2018, "978-8543025001",
                "Pearson", 7);
        bancoDados.adicionarAutor(elmasri);

        b.adicionarMaterial(domCasmurro);
        b.adicionarMaterial(bras);
        b.adicionarMaterial(java);
        b.adicionarMaterial(revista);
        b.adicionarMaterial(tcc);
        b.adicionarMaterial(cleanCode);
        b.adicionarMaterial(bancoDados);

        // Exemplares
        Exemplar domCasmurro1 = new Exemplar("T001", domCasmurro, new BigDecimal("45.00"));
        Exemplar domCasmurro2 = new Exemplar("T002", domCasmurro, new BigDecimal("45.00"));
        Exemplar bras1 = new Exemplar("T003", bras, new BigDecimal("40.00"));
        Exemplar java1 = new Exemplar("T004", java, new BigDecimal("320.00"));
        Exemplar java2 = new Exemplar("T005", java, new BigDecimal("320.00"));
        Exemplar revista1 = new Exemplar("T006", revista, new BigDecimal("30.00"));
        Exemplar tcc1 = new Exemplar("T007", tcc, new BigDecimal("80.00"));
        Exemplar clean1 = new Exemplar("T008", cleanCode, new BigDecimal("95.00"));
        Exemplar clean2 = new Exemplar("T009", cleanCode, new BigDecimal("95.00"));
        Exemplar bd1 = new Exemplar("T010", bancoDados, new BigDecimal("210.00"));

        b.adicionarExemplar(domCasmurro1);
        b.adicionarExemplar(domCasmurro2);
        b.adicionarExemplar(bras1);
        b.adicionarExemplar(java1);
        b.adicionarExemplar(java2);
        b.adicionarExemplar(revista1);
        b.adicionarExemplar(tcc1);
        b.adicionarExemplar(clean1);
        b.adicionarExemplar(clean2);
        b.adicionarExemplar(bd1);

        // Exemplar em manutenção
        clean2.enviarParaManutencao();

        // 1) Maria: empréstimo ativo e vencido há 6 dias (bloqueada por atraso)
        domCasmurro1.emprestar(maria);
        b.adicionarEmprestimo(new Emprestimo(b.gerarId(), maria, domCasmurro1, hoje.minusDays(20),
                hoje.minusDays(6)));

        // 2) Carla: empréstimo já devolvido com atraso, gerando multa PENDENTE (bloqueada por multa)
        Emprestimo empCarla = new Emprestimo(b.gerarId(), carla, bras1, hoje.minusDays(18), hoje.minusDays(4));
        empCarla.registrarDevolucao();
        b.adicionarEmprestimo(empCarla);
        b.adicionarMulta(new Multa(b.gerarId(), empCarla, new BigDecimal("4.00")));

        // 3) Pedro: multa PAGA no histórico e empréstimo ativo do periódico T006
        Emprestimo empPedroAntigo = new Emprestimo(b.gerarId(), pedro, java1, hoje.minusDays(15), hoje.minusDays(4));
        empPedroAntigo.registrarDevolucao();
        b.adicionarEmprestimo(empPedroAntigo);
        Multa multaPaga = new Multa(b.gerarId(), empPedroAntigo, new BigDecimal("4.00"));
        multaPaga.pagar();
        b.adicionarMulta(multaPaga);

        revista1.emprestar(pedro);
        b.adicionarEmprestimo(new Emprestimo(b.gerarId(), pedro, revista1, hoje.minusDays(1), hoje.plusDays(2)));

        // 4) João: multa PERDOADA no histórico, empréstimo ativo no prazo (T010) e reserva na fila da revista
        Emprestimo empJoaoAntigo = new Emprestimo(b.gerarId(), joao, clean1, hoje.minusDays(33), hoje.minusDays(3));
        empJoaoAntigo.registrarDevolucao();
        b.adicionarEmprestimo(empJoaoAntigo);
        Multa multaPerdoada = new Multa(b.gerarId(), empJoaoAntigo, new BigDecimal("3.00"));
        multaPerdoada.perdoar("Participação em congresso");
        b.adicionarMulta(multaPerdoada);

        bd1.emprestar(joao);
        b.adicionarEmprestimo(new Emprestimo(b.gerarId(), joao, bd1, hoje.minusDays(5), hoje.plusDays(25)));

        // Reserva ativa na fila do periódico (que está emprestado ao Pedro)
        b.adicionarReserva(new Reserva(b.gerarId(), joao, revista));

        return b;
    }
}
