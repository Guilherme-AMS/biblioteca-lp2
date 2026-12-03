package br.ufrn.biblioteca.web;

import br.ufrn.biblioteca.dados.ArquivoBiblioteca;
import br.ufrn.biblioteca.dados.Biblioteca;
import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.enums.Perfil;
import br.ufrn.biblioteca.excecao.AcessoNegadoException;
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
import br.ufrn.biblioteca.servico.AutenticacaoServico;
import br.ufrn.biblioteca.servico.DataSistema;
import br.ufrn.biblioteca.servico.EmprestimoServico;
import br.ufrn.biblioteca.servico.ReservaServico;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Interface Web local usando apenas o HttpServer nativo do JDK 17, sem alterar nenhuma regra ou tela do terminal.
public class WebMain {

    private static final int PORTA = 8080;
    private static final Path ARQUIVO_HTML = Path.of("src/br/ufrn/biblioteca/web/index.html");

    private final Biblioteca biblioteca;
    private final EmprestimoServico emprestimoServico;
    private final ReservaServico reservaServico;
    private final AutenticacaoServico autenticacao;

    public WebMain(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.emprestimoServico = new EmprestimoServico(biblioteca);
        this.reservaServico = new ReservaServico(biblioteca);
        this.autenticacao = new AutenticacaoServico(biblioteca);
    }

    public static void main(String[] args) throws Exception {
        Biblioteca biblioteca = ArquivoBiblioteca.carregar();
        WebMain app = new WebMain(biblioteca);
        app.iniciar();
    }

