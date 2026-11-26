package br.ufrn.biblioteca.dados;

import br.ufrn.biblioteca.enums.EstadoExemplar;
import br.ufrn.biblioteca.enums.StatusReserva;
import br.ufrn.biblioteca.excecao.DadoInvalidoException;
import br.ufrn.biblioteca.modelo.Autor;
import br.ufrn.biblioteca.modelo.Emprestimo;
import br.ufrn.biblioteca.modelo.Exemplar;
import br.ufrn.biblioteca.modelo.Leitor;
import br.ufrn.biblioteca.modelo.Material;
import br.ufrn.biblioteca.modelo.Multa;
import br.ufrn.biblioteca.modelo.Reserva;
import br.ufrn.biblioteca.modelo.Usuario;

import java.io.Serializable;
import java.util.ArrayList;

public class Biblioteca implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<Autor> autores = new ArrayList<>();
    private ArrayList<Material> materiais = new ArrayList<>();
    private ArrayList<Exemplar> exemplares = new ArrayList<>();
    private ArrayList<Emprestimo> emprestimos = new ArrayList<>();
    private ArrayList<Reserva> reservas = new ArrayList<>();
    private ArrayList<Multa> multas = new ArrayList<>();
    private int proximoId = 1;

    public int gerarId() {
        return proximoId++;
    }

    // Usuários

    public void adicionarUsuario(Usuario usuario) throws DadoInvalidoException {
        if (buscarUsuarioPorLogin(usuario.getLogin()) != null) {
            throw new DadoInvalidoException("Já existe um usuário com o login " + usuario.getLogin() + ".");
        }
        usuarios.add(usuario);
    }

    public Usuario buscarUsuarioPorId(int id) {
        for (Usuario usuario : usuarios) {
            if (usuario.getId() == id) {
                return usuario;
            }
        }
        return null;
    }

    public Usuario buscarUsuarioPorLogin(String login) {
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equals(login)) {
                return usuario;
            }
        }
        return null;
    }

    public Leitor buscarLeitorPorId(int id) {
        Usuario usuario = buscarUsuarioPorId(id);
        if (usuario instanceof Leitor) {
            return (Leitor) usuario;
        }
        return null;
    }

    public ArrayList<Leitor> listarLeitores() {
        ArrayList<Leitor> leitores = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Leitor) {
                leitores.add((Leitor) usuario);
            }
        }
        return leitores;
    }

    public void removerLeitor(Leitor leitor) throws DadoInvalidoException {
        if (!emprestimosAtivosDe(leitor).isEmpty()) {
            throw new DadoInvalidoException(leitor.getNome() + " ainda está com empréstimo ativo.");
        }
        usuarios.remove(leitor);
    }

    // Autores e materiais

    public void adicionarAutor(Autor autor) {
        autores.add(autor);
    }

    public void adicionarMaterial(Material material) {
        materiais.add(material);
    }

    public Material buscarMaterialPorId(int id) {
        for (Material material : materiais) {
            if (material.getId() == id) {
                return material;
            }
        }
        return null;
    }

    public ArrayList<Material> buscarPorTitulo(String trecho) {
        ArrayList<Material> encontrados = new ArrayList<>();
        String procurado = trecho.toLowerCase();
        for (Material material : materiais) {
            if (material.getTitulo().toLowerCase().contains(procurado)) {
                encontrados.add(material);
            }
        }
        return encontrados;
    }

    // Os exemplares saem junto, porque não faz sentido manter cópia de um material que não existe mais.
    public void removerMaterial(Material material) throws DadoInvalidoException {
        ArrayList<Exemplar> doMaterial = exemplaresDe(material);
        for (Exemplar exemplar : doMaterial) {
            if (estaEmUso(exemplar)) {
                throw new DadoInvalidoException(material.getTitulo() + " tem exemplar emprestado ou reservado.");
            }
        }
        exemplares.removeAll(doMaterial);
        materiais.remove(material);
    }

    // Exemplares

    public void adicionarExemplar(Exemplar exemplar) throws DadoInvalidoException {
        if (buscarExemplarPorTombo(exemplar.getCodigoTombo()) != null) {
            throw new DadoInvalidoException("Já existe um exemplar com o tombo " + exemplar.getCodigoTombo() + ".");
        }
        exemplares.add(exemplar);
    }

    public Exemplar buscarExemplarPorTombo(String codigoTombo) {
        for (Exemplar exemplar : exemplares) {
            if (exemplar.getCodigoTombo().equalsIgnoreCase(codigoTombo)) {
                return exemplar;
            }
        }
        return null;
    }

    public ArrayList<Exemplar> exemplaresDe(Material material) {
        ArrayList<Exemplar> lista = new ArrayList<>();
        for (Exemplar exemplar : exemplares) {
            if (exemplar.getMaterial() == material) {
                lista.add(exemplar);
            }
        }
        return lista;
    }

    public void removerExemplar(Exemplar exemplar) throws DadoInvalidoException {
        if (estaEmUso(exemplar)) {
            throw new DadoInvalidoException("O exemplar " + exemplar.getCodigoTombo() + " está emprestado ou reservado.");
        }
        exemplares.remove(exemplar);
    }

    private boolean estaEmUso(Exemplar exemplar) {
        return exemplar.getEstado() == EstadoExemplar.EMPRESTADO
                || exemplar.getEstado() == EstadoExemplar.RESERVADO;
    }

    // Empréstimos

    public void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimos.add(emprestimo);
    }

    public Emprestimo buscarEmprestimoPorId(int id) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getId() == id) {
                return emprestimo;
            }
        }
        return null;
    }

    public Emprestimo buscarEmprestimoAtivo(Exemplar exemplar) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getExemplar() == exemplar && emprestimo.estaAtivo()) {
                return emprestimo;
            }
        }
        return null;
    }

    public ArrayList<Emprestimo> emprestimosDe(Leitor leitor) {
        ArrayList<Emprestimo> lista = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getLeitor() == leitor) {
                lista.add(emprestimo);
            }
        }
        return lista;
    }

    public ArrayList<Emprestimo> emprestimosAtivosDe(Leitor leitor) {
        ArrayList<Emprestimo> lista = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimosDe(leitor)) {
            if (emprestimo.estaAtivo()) {
                lista.add(emprestimo);
            }
        }
        return lista;
    }

    public boolean leitorEstaComMaterial(Leitor leitor, Material material) {
        for (Emprestimo emprestimo : emprestimosAtivosDe(leitor)) {
            if (emprestimo.getExemplar().getMaterial() == material) {
                return true;
            }
        }
        return false;
    }

    public boolean leitorEstaBloqueado(Leitor leitor) {
        for (Multa multa : multasDe(leitor)) {
            if (multa.estaPendente()) {
                return true;
            }
        }
        for (Emprestimo emprestimo : emprestimosAtivosDe(leitor)) {
            if (emprestimo.estaAtrasado()) {
                return true;
            }
        }
        return false;
    }

    // Reservas

    public void adicionarReserva(Reserva reserva) {
        reservas.add(reserva);
    }

    public Reserva buscarReservaPorId(int id) {
        for (Reserva reserva : reservas) {
            if (reserva.getId() == id) {
                return reserva;
            }
        }
        return null;
    }

    public ArrayList<Reserva> reservasDe(Leitor leitor) {
        ArrayList<Reserva> lista = new ArrayList<>();
        for (Reserva reserva : reservas) {
            if (reserva.getLeitor() == leitor) {
                lista.add(reserva);
            }
        }
        return lista;
    }

    // A lista guarda as reservas na ordem em que foram feitas, então a primeira encontrada é a mais antiga.
    public Reserva primeiraReservaNaFila(Material material) {
        for (Reserva reserva : reservas) {
            if (reserva.getMaterial() == material && reserva.getStatus() == StatusReserva.NA_FILA) {
                return reserva;
            }
        }
        return null;
    }

    // Multas

    public void adicionarMulta(Multa multa) {
        multas.add(multa);
    }

    public Multa buscarMultaPorId(int id) {
        for (Multa multa : multas) {
            if (multa.getId() == id) {
                return multa;
            }
        }
        return null;
    }

    public ArrayList<Multa> multasDe(Leitor leitor) {
        ArrayList<Multa> lista = new ArrayList<>();
        for (Multa multa : multas) {
            if (multa.getEmprestimo().getLeitor() == leitor) {
                lista.add(multa);
            }
        }
        return lista;
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public ArrayList<Autor> getAutores() {
        return autores;
    }

    public ArrayList<Material> getMateriais() {
        return materiais;
    }

    public ArrayList<Exemplar> getExemplares() {
        return exemplares;
    }

    public ArrayList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }

    public ArrayList<Reserva> getReservas() {
        return reservas;
    }

    public ArrayList<Multa> getMultas() {
        return multas;
    }
}
