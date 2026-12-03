# Sistema de Gestão de Biblioteca

Trabalho final de Linguagem de Programação II (IMD/UFRN). Fizemos um sistema de biblioteca em Java 17 que roda no terminal e guarda os dados em arquivo.

## Equipe

| Nome |
|------|
| Guilherme Arboés Megiatto de Souza |
| Douglas Nunes da Silva |
| Pedro Henrique Fernandes Silva |

Repositório: https://github.com/Guilherme-AMS/biblioteca-lp2

## Como compilar e rodar

Usamos o JDK 17 (sem dependências externas). Na pasta do projeto:

**Interface de terminal:**
```
javac -d out $(find src -name "*.java")
java -cp out br.ufrn.biblioteca.Main
```

**Interface Web local (`http://localhost:8080`):**
```
javac -d out $(find src -name "*.java")
java -cp out br.ufrn.biblioteca.web.WebMain
```

No Windows (PowerShell), compilamos assim:

```
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out br.ufrn.biblioteca.Main
# ou para a interface Web:
java -cp out br.ufrn.biblioteca.web.WebMain
```

Ambas as interfaces compartilham os mesmos serviços (`EmprestimoServico`, `ReservaServico`, `AutenticacaoServico`, `DataSistema`) e o mesmo arquivo `dados/biblioteca.dat`. Na primeira execução, o sistema cria esse arquivo com os dados de exemplo. Para voltar ao começo, basta apagá-lo.

## Logins de teste

| Perfil | Login | Senha | Quem é |
|--------|-------|-------|--------|
| Administrador | admin | admin123 | Ana Souza |
| Bibliotecário | bib | bib123 | Carlos Lima |
| Aluno | maria | 123 | Maria Oliveira, já com Dom Casmurro (T001) atrasado |
| Professor | joao | 123 | João Pereira |
| Membro da comunidade | pedro | 123 | Pedro Santos |

Deixamos a Maria com um empréstimo vencido de propósito. Ela começa bloqueada e, ao devolver o T001, recebe uma multa. Para simular outros atrasos, o administrador pode avançar a data do sistema. Essa data volta ao dia real quando o programa é reiniciado.

## Telas

O sistema conta com duas interfaces independentes sobre a mesma camada de serviços:
- **Terminal (`menu`):** cada passo abre uma tela nova no terminal (boas-vindas, login, menu do perfil e telas de ação), desenhada pela classe `Tela`.
- **Web (`web`):** interface gráfica local servida em `http://localhost:8080` pela classe `WebMain` (usando o `HttpServer` nativo do JDK 17) com `index.html`, permitindo login por perfil, busca no catálogo, empréstimo, devolução, renovação, reservas, multas, manutenção de exemplares e avanço de data.

## Organização

- `enums`: perfis, estados do exemplar e status de empréstimo, reserva e multa.
- `excecao`: `BibliotecaException` e as exceções específicas de cada regra.
- `modelo`: pessoas, leitores, usuários de acesso, vínculos, acervo, empréstimos, reservas e multas.
- `vinculos`: especializações de `Vinculo` (`VinculoAluno`, `VinculoProfessor`, `VinculoComunidade` e `VinculoBibliotecario`).
- `servico`: regras de empréstimo, reserva e login, além da data do sistema.
- `dados`: a classe `Biblioteca`, a gravação em arquivo e os dados iniciais.
- `menu`: as telas do terminal de cada perfil.
- `web`: interface Web local (`WebMain` e `index.html`) sobre os mesmos serviços do sistema.

## Funcionalidades

CRUD:
1. Cadastrar, listar, alterar e remover materiais (livro, periódico e trabalho acadêmico).
2. Cadastrar, listar, alterar e remover exemplares.
3. Cadastrar, listar, alterar e remover leitores (aluno, professor e membro da comunidade).

Além do CRUD:
4. Login e logout, com um menu diferente para cada perfil.
5. Realizar empréstimo.
6. Registrar devolução, com cálculo automático da multa.
7. Renovar empréstimo.
8. Reservar material, entrando na fila.
9. Cancelar reserva, passando o exemplar para o próximo da fila.
10. Pagar multa.
11. Perdoar multa (somente o administrador).
12. Enviar exemplar para manutenção e trazê-lo de volta.
13. Buscar por título, mostrando quantos exemplares estão disponíveis.
14. Consultar os próprios empréstimos, reservas e multas (leitor).
15. Avançar a data do sistema para simular atrasos (somente o administrador).

