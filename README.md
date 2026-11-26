# Sistema de Gestão de Biblioteca

Trabalho final de Linguagem de Programação II (IMD/UFRN). Fizemos um sistema de biblioteca em Java 17 que roda no terminal e guarda os dados em arquivo.

## Equipe

| Nome | Matrícula |
|------|-----------|
| Guilherme Megiatto |  |
| Douglas Nunes da Silva |  |
| Pedro Henrique Fernandes Silva |  |

Repositório: https://github.com/Guilherme-AMS/biblioteca-lp2

## Como compilar e rodar

Usamos só o JDK 17, sem Maven nem bibliotecas externas. Na pasta do projeto:

```
javac -d out $(find src -name "*.java")
java -cp out br.ufrn.biblioteca.Main
```

No Windows (PowerShell), compilamos assim:

```
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out br.ufrn.biblioteca.Main
```

Na primeira execução, o sistema cria `dados/biblioteca.dat` com os dados de exemplo. Para voltar ao começo, basta apagar esse arquivo.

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

Cada passo abre uma tela nova no terminal: boas-vindas, login, menu do perfil e uma tela para cada opção escolhida. No topo, aparecem o nome do usuário, o perfil e a data do sistema. Depois de cada ação, o resultado fica na tela até a pessoa apertar Enter. Quem desenha as telas é a classe `Tela`, no pacote `menu`.

## Organização

- `enums`: perfis, estados do exemplar e status de empréstimo, reserva e multa.
- `excecao`: `BibliotecaException` e as exceções específicas de cada regra.
- `modelo`: usuários, acervo, empréstimos, reservas e multas.
- `servico`: regras de empréstimo, reserva e login, além da data do sistema.
- `dados`: a classe `Biblioteca`, a gravação em arquivo e os dados iniciais.
- `menu`: as telas do terminal de cada perfil.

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

- **Leitor** (`Aluno`, `Professor`, `MembroComunidade`): cada tipo define seu limite de empréstimos, o prazo, o máximo de renovações e se pode emprestar naquele momento. O aluno depende do vínculo, o membro depende da validade do cadastro e só o professor leva trabalho acadêmico. O `EmprestimoServico` trata todos como `Leitor`, sem saber qual é o tipo.
- **Material** (`Livro`, `Periodico`, `TrabalhoAcademico`): cada tipo tem seu prazo máximo e sua multa diária. Além disso, `Periodico` não pode ser renovado e `TrabalhoAcademico` só pode ser emprestado para quem pode levá-lo.
- **Usuário e menus**: `getPerfil()` muda em cada tipo de usuário, e o `MenuPrincipal` abre o menu certo a partir disso. `MenuAdministrador` sobrescreve as opções do `MenuBibliotecario`.

## Regras de negócio implementadas