    public void iniciar() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORTA), 0);

        server.createContext("/", this::servirHtml);
        server.createContext("/api/estado", ex -> executar(ex, false, this::estado));
        server.createContext("/api/login", ex -> executar(ex, true, this::login));
        server.createContext("/api/logout", ex -> executar(ex, true, this::logout));
        server.createContext("/api/emprestar", ex -> executar(ex, true, this::emprestar));
        server.createContext("/api/devolver", ex -> executar(ex, true, this::devolver));
        server.createContext("/api/renovar", ex -> executar(ex, true, this::renovar));
        server.createContext("/api/reservar", ex -> executar(ex, true, this::reservar));
        server.createContext("/api/cancelar-reserva", ex -> executar(ex, true, this::cancelarReserva));
        server.createContext("/api/pagar-multa", ex -> executar(ex, true, this::pagarMulta));
        server.createContext("/api/perdoar-multa", ex -> executar(ex, true, this::perdoarMulta));
        server.createContext("/api/avancar-data", ex -> executar(ex, true, this::avancarData));
        server.createContext("/api/manutencao", ex -> executar(ex, true, this::manutencao));

        server.setExecutor(null);
        server.start();
        System.out.println("Interface Web da Biblioteca rodando em: http://localhost:" + PORTA);
        System.out.println("Pressione Ctrl+C para encerrar.");
    }

    @FunctionalInterface
    private interface AcaoApi {
        String handle(Map<String, String> params) throws BibliotecaException;
    }

    private synchronized void executar(HttpExchange ex, boolean postOnly, AcaoApi acao) throws IOException {
        try {
            if (postOnly && !"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"erro\":\"Método não permitido.\"}");
                return;
            }
            Map<String, String> params = postOnly ? lerForm(ex) : new HashMap<>();
            String json = acao.handle(params);
            enviarJson(ex, 200, json);
        } catch (BibliotecaException e) {
            String erro = "{\"erro\":" + q(e.getMessage()) + ",\"tipo\":" + q(e.getClass().getSimpleName()) + "}";
            enviarJson(ex, 400, erro);
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Erro inesperado.";
            enviarJson(ex, 500, "{\"erro\":" + q(msg) + ",\"tipo\":" + q(e.getClass().getSimpleName()) + "}");
        }
    }

    private void servirHtml(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            enviarTexto(ex, 404, "text/plain; charset=UTF-8", "Não encontrado");
            return;
        }
        String html = Files.readString(ARQUIVO_HTML, StandardCharsets.UTF_8);
        enviarTexto(ex, 200, "text/html; charset=UTF-8", html);
    }

    private String login(Map<String, String> p) throws BibliotecaException {
        Usuario u = autenticacao.entrar(p.getOrDefault("login", "").trim(), p.getOrDefault("senha", ""));
        return "{\"mensagem\":" + q("Bem-vindo(a), " + u.getNome() + "!") + "}";
    }

    private String logout(Map<String, String> p) {
        autenticacao.sair();
        return "{\"mensagem\":\"Sessão encerrada.\"}";
    }

    private String emprestar(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Leitor leitor = buscarLeitor(lerInt(p, "leitorId"));
        Exemplar exemplar = buscarExemplar(p.getOrDefault("tombo", "").trim());
        Emprestimo emp = emprestimoServico.emprestar(leitor, exemplar);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Empréstimo #" + emp.getId() + " registrado. Devolução até "
                + DataSistema.formatar(emp.getDataPrevista()) + ".") + "}";
    }

    private String devolver(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Exemplar exemplar = buscarExemplar(p.getOrDefault("tombo", "").trim());
        Multa multa = emprestimoServico.devolver(exemplar);
        ArquivoBiblioteca.salvar(biblioteca);
        String msg = "Devolução de " + exemplar.getCodigoTombo() + " registrada.";
        if (multa != null) {
            msg += " Multa #" + multa.getId() + " de R$ " + multa.getValor()
                    + " (" + multa.getEmprestimo().diasDeAtraso() + " dia(s) de atraso).";
        }
        if (exemplar.getEstado() == EstadoExemplar.RESERVADO) {
            msg += " Separado para reserva de " + exemplar.getLeitorDaReserva().getNome() + ".";
        }
        return "{\"mensagem\":" + q(msg) + "}";
    }

    private String renovar(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.LEITOR, Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Emprestimo emp = biblioteca.buscarEmprestimoPorId(lerInt(p, "emprestimoId"));
        if (emp == null) {
            throw new DadoInvalidoException("Empréstimo não encontrado.");
        }
        Usuario logado = autenticacao.getUsuarioLogado();
        if (logado.getPerfil() == Perfil.LEITOR && emp.getLeitor() != logado.getLeitor()) {
            throw new AcessoNegadoException("Esse empréstimo não é seu.");
        }
        emprestimoServico.renovar(emp);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Empréstimo #" + emp.getId() + " renovado até "
                + DataSistema.formatar(emp.getDataPrevista()) + ".") + "}";
    }

    private String reservar(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.LEITOR, Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Usuario logado = autenticacao.getUsuarioLogado();
        Leitor leitor = logado.getPerfil() == Perfil.LEITOR
                ? logado.getLeitor()
                : buscarLeitor(lerInt(p, "leitorId"));
        Material material = biblioteca.buscarMaterialPorId(lerInt(p, "materialId"));
        if (material == null) {
            throw new DadoInvalidoException("Material não encontrado.");
        }
        Reserva r = reservaServico.reservar(leitor, material);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Reserva #" + r.getId() + " registrada na fila de " + material.getTitulo() + ".") + "}";
    }

    private String cancelarReserva(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.LEITOR, Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Reserva r = biblioteca.buscarReservaPorId(lerInt(p, "reservaId"));
        if (r == null) {
            throw new DadoInvalidoException("Reserva não encontrada.");
        }
        Usuario logado = autenticacao.getUsuarioLogado();
        if (logado.getPerfil() == Perfil.LEITOR && r.getLeitor() != logado.getLeitor()) {
            throw new AcessoNegadoException("Essa reserva não é sua.");
        }
        reservaServico.cancelar(r);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Reserva #" + r.getId() + " cancelada.") + "}";
    }

    private String pagarMulta(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Multa m = buscarMulta(lerInt(p, "multaId"));
        emprestimoServico.pagarMulta(m);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Multa #" + m.getId() + " (R$ " + m.getValor() + ") paga com sucesso.") + "}";
    }

    private String perdoarMulta(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.ADMINISTRADOR);
        Multa m = buscarMulta(lerInt(p, "multaId"));
        String motivo = p.getOrDefault("motivo", "").trim();
        emprestimoServico.perdoarMulta(m, motivo);
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Multa #" + m.getId() + " (R$ " + m.getValor() + ") perdoada.") + "}";
    }

    private String avancarData(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.ADMINISTRADOR);
        int dias = lerInt(p, "dias");
        if (dias <= 0) {
            throw new DadoInvalidoException("Informe uma quantidade positiva de dias.");
        }
        DataSistema.avancarDias(dias);
        return "{\"mensagem\":" + q("Data do sistema avançada para " + DataSistema.formatar(DataSistema.getHoje()) + ".") + "}";
    }

    private String manutencao(Map<String, String> p) throws BibliotecaException {
        autenticacao.verificarPerfil(Perfil.BIBLIOTECARIO, Perfil.ADMINISTRADOR);
        Exemplar ex = buscarExemplar(p.getOrDefault("tombo", "").trim());
        String acao = p.getOrDefault("acao", "");
        if ("enviar".equals(acao)) {
            ex.enviarParaManutencao();
        } else if ("retornar".equals(acao)) {
            ex.retornarDaManutencao();
        } else {
            throw new DadoInvalidoException("Ação inválida.");
        }
        ArquivoBiblioteca.salvar(biblioteca);
        return "{\"mensagem\":" + q("Exemplar " + ex.getCodigoTombo() + " agora está " + ex.getEstado() + ".") + "}";
    }

    private String estado(Map<String, String> p) {
        Usuario logado = autenticacao.getUsuarioLogado();
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"dataSistema\":").append(q(DataSistema.formatar(DataSistema.getHoje()))).append(",");
        if (logado == null) {
            sb.append("\"usuario\":null}");
            return sb.toString();
        }

        boolean ehLeitor = logado.getPerfil() == Perfil.LEITOR;
        Leitor leitorLogado = logado.getLeitor();

        sb.append("\"usuario\":{")
                .append("\"nome\":").append(q(logado.getNome())).append(",")
                .append("\"login\":").append(q(logado.getLogin())).append(",")
                .append("\"perfil\":").append(q(logado.getPerfil().name())).append(",")
                .append("\"perfilDescricao\":").append(q(logado.getPerfil().getDescricao())).append(",")
                .append("\"leitorId\":").append(leitorLogado != null ? leitorLogado.getId() : "null").append(",")
                .append("\"bloqueado\":").append(leitorLogado != null && biblioteca.leitorEstaBloqueado(leitorLogado))
                .append("},");

        // Materiais
        sb.append("\"materiais\":[");
        ArrayList<Material> mats = biblioteca.getMateriais();
        for (int i = 0; i < mats.size(); i++) {
            Material m = mats.get(i);
            ArrayList<Exemplar> exs = biblioteca.exemplaresDe(m);
            int disp = 0;
            for (Exemplar e : exs) {
                if (e.getEstado() == EstadoExemplar.DISPONIVEL) disp++;
            }
            if (i > 0) sb.append(",");
            sb.append("{")
                    .append("\"id\":").append(m.getId()).append(",")
                    .append("\"titulo\":").append(q(m.getTitulo())).append(",")
                    .append("\"ano\":").append(m.getAno()).append(",")
                    .append("\"tipo\":").append(q(tipoMaterial(m))).append(",")
                    .append("\"autores\":").append(q(nomesAutores(m))).append(",")
                    .append("\"prazoMaximo\":").append(m.getPrazoMaximo()).append(",")
                    .append("\"multaDiaria\":").append(q(m.getMultaDiaria().toPlainString())).append(",")
                    .append("\"podeRenovar\":").append(m.podeRenovar()).append(",")
                    .append("\"disponiveis\":").append(disp).append(",")
                    .append("\"totalExemplares\":").append(exs.size()).append(",")
                    .append("\"exemplares\":[");
            for (int j = 0; j < exs.size(); j++) {
                Exemplar e = exs.get(j);
                if (j > 0) sb.append(",");
                sb.append("{")
                        .append("\"tombo\":").append(q(e.getCodigoTombo())).append(",")
                        .append("\"estado\":").append(q(e.getEstado().name())).append(",")
                        .append("\"valorReposicao\":").append(q(e.getValorReposicao().toPlainString())).append(",")
                        .append("\"reservadoPara\":").append(e.getLeitorDaReserva() != null ? q(e.getLeitorDaReserva().getNome()) : "null")
                        .append("}");
            }
            sb.append("]}");
        }
        sb.append("],");

        // Leitores (visível para bib/admin)
        sb.append("\"leitores\":[");
        if (!ehLeitor) {
            ArrayList<Leitor> leitores = biblioteca.listarLeitores();
            for (int i = 0; i < leitores.size(); i++) {
                Leitor l = leitores.get(i);
                Usuario u = biblioteca.buscarUsuarioDaPessoa(l);
                if (i > 0) sb.append(",");
                sb.append("{")
                        .append("\"id\":").append(l.getId()).append(",")
                        .append("\"nome\":").append(q(l.getNome())).append(",")
                        .append("\"cpf\":").append(q(l.getCpfFormatado())).append(",")
                        .append("\"vinculo\":").append(q(l.getVinculo().toString())).append(",")
                        .append("\"login\":").append(u != null ? q(u.getLogin()) : "null").append(",")
                        .append("\"bloqueado\":").append(biblioteca.leitorEstaBloqueado(l)).append(",")
                        .append("\"ativos\":").append(biblioteca.emprestimosAtivosDe(l).size()).append(",")
                        .append("\"limite\":").append(l.getLimiteEmprestimos())
                        .append("}");
            }
        }
        sb.append("],");

        // Empréstimos
        ArrayList<Emprestimo> emps = ehLeitor ? biblioteca.emprestimosDe(leitorLogado) : biblioteca.getEmprestimos();
        sb.append("\"emprestimos\":[");
        for (int i = 0; i < emps.size(); i++) {
            Emprestimo e = emps.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
                    .append("\"id\":").append(e.getId()).append(",")
                    .append("\"leitor\":").append(q(e.getLeitor().getNome())).append(",")
                    .append("\"leitorId\":").append(e.getLeitor().getId()).append(",")
                    .append("\"titulo\":").append(q(e.getExemplar().getMaterial().getTitulo())).append(",")
                    .append("\"tombo\":").append(q(e.getExemplar().getCodigoTombo())).append(",")
                    .append("\"dataEmprestimo\":").append(q(DataSistema.formatar(e.getDataEmprestimo()))).append(",")
                    .append("\"dataPrevista\":").append(q(DataSistema.formatar(e.getDataPrevista()))).append(",")
                    .append("\"dataDevolucao\":").append(e.getDataDevolucao() != null ? q(DataSistema.formatar(e.getDataDevolucao())) : "null").append(",")
                    .append("\"renovacoes\":").append(e.getRenovacoes()).append(",")
                    .append("\"status\":").append(q(e.getStatus().name())).append(",")
                    .append("\"atrasado\":").append(e.estaAtrasado()).append(",")
                    .append("\"diasAtraso\":").append(e.diasDeAtraso())
                    .append("}");
        }
        sb.append("],");

        // Reservas
        ArrayList<Reserva> res = ehLeitor ? biblioteca.reservasDe(leitorLogado) : biblioteca.getReservas();
        sb.append("\"reservas\":[");
        for (int i = 0; i < res.size(); i++) {
            Reserva r = res.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
                    .append("\"id\":").append(r.getId()).append(",")
                    .append("\"leitor\":").append(q(r.getLeitor().getNome())).append(",")
                    .append("\"titulo\":").append(q(r.getMaterial().getTitulo())).append(",")
                    .append("\"dataReserva\":").append(q(DataSistema.formatar(r.getDataReserva()))).append(",")
                    .append("\"prazoRetirada\":").append(r.getPrazoRetirada() != null ? q(DataSistema.formatar(r.getPrazoRetirada())) : "null").append(",")
                    .append("\"status\":").append(q(r.getStatus().name())).append(",")
                    .append("\"ativa\":").append(r.getStatus().estaAtiva())
                    .append("}");
        }
        sb.append("],");

        // Multas
        ArrayList<Multa> multas = ehLeitor ? biblioteca.multasDe(leitorLogado) : biblioteca.getMultas();
        sb.append("\"multas\":[");
        for (int i = 0; i < multas.size(); i++) {
            Multa m = multas.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
                    .append("\"id\":").append(m.getId()).append(",")
                    .append("\"leitor\":").append(q(m.getEmprestimo().getLeitor().getNome())).append(",")
                    .append("\"titulo\":").append(q(m.getEmprestimo().getExemplar().getMaterial().getTitulo())).append(",")
                    .append("\"valor\":").append(q(m.getValor().toPlainString())).append(",")
                    .append("\"status\":").append(q(m.getStatus().name())).append(",")
                    .append("\"pendente\":").append(m.estaPendente()).append(",")
                    .append("\"motivoPerdao\":").append(m.getMotivoPerdao() != null ? q(m.getMotivoPerdao()) : "null")
                    .append("}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private Leitor buscarLeitor(int id) throws DadoInvalidoException {
        Leitor l = biblioteca.buscarLeitorPorId(id);
        if (l == null) throw new DadoInvalidoException("Não existe leitor com id " + id + ".");
        return l;
    }

    private Exemplar buscarExemplar(String tombo) throws DadoInvalidoException {
        Exemplar e = biblioteca.buscarExemplarPorTombo(tombo);
        if (e == null) throw new DadoInvalidoException("Não existe exemplar com o tombo " + tombo + ".");
        return e;
    }

    private Multa buscarMulta(int id) throws DadoInvalidoException {
        Multa m = biblioteca.buscarMultaPorId(id);
        if (m == null) throw new DadoInvalidoException("Não existe multa com id " + id + ".");
        return m;
    }

    private int lerInt(Map<String, String> p, String chave) throws DadoInvalidoException {
        String raw = p.getOrDefault(chave, "").trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new DadoInvalidoException("Valor inválido para " + chave + ".");
        }
    }

    private String tipoMaterial(Material m) {
        if (m instanceof Livro) return "Livro";
        if (m instanceof Periodico) return "Periódico";
        if (m instanceof TrabalhoAcademico) return "Trabalho Acadêmico";
        return "Material";
    }

    private String nomesAutores(Material m) {
        StringBuilder sb = new StringBuilder();
        ArrayList<Autor> autores = m.getAutores();
        for (int i = 0; i < autores.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(autores.get(i).getNome());
        }
        return sb.toString();
    }

    private Map<String, String> lerForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        if (body.isBlank()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private void enviarJson(HttpExchange ex, int status, String json) throws IOException {
        enviarTexto(ex, status, "application/json; charset=UTF-8", json);
    }

    private void enviarTexto(HttpExchange ex, int status, String contentType, String texto) throws IOException {
        byte[] bytes = texto.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String q(String s) {
        if (s == null) return "null";
        String escaped = s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
        return "\"" + escaped + "\"";
    }
}