## Polimorfismo

- **Vínculo** (`VinculoAluno`, `VinculoProfessor`, `VinculoComunidade`, `VinculoBibliotecario`): `Pessoa` é separada de `Usuario` (acesso ao sistema) e compõe um `Vinculo`, que define o papel na biblioteca: limite de empréstimos, prazo, máximo de renovações e se pode emprestar naquele momento. O aluno depende do vínculo ativo (`VinculoAluno`), o membro depende da validade do cadastro (`VinculoComunidade`), só o professor leva trabalho acadêmico (`VinculoProfessor`) e o bibliotecário não empresta (`VinculoBibliotecario`). `Leitor` estende `Pessoa` e delega as regras para `getVinculo()`, de modo que o `EmprestimoServico` trata todos como `Leitor` sem saber qual é o vínculo concreto.
- **Material** (`Livro`, `Periodico`, `TrabalhoAcademico`): cada tipo tem seu prazo máximo e sua multa diária. Além disso, `Periodico` não pode ser renovado e `TrabalhoAcademico` só pode ser emprestado para quem pode levá-lo.
- **Menus**: `MenuPrincipal` abre o menu certo a partir do `Perfil` do `Usuario` (`MenuLeitor`, `MenuBibliotecario` ou `MenuAdministrador`), e `MenuAdministrador` estende `MenuBibliotecario` adicionando opções exclusivas.

## Regras de negócio implementadas

1. Cada vínculo de leitor tem um limite de empréstimos simultâneos: aluno 3, professor 5, comunidade 2 (`Vinculo`, `Leitor`, `EmprestimoServico`).
2. O prazo de devolução é o menor entre o prazo do leitor e o prazo máximo do material.
3. Quem tem multa pendente ou empréstimo atrasado fica bloqueado: não empresta, não renova e não reserva (`Biblioteca.leitorEstaBloqueado`).
4. Aluno sem vínculo ativo não pode emprestar (`VinculoAluno`).
5. Membro da comunidade com cadastro vencido não pode emprestar. A comparação usa a data do sistema (`VinculoComunidade`).
6. Trabalho acadêmico só é emprestado para professores (`TrabalhoAcademico`, `VinculoProfessor`).
7. O leitor não pode estar com dois exemplares do mesmo material.
8. O exemplar só muda de estado pelas transições permitidas. Por exemplo, um exemplar em manutenção não pode ser emprestado (`EstadoExemplar`, `Exemplar`).
9. Um exemplar reservado só pode ser emprestado para o leitor da reserva.
10. A renovação é recusada se o empréstimo estiver atrasado, se o limite de renovações do leitor já tiver sido atingido, se houver fila de reserva ou se o material for um periódico.
11. A multa vale a multa diária do material vezes os dias de atraso, calculada com `BigDecimal`.
12. A multa só pode ser paga ou perdoada enquanto está pendente. O perdão exige um motivo e só o administrador pode fazê-lo.
13. Só é possível reservar quando não há exemplar disponível. O leitor não pode reservar algo que já está com ele, nem ter duas reservas ativas do mesmo material.
14. A fila de reserva segue a ordem de chegada. Na devolução, o exemplar fica separado por 2 dias para o primeiro da fila.
15. Não se remove material com exemplar emprestado ou reservado, nem leitor com empréstimo ativo.
16. Login e código de tombo não podem se repetir.

## Regras identificadas e não implementadas

- Uma reserva que espera retirada deveria expirar sozinha depois do prazo de 2 dias, passando para o próximo da fila.
- Exemplar extraviado deveria gerar uma cobrança do valor de reposição e encerrar o empréstimo.
- Limite de reservas ativas por leitor.
- Teto para o valor da multa (por exemplo, o valor de reposição do exemplar).
- Suspensão temporária para quem atrasa com frequência.
- Impedir a remoção de leitor com multa pendente.
- Permitir renovação só nos últimos dias antes do vencimento.
- Avisar o leitor quando a reserva dele ficar disponível.

## Situações que podem impactar a aplicação