1. Cada tipo de leitor tem um limite de empréstimos simultâneos: aluno 3, professor 5, comunidade 2 (`Leitor`, `EmprestimoServico`).
2. O prazo de devolução é o menor entre o prazo do leitor e o prazo máximo do material.
3. Quem tem multa pendente ou empréstimo atrasado fica bloqueado: não empresta, não renova e não reserva (`Biblioteca.leitorEstaBloqueado`).
4. Aluno sem vínculo ativo não pode emprestar (`Aluno`).
5. Membro da comunidade com cadastro vencido não pode emprestar. A comparação usa a data do sistema (`MembroComunidade`).
6. Trabalho acadêmico só é emprestado para professores (`TrabalhoAcademico`).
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

    class Usuario {
        <<abstract>>
        -int id
        -String nome
        -String login
        -String senha
        +confereSenha(String) boolean
        +getPerfil()* Perfil
    }
    class Leitor {
        <<abstract>>
        +getLimiteEmprestimos()* int
        +getPrazoDias()* int
        +getMaxRenovacoes()* int
        +podeEmprestar() boolean
        +podeLevarTrabalhoAcademico() boolean
    }
    class Aluno {
        -String matricula
        -String curso
        -boolean vinculoAtivo
    }
    class Professor {
        -String siape
        -String departamento
    }
    class MembroComunidade {
        -String endereco
        -LocalDate validadeCadastro
    }
    class Bibliotecario {
        -String matriculaFuncional
        -String turno
    }
    class Administrador {
        +perdoarMulta(Multa, String)
    }

    class Autor {
        -String nome
        -String nacionalidade
    }
    class Material {
        <<abstract>>
        -int id
        -String titulo
        -int ano
        +getPrazoMaximo()* int
        +getMultaDiaria()* BigDecimal
        +podeRenovar() boolean
        +permiteEmprestimo(Leitor) boolean
    }
    class Livro {
        -String isbn
        -String editora
        -int edicao
    }
    class Periodico {
        -String issn
        -int volume
        -int numero
    }
    class TrabalhoAcademico {
        -TipoTrabalho tipo
        -String orientador
    }
    class Exemplar {
        -String codigoTombo
        -EstadoExemplar estado
        -BigDecimal valorReposicao
        +emprestar(Leitor)
        +devolver()
        +devolverParaReserva(Leitor)
        +enviarParaManutencao()
        +retornarDaManutencao()
    }
    class Emprestimo {
        -int id
        -LocalDate dataEmprestimo
        -LocalDate dataPrevista
        -LocalDate dataDevolucao
        -int renovacoes
        -StatusEmprestimo status
        +estaAtrasado() boolean
        +diasDeAtraso() int
        +renovar(int)
        +registrarDevolucao()
    }
    class Reserva {
        -int id
        -LocalDate dataReserva
        -LocalDate prazoRetirada
        -StatusReserva status
        +disponibilizar()
        +atender()
        +cancelar()
    }
    class Multa {
        -int id
        -BigDecimal valor
        -StatusMulta status
        -String motivoPerdao
        +pagar()
        +perdoar(String)
    }

    class Biblioteca {
        -int proximoId
        +gerarId() int
        +leitorEstaBloqueado(Leitor) boolean
    }
    class ArquivoBiblioteca {
        +salvar(Biblioteca)$
        +carregar()$ Biblioteca
    }
    class DadosIniciais {
        +criar()$ Biblioteca
    }
    class DataSistema {
        -LocalDate hoje$
        +getHoje()$ LocalDate
        +avancarDias(int)$
    }
    class EmprestimoServico {
        +emprestar(Leitor, Exemplar) Emprestimo
        +devolver(Exemplar) Multa
        +renovar(Emprestimo)
        +pagarMulta(Multa)
    }
    class ReservaServico {
        +reservar(Leitor, Material) Reserva
        +cancelar(Reserva)
    }
    class AutenticacaoServico {
        +entrar(String, String) Usuario
        +sair()
        +verificarPerfil(Perfil...)
    }

    class Menu {
        <<abstract>>
        +exibir()
        #mostrarOpcoes()*
        #executar(int)* boolean
    }
    class MenuBibliotecario
    class MenuAdministrador
    class MenuLeitor
    class MenuPrincipal {
        +iniciar()
    }
    class Entrada {
        +lerTexto(String) String
        +lerInteiro(String) int
    }

    class BibliotecaException
    class LeitorBloqueadoException
    class LimiteEmprestimosException
    class ExemplarIndisponivelException
    class RenovacaoNaoPermitidaException
    class ReservaInvalidaException
    class TransicaoEstadoInvalidaException
    class LoginInvalidoException
    class AcessoNegadoException
    class DadoInvalidoException

    Usuario <|-- Leitor
    Usuario <|-- Bibliotecario
    Bibliotecario <|-- Administrador
    Leitor <|-- Aluno
    Leitor <|-- Professor
    Leitor <|-- MembroComunidade

    Material <|-- Livro
    Material <|-- Periodico
    Material <|-- TrabalhoAcademico
    Material "*" o-- "1..*" Autor : autores
    Exemplar "*" --> "1" Material : material
    Exemplar "*" --> "0..1" Leitor : leitorDaReserva

    Emprestimo "*" --> "1" Leitor : leitor
    Emprestimo "*" --> "1" Exemplar : exemplar
    Reserva "*" --> "1" Leitor : leitor
    Reserva "*" --> "1" Material : material
    Multa "0..1" --> "1" Emprestimo : emprestimo

    Biblioteca "1" *-- "*" Usuario
    Biblioteca "1" *-- "*" Autor
    Biblioteca "1" *-- "*" Material
    Biblioteca "1" *-- "*" Exemplar
    Biblioteca "1" *-- "*" Emprestimo
    Biblioteca "1" *-- "*" Reserva
    Biblioteca "1" *-- "*" Multa

    ArquivoBiblioteca ..> Biblioteca
    ArquivoBiblioteca ..> DadosIniciais
    EmprestimoServico --> "1" Biblioteca
    ReservaServico --> "1" Biblioteca
    AutenticacaoServico --> "1" Biblioteca
    AutenticacaoServico --> "0..1" Usuario : usuarioLogado
    EmprestimoServico ..> DataSistema

    Menu <|-- MenuBibliotecario
    Menu <|-- MenuLeitor
    MenuBibliotecario <|-- MenuAdministrador
    Menu --> "1" Entrada
    Menu --> "1" EmprestimoServico
    Menu --> "1" ReservaServico
    Menu --> "1" AutenticacaoServico
    MenuPrincipal ..> Menu

    BibliotecaException <|-- LeitorBloqueadoException
    BibliotecaException <|-- LimiteEmprestimosException
    BibliotecaException <|-- ExemplarIndisponivelException
    BibliotecaException <|-- RenovacaoNaoPermitidaException
    BibliotecaException <|-- ReservaInvalidaException
    BibliotecaException <|-- TransicaoEstadoInvalidaException
    BibliotecaException <|-- LoginInvalidoException
    BibliotecaException <|-- AcessoNegadoException
    BibliotecaException <|-- DadoInvalidoException
```

Os enums (`Perfil`, `EstadoExemplar`, `StatusEmprestimo`, `StatusReserva`, `StatusMulta`, `TipoTrabalho`) aparecem como tipo dos atributos.
