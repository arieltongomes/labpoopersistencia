# Equipe AURA

1- Gabriel Rodrigues de Araújo Macedo | 20242118236 | **[gabrielsystems-sec](https://github.com/gabrielsystems-sec)**
2- Luan Araujo Rocha da Silva | 20242119625 | **[LuanRocha55](https://github.com/LuanRocha55)**
3- Teodoro Alexandre de Araújo Fernandes | **[TeodoroWorkSpace](https://github.com/TeodoroWorkSpace)**

---

## Sistema de Biblioteca — Avaliação Subjetiva NP2

Interface gráfica JavaFX integrada ao domínio orientado a objetos existente (`br.edu.uniateneu.biblioteca.model`), organizada no padrão MVC (`model`, `controller`, `view`).

### Funcionalidades implementadas
- **Tela de Login (`TelaLoginView` + `LoginController`)**: autenticação em memória com usuários `Usuario` / `PerfilUsuario`.
- **Consulta de Acervo (`TelaPrincipalView`)**: listagem em `TableView<Livro>` com filtro por título, autor, ISBN ou categoria.
- **Cadastro de Livros (`TelaPrincipalView` + `BibliotecaController`)**: formulário validado com `Categoria`, número de páginas e verificação de ISBN duplicado.
- **Registro de Empréstimos (`TelaPrincipalView` + `BibliotecaController`)**: registro de empréstimo com `DatePicker`, controle de disponibilidade do livro e baixa de devolução.

### Como executar
Pré-requisito: **JDK 25+** configurado no `JAVA_HOME`.

```powershell
cd biblioteca
.\mvnw.cmd javafx:run
```

**Credenciais de teste (em memória):** `admin@uniateneu.edu.br` / `1234`

### Testes unitários

```powershell
cd biblioteca
.\mvnw.cmd test "-Dtest=LoginControllerTest,BibliotecaControllerTest"
```