**1. Dois terminais abertos ao mesmo tempo.**
Situação: dois bibliotecários usam o sistema em computadores que apontam para a mesma pasta `dados`. Problema: cada programa carrega a `Biblioteca` inteira para a memória e, ao salvar, `ArquivoBiblioteca.salvar()` grava tudo por cima do arquivo, sem olhar o que o outro gravou. Impacto: o empréstimo registrado em um terminal some quando o outro salva, e o exemplar aparece disponível mesmo estando com alguém. Mitigação: criar um arquivo de trava enquanto um programa estiver aberto e recusar a abertura do segundo com uma exceção própria, ou recarregar o arquivo antes de cada gravação. Classes: `ArquivoBiblioteca`, `Biblioteca`.

**2. Reserva que ninguém retira.**
Situação: Maria devolve um livro e ele fica separado para João, que nunca aparece. Problema: `Reserva` guarda o `prazoRetirada`, mas nenhuma parte do sistema confere esse prazo, e o `Exemplar` continua RESERVADO. Impacto: o livro fica parado na estante, o resto da fila não anda e ninguém consegue reservar, porque não há exemplar disponível. Mitigação: ao avançar a data ou abrir o menu, cancelar as reservas vencidas pelo `ReservaServico.cancelar()`, que já repassa o exemplar para o próximo da fila. Classes: `Reserva`, `Exemplar`, `ReservaServico`.

**3. Exemplar extraviado.**
Situação: um aluno perde o livro emprestado. Problema: o estado EXTRAVIADO existe em `EstadoExemplar`, mas não há operação que encerre o `Emprestimo`. Ele continua ATIVO e atrasado para sempre. Impacto: o leitor fica bloqueado sem ter como resolver, e a multa calculada na devolução cresce todo dia, sem relação com o valor do livro. Mitigação: uma operação de registrar extravio que muda o exemplar para EXTRAVIADO, encerra o empréstimo e gera uma `Multa` com o `valorReposicao` do exemplar. Classes: `Exemplar`, `Emprestimo`, `Multa`, `EmprestimoServico`.

**4. Data do sistema perdida ao reiniciar.**
Situação: na apresentação, o administrador avança 10 dias, fecha o programa e abre de novo. Problema: `DataSistema.hoje` é um atributo estático e não vai para o arquivo, então volta para a data real. Impacto: empréstimos que estavam atrasados deixam de estar, o leitor é desbloqueado e a multa calculada na devolução muda. Mitigação: guardar a data do sistema dentro da `Biblioteca`, que é serializada, e restaurá-la no `ArquivoBiblioteca.carregar()`. Classes: `DataSistema`, `Biblioteca`, `ArquivoBiblioteca`.

**5. Senhas legíveis no arquivo.**
Situação: alguém copia o arquivo `dados/biblioteca.dat` do computador da biblioteca. Problema: `Usuario` guarda a senha como texto e o `ObjectOutputStream` grava o texto como está. Impacto: com as senhas de `admin` e `bib`, a pessoa entra no sistema, perdoa multas e apaga o acervo. Mitigação: guardar só o resumo (hash) da senha, com `MessageDigest` e um sal por usuário, e comparar os resumos em `confereSenha()`. Classes: `Usuario`, `AutenticacaoServico`, `ArquivoBiblioteca`.

## Diagrama de classes

```mermaid
classDiagram
    direction TB

    class ArquivoBiblioteca {
        -String PASTA$
        -String CAMINHO$
        +salvar(Biblioteca)$ void
        +carregar()$ Biblioteca
        -criarNova()$ Biblioteca
        -fechar(Closeable)$ void
    }

    class Biblioteca {
        -ArrayList~Pessoa~ pessoas
        -ArrayList~Usuario~ usuarios
        -ArrayList~Autor~ autores
        -ArrayList~Material~ materiais
        -ArrayList~Exemplar~ exemplares
        -ArrayList~Emprestimo~ emprestimos
        -ArrayList~Reserva~ reservas
        -ArrayList~Multa~ multas
        -int proximoId
        +gerarId() int
        +adicionarPessoa(Pessoa) void
        +buscarPessoaPorId(int) Pessoa
        +buscarPessoaPorCpf(String) Pessoa
        +buscarLeitorPorId(int) Leitor
        +listarLeitores() ArrayList~Leitor~
        +removerLeitor(Leitor) void
        +adicionarUsuario(Usuario) void
        +buscarUsuarioPorLogin(String) Usuario
        +buscarUsuarioDaPessoa(Pessoa) Usuario
        +adicionarAutor(Autor) void
        +adicionarMaterial(Material) void
        +buscarMaterialPorId(int) Material
        +buscarPorTitulo(String) ArrayList~Material~
        +removerMaterial(Material) void
        +adicionarExemplar(Exemplar) void
        +buscarExemplarPorTombo(String) Exemplar
        +exemplaresDe(Material) ArrayList~Exemplar~
        +removerExemplar(Exemplar) void
        -estaEmUso(Exemplar) boolean
        +adicionarEmprestimo(Emprestimo) void
        +buscarEmprestimoPorId(int) Emprestimo
        +buscarEmprestimoAtivo(Exemplar) Emprestimo
        +emprestimosDe(Leitor) ArrayList~Emprestimo~
        +emprestimosAtivosDe(Leitor) ArrayList~Emprestimo~
        +leitorEstaComMaterial(Leitor, Material) boolean
        +leitorEstaBloqueado(Leitor) boolean
        +adicionarReserva(Reserva) void
        +buscarReservaPorId(int) Reserva
        +reservasDe(Leitor) ArrayList~Reserva~
        +primeiraReservaNaFila(Material) Reserva
        +adicionarMulta(Multa) void
        +buscarMultaPorId(int) Multa
        +multasDe(Leitor) ArrayList~Multa~
        +getPessoas() ArrayList~Pessoa~
        +getUsuarios() ArrayList~Usuario~
        +getAutores() ArrayList~Autor~
        +getMateriais() ArrayList~Material~
        +getExemplares() ArrayList~Exemplar~
        +getEmprestimos() ArrayList~Emprestimo~
        +getReservas() ArrayList~Reserva~
        +getMultas() ArrayList~Multa~
    }

    class DadosIniciais {
        +criar()$ Biblioteca
    }

    class Main {
        +main(String[])$ void
    }

    class Entrada {
        -DateTimeFormatter FORMATO_DATA$
        -Scanner scanner
        +Entrada(Scanner)
        +lerTexto(String) String
        +lerTextoOpcional(String) String
        +lerInteiro(String) int
        +lerDecimal(String) BigDecimal
        +lerData(String) LocalDate
        +pausar() void
        +lerSimNao(String) boolean
    }

    class Tela {
        -int LARGURA$
        -String NOME_SISTEMA$
        +limpar()$ void
        +abrir(String)$ void
        +abrir(Usuario, String)$ void
        -mostrarTitulo(String)$ void
        -linha(char)$ void
        -centralizar(String)$ void
    }

    %% =========================
    %% Pessoas e usuários
    %% =========================

    class Pessoa {
        -int id
        -String nome
        -String cpf
        -String endereco
        -String siape
        -Vinculo vinculo
        +Pessoa(int, String, String, String, String, Vinculo)
        +getId() int
        +getNome() String
        +setNome(String) void
        +getCpf() String
        +getCpfFormatado() String
        +getEndereco() String
        +setEndereco(String) void
        +getSiape() String
        +getVinculo() Vinculo
        +setVinculo(Vinculo) void
        +toString() String
    }

    class Leitor {
        +Leitor(int, String, String, String, String, Vinculo)
        +getLimiteEmprestimos() int
        +getPrazoDias() int
        +getMaxRenovacoes() int
        +podeEmprestar() boolean
        +podeLevarTrabalhoAcademico() boolean
    }

    class Usuario {
        -Pessoa pessoa
        -String login
        -String senha
        -Perfil perfil
        +Usuario(Pessoa, String, String, Perfil)
        +confereSenha(String) boolean
        +getPessoa() Pessoa
        +getLeitor() Leitor
        +getNome() String
        +getLogin() String
        +setSenha(String) void
        +getPerfil() Perfil
        +setPerfil(Perfil) void
        +toString() String
    }

    class Vinculo {
        <<abstract>>
        +getLimiteEmprestimos()* int
        +getPrazoDias()* int
        +getMaxRenovacoes()* int
        +podeEmprestar()* boolean
        +podeLevarTrabalhoAcademico()* boolean
    }

    class VinculoAluno {
        -String matricula
        -String curso
        -boolean ativo
        +VinculoAluno(String, String)
        +VinculoAluno(String, String, boolean)
        +getLimiteEmprestimos() int
        +getPrazoDias() int
        +getMaxRenovacoes() int
        +podeEmprestar() boolean
        +getMatricula() String
        +getCurso() String
        +setCurso(String) void
        +isAtivo() boolean
        +setAtivo(boolean) void
        +toString() String
    }

    class VinculoProfessor {
        -String departamento
        +VinculoProfessor(String)
        +getLimiteEmprestimos() int
        +getPrazoDias() int
        +getMaxRenovacoes() int
        +podeLevarTrabalhoAcademico() boolean
        +getDepartamento() String
        +setDepartamento(String) void
        +toString() String
    }

    class VinculoComunidade {
        -LocalDate validadeCadastro
        +VinculoComunidade(LocalDate)
        +getLimiteEmprestimos() int
        +getPrazoDias() int
        +getMaxRenovacoes() int
        +podeEmprestar() boolean
        +getValidadeCadastro() LocalDate
        +setValidadeCadastro(LocalDate) void
        +toString() String
    }

    class VinculoBibliotecario {
        -String turno
        +VinculoBibliotecario(String)
        +getLimiteEmprestimos() int
        +getPrazoDias() int
        +getMaxRenovacoes() int
        +podeEmprestar() boolean
        +getTurno() String
        +setTurno(String) void
        +toString() String
    }

    %% =========================
    %% Acervo
    %% =========================

    class Autor {
        -String nome
        -String nacionalidade
        +Autor(String, String)
        +getNome() String
        +getNacionalidade() String
        +toString() String
    }

    class Material {
        <<abstract>>
        -int id
        -String titulo
        -int ano
        -ArrayList~Autor~ autores
        +Material(int, String, int)
        +getPrazoMaximo()* int
        +getMultaDiaria()* BigDecimal
        +podeRenovar() boolean
        +permiteEmprestimo(Leitor) boolean
        +adicionarAutor(Autor) void
        +getId() int
        +getTitulo() String
        +setTitulo(String) void
        +getAno() int
        +setAno(int) void
        +getAutores() ArrayList~Autor~
        -nomesDosAutores() String
        +toString() String
    }

    class Livro {
        -String isbn
        -String editora
        -int edicao
        +Livro(int, String, int, String, String, int)
        +getPrazoMaximo() int
        +getMultaDiaria() BigDecimal
        +getIsbn() String
        +getEditora() String
        +setEditora(String) void
        +getEdicao() int
        +setEdicao(int) void
        +toString() String
    }

    class Periodico {
        -String issn
        -int volume
        -int numero
        +Periodico(int, String, int, String, int, int)
        +getPrazoMaximo() int
        +getMultaDiaria() BigDecimal
        +podeRenovar() boolean
        +getIssn() String
        +getVolume() int
        +setVolume(int) void
        +getNumero() int
        +setNumero(int) void
        +toString() String
    }

    class TrabalhoAcademico {
        -TipoTrabalho tipo
        -String orientador
        +TrabalhoAcademico(int, String, int, TipoTrabalho, String)
        +getPrazoMaximo() int
        +getMultaDiaria() BigDecimal
        +permiteEmprestimo(Leitor) boolean
        +getTipo() TipoTrabalho
        +getOrientador() String
        +setOrientador(String) void
        +toString() String
    }

    class Exemplar {
        -String codigoTombo
        -Material material
        -EstadoExemplar estado
        -BigDecimal valorReposicao
        -Leitor leitorDaReserva
        +Exemplar(String, Material, BigDecimal)
        -mudarEstado(EstadoExemplar) void
        +emprestar(Leitor) void
        +devolver() void
        +devolverParaReserva(Leitor) void
        +liberarReserva() void
        +repassarReserva(Leitor) void
        +enviarParaManutencao() void
        +retornarDaManutencao() void
        +getCodigoTombo() String
        +getMaterial() Material
        +getEstado() EstadoExemplar
        +getValorReposicao() BigDecimal
        +setValorReposicao(BigDecimal) void
        +getLeitorDaReserva() Leitor
        +toString() String
    }

    %% =========================
    %% Empréstimos, reservas e multas
    %% =========================

    class Emprestimo {
        -int id
        -Leitor leitor
        -Exemplar exemplar
        -LocalDate dataEmprestimo
        -LocalDate dataPrevista
        -LocalDate dataDevolucao
        -int renovacoes
        -StatusEmprestimo status
        +Emprestimo(int, Leitor, Exemplar, LocalDate, LocalDate)
        +estaAtrasado() boolean
        +diasDeAtraso() int
        +renovar(int) void
        +registrarDevolucao() void
        +estaAtivo() boolean
        +getId() int
        +getLeitor() Leitor
        +getExemplar() Exemplar
        +getDataEmprestimo() LocalDate
        +getDataPrevista() LocalDate
        +getDataDevolucao() LocalDate
        +getRenovacoes() int
        +getStatus() StatusEmprestimo
        +toString() String
    }

    class Reserva {
        -int id
        -int DIAS_PARA_RETIRAR$
        -Leitor leitor
        -Material material
        -LocalDate dataReserva
        -LocalDate prazoRetirada
        -StatusReserva status
        +Reserva(int, Leitor, Material)
        +disponibilizar() void
        +atender() void
        +cancelar() void
        +getId() int
        +getLeitor() Leitor
        +getMaterial() Material
        +getDataReserva() LocalDate
        +getPrazoRetirada() LocalDate
        +getStatus() StatusReserva
        +toString() String
    }

    class Multa {
        -int id
        -Emprestimo emprestimo
        -BigDecimal valor
        -StatusMulta status
        -String motivoPerdao
        +Multa(int, Emprestimo, BigDecimal)
        -verificarPendente() void
        +pagar() void
        +perdoar(String) void
        +estaPendente() boolean
        +getId() int
        +getEmprestimo() Emprestimo
        +getValor() BigDecimal
        +getStatus() StatusMulta
        +getMotivoPerdao() String
        +toString() String
    }

    %% =========================
    %% Serviços
    %% =========================

    class AutenticacaoServico {
        -Biblioteca biblioteca
        -Usuario usuarioLogado
        +AutenticacaoServico(Biblioteca)
        +entrar(String, String) Usuario
        +sair() void
        +getUsuarioLogado() Usuario
        +verificarPerfil(Perfil) void
    }

    class DataSistema {
        -DateTimeFormatter FORMATO$
        -LocalDate hoje$
        +getHoje()$ LocalDate
        +avancarDias(int)$ void
        +formatar(LocalDate)$ String
    }

    class EmprestimoServico {
        -Biblioteca biblioteca
        +EmprestimoServico(Biblioteca)
        +emprestar(Leitor, Exemplar) Emprestimo
        -atenderReservaDoLeitor(Leitor, Material) void
        +devolver(Exemplar) Multa
        +renovar(Emprestimo) void
        +pagarMulta(Multa) void
        +perdoarMulta(Multa, String) void
    }

    class ReservaServico {
        -Biblioteca biblioteca
        +ReservaServico(Biblioteca)
        +reservar(Leitor, Material) Reserva
        -temExemplarDisponivel(Material) boolean
        -temReservaAtiva(Leitor, Material) boolean
        +cancelar(Reserva) void
        -exemplarSeparadoPara(Reserva) Exemplar
    }

    %% =========================
    %% Menus
    %% =========================

    class Menu {
        <<abstract>>
        #Biblioteca biblioteca
        #EmprestimoServico emprestimoServico
        #ReservaServico reservaServico
        #AutenticacaoServico autenticacao
        #Entrada entrada
        +Menu(Biblioteca, EmprestimoServico, ReservaServico, AutenticacaoServico, Entrada)
        +exibir() void
        #getOpcoes() String[]
        #executar(int) boolean
        #abrirTela(String) void
        #escolherOpcao(String, String[], String) int
        #salvar() void
        #buscarPorTitulo() void
        #lerLeitor() Leitor
        #lerMaterial() Material
        #lerExemplar() Exemplar
        #lerEmprestimo() Emprestimo
        #lerReserva() Reserva
        #lerMulta() Multa
    }

    class MenuBibliotecario {
        -String OPCOES_ACERVO$
        -String OPCOES_LEITORES$
        +MenuBibliotecario(Biblioteca, EmprestimoServico, ReservaServico, AutenticacaoServico, Entrada)
        #getOpcoes() String[]
        #executar(int) boolean
        -escolherNoSubmenu(String, String[]) int
        -menuAcervo() void
        -cadastrarMaterial() void
        -lerTipoTrabalho() TipoTrabalho
        -obterAutor(int) Autor
        -listarMateriais() void
        -alterarMaterial() void
        -removerMaterial() void
        -cadastrarExemplar() void
        -listarExemplares() void
        -alterarExemplar() void
        -removerExemplar() void
        -menuLeitores() void
        -cadastrarLeitor() void
        -lerLoginLivre() String
        -listarLeitores() void
        -alterarLeitor() void
        -removerLeitor() void
        -emprestar() void
        -devolver() void
        -renovar() void
        -reservar() void
        -cancelarReserva() void
        -pagarMulta() void
    }

    class MenuAdministrador {
        +MenuAdministrador(Biblioteca, EmprestimoServico, ReservaServico, AutenticacaoServico, Entrada)
        #getOpcoes() String[]
        #executar(int) boolean
        -perdoarMulta() void
        -avancarData() void
    }

    class MenuLeitor {
        +MenuLeitor(Biblioteca, EmprestimoServico, ReservaServico, AutenticacaoServico, Entrada)
        -leitor() Leitor
        #getOpcoes() String[]
        #executar(int) boolean
        -meusEmprestimos() void
        -renovar() void
        -reservar() void
        -cancelarReserva() void
        -minhasMultas() void
    }

    class MenuPrincipal {
        -Biblioteca biblioteca
        -EmprestimoServico emprestimoServico
        -ReservaServico reservaServico
        -AutenticacaoServico autenticacao
        -Entrada entrada
        +MenuPrincipal(Biblioteca, EmprestimoServico, ReservaServico, AutenticacaoServico)
        +iniciar() void
        -entrar() void
        -abrirMenuDoPerfil(Usuario) void
    }

    %% =========================
    %% Exceções
    %% =========================

    class BibliotecaException {
        +BibliotecaException(String)
    }

    class AcessoNegadoException {
        +AcessoNegadoException(String)
    }

    class DadoInvalidoException {
        +DadoInvalidoException(String)
    }

    class ExemplarIndisponivelException {
        +ExemplarIndisponivelException(String)
    }

    class LeitorBloqueadoException {
        +LeitorBloqueadoException(String)
    }

    class LimiteEmprestimosException {
        +LimiteEmprestimosException(String)
    }

    class LoginInvalidoException {
        +LoginInvalidoException(String)
    }

    class RenovacaoNaoPermitidaException {
        +RenovacaoNaoPermitidaException(String)
    }

    class ReservaInvalidaException {
        +ReservaInvalidaException(String)
    }

    class TransicaoEstadoInvalidaException {
        +TransicaoEstadoInvalidaException(String)
    }

    %% =========================
    %% Herança
    %% =========================

    Pessoa <|-- Leitor

    Vinculo <|-- VinculoAluno
    Vinculo <|-- VinculoProfessor
    Vinculo <|-- VinculoComunidade
    Vinculo <|-- VinculoBibliotecario

    Material <|-- Livro
    Material <|-- Periodico
    Material <|-- TrabalhoAcademico

    Menu <|-- MenuBibliotecario
    Menu <|-- MenuLeitor
    MenuBibliotecario <|-- MenuAdministrador

    BibliotecaException <|-- AcessoNegadoException
    BibliotecaException <|-- DadoInvalidoException
    BibliotecaException <|-- ExemplarIndisponivelException
    BibliotecaException <|-- LeitorBloqueadoException
    BibliotecaException <|-- LimiteEmprestimosException
    BibliotecaException <|-- LoginInvalidoException
    BibliotecaException <|-- RenovacaoNaoPermitidaException
    BibliotecaException <|-- ReservaInvalidaException
    BibliotecaException <|-- TransicaoEstadoInvalidaException

    %% =========================
    %% Relacionamentos
    %% =========================

    Biblioteca "1" o-- "*" Pessoa
    Biblioteca "1" o-- "*" Usuario
    Biblioteca "1" o-- "*" Autor
    Biblioteca "1" o-- "*" Material
    Biblioteca "1" o-- "*" Exemplar
    Biblioteca "1" o-- "*" Emprestimo
    Biblioteca "1" o-- "*" Reserva
    Biblioteca "1" o-- "*" Multa

    Pessoa "1" *-- "1" Vinculo
    Usuario "0..1" --> "1" Pessoa : pessoa
    Usuario ..> Leitor

    Material "*" o-- "*" Autor : autores
    Exemplar "*" --> "1" Material : material
    Exemplar "*" --> "0..1" Leitor : leitorDaReserva

    Emprestimo "*" --> "1" Leitor : leitor
    Emprestimo "*" --> "1" Exemplar : exemplar

    Reserva "*" --> "1" Leitor : leitor
    Reserva "*" --> "1" Material : material

    Multa "0..1" --> "1" Emprestimo : emprestimo

    %% =========================
    %% Serviços e persistência
    %% =========================

    ArquivoBiblioteca ..> Biblioteca
    ArquivoBiblioteca ..> DadosIniciais
    DadosIniciais ..> Biblioteca

    AutenticacaoServico --> "1" Biblioteca
    AutenticacaoServico --> "0..1" Usuario : usuarioLogado

    EmprestimoServico --> "1" Biblioteca
    EmprestimoServico ..> Leitor
    EmprestimoServico ..> Exemplar
    EmprestimoServico ..> Emprestimo
    EmprestimoServico ..> Material
    EmprestimoServico ..> Multa
    EmprestimoServico ..> DataSistema

    ReservaServico --> "1" Biblioteca
    ReservaServico ..> Leitor
    ReservaServico ..> Material
    ReservaServico ..> Reserva
    ReservaServico ..> Exemplar

    %% =========================
    %% Menus e interface
    %% =========================

    Menu --> "1" Biblioteca
    Menu --> "1" EmprestimoServico
    Menu --> "1" ReservaServico
    Menu --> "1" AutenticacaoServico
    Menu --> "1" Entrada

    Menu ..> Leitor
    Menu ..> Material
    Menu ..> Exemplar
    Menu ..> Emprestimo
    Menu ..> Reserva
    Menu ..> Multa

    MenuBibliotecario ..> Autor
    MenuBibliotecario ..> Biblioteca
    MenuBibliotecario ..> EmprestimoServico
    MenuBibliotecario ..> ReservaServico
    MenuBibliotecario ..> AutenticacaoServico
    MenuBibliotecario ..> Entrada

    MenuAdministrador ..> Biblioteca
    MenuAdministrador ..> EmprestimoServico
    MenuAdministrador ..> ReservaServico
    MenuAdministrador ..> AutenticacaoServico
    MenuAdministrador ..> Entrada

    MenuLeitor ..> Leitor
    MenuLeitor ..> Biblioteca
    MenuLeitor ..> EmprestimoServico
    MenuLeitor ..> ReservaServico
    MenuLeitor ..> AutenticacaoServico
    MenuLeitor ..> Entrada

    MenuPrincipal --> "1" Biblioteca
    MenuPrincipal --> "1" EmprestimoServico
    MenuPrincipal --> "1" ReservaServico
    MenuPrincipal --> "1" AutenticacaoServico
    MenuPrincipal --> "1" Entrada
    MenuPrincipal ..> Usuario

    class WebMain {
        -Biblioteca biblioteca
        -EmprestimoServico emprestimoServico
        -ReservaServico reservaServico
        -AutenticacaoServico autenticacao
        +main(String[])$ void
        +iniciar() void
    }

    Main ..> MenuPrincipal
    Tela ..> Usuario
    WebMain ..> ArquivoBiblioteca
    WebMain --> "1" Biblioteca
    WebMain --> "1" EmprestimoServico
    WebMain --> "1" ReservaServico
    WebMain --> "1" AutenticacaoServico
    WebMain ..> DataSistema
```
Os enums (`Perfil`, `EstadoExemplar`, `StatusEmprestimo`, `StatusReserva`, `StatusMulta`, `TipoTrabalho`) aparecem como tipo dos atributos.
