# Especificação Técnica e Guia de Implementação — Sistema de Gestão para Oficina Mecânica

**Instituição:** UNIFAN — Engenharia de Software (4º Período)  
**Disciplina:** Programação Orientada a Objetos II — Prof. Daniel Corrêa da Silva  
**Tecnologias:** Java 21, JavaFX 21, JPA / Hibernate 6, Banco Embarcado H2, Maven  
**Prazo de Entrega:** 04/12/2026

---

## 1\. Visão Geral e Objetivo do Sistema

Desenvolver uma aplicação desktop local (offline) em Java 21 com interface gráfica JavaFX e persistência via JPA/Hibernate (banco H2 embarcado) para atender uma oficina mecânica / retífica de motores local.

O sistema substitui controles manuais e sistemas pagos complexos, permitindo o **cadastro de clientes e veículos**, o **catálogo de peças e serviços**, a **emissão de orçamentos que evoluem para Ordens de Serviço (OS)** e a **consulta do histórico de manutenção por placa ou cliente**.

---

## 2\. Arquitetura e Organização do Projeto (MVC \+ DAO)

Todos os integrantes devem seguir rigorosamente a seguinte estrutura de pacotes dentro de `src/main/java/br/com/oficina`:

```
br.com.oficina
├── Launcher.java                # Ponto de entrada do Uber JAR
├── App.java                     # Inicialização da janela principal JavaFX
├── model/                       # Entidades JPA, Enums e regras de validação
│   ├── Cliente.java
│   ├── Veiculo.java
│   ├── ItemCatalogo.java        # Superclasse abstrata (@Inheritance)
│   ├── Peca.java                # Subclasse de ItemCatalogo
│   ├── Servico.java             # Subclasse de ItemCatalogo
│   ├── OrdemServico.java
│   ├── ItemOrdemServico.java
│   └── StatusOS.java            # Enum (ORCAMENTO, EM_EXECUCAO, FINALIZADO, CANCELADO)
├── dao/                         # Camada de persistência (JPA / JPQL)
│   ├── JPAUtil.java
│   ├── ClienteDAO.java
│   ├── VeiculoDAO.java
│   ├── ItemCatalogoDAO.java
│   └── OrdemServicoDAO.java
├── controller/                  # Controladores das telas FXML e eventos
│   ├── MainController.java
│   ├── ClienteController.java
│   ├── VeiculoController.java
│   ├── CatalogoController.java
│   └── OrdemServicoController.java
└── util/                        # Classes auxiliares (Alertas, Formatação, Impressão/Recibo)
    ├── AlertaUtil.java
    └── ReciboUtil.java
```

E em `src/main/resources`:

```
src/main/resources
├── META-INF/
│   └── persistence.xml          # Configuração da unidade de persistência H2
└── fxml/
    ├── main-view.fxml           # Tela principal com menu de navegação
    ├── cliente-view.fxml
    ├── veiculo-view.fxml
    ├── catalogo-view.fxml
    └── os-view.fxml
```

---

## 3\. Modelagem de Classes e Relacionamentos JPA (`model`)

Para atender aos critérios de POO e JPA da disciplina, a camada de domínio deve implementar **encapsulamento**, **validações nos setters/construtores**, **herança mapeada** e **relacionamentos `1:N` e `N:N`**.

### 3.1. Diagrama de Relacionamentos

* `Cliente` **(1) $\leftrightarrow$ (N)** `Veiculo` (Um cliente pode possuir vários veículos).  
* `Veiculo` **(1) $\leftrightarrow$ (N)** `OrdemServico` (Um veículo possui um histórico de vários orçamentos/ordens de serviço).  
* `OrdemServico` **(1) $\leftrightarrow$ (N)** `ItemOrdemServico` **(N) $\leftrightarrow$ (1)** `ItemCatalogo` (Relacionamento `N:N` entre Ordem de Serviço e Peças/Serviços, resolvido pela entidade associativa `ItemOrdemServico` para registrar quantidade e valor unitário praticado na época).  
* `ItemCatalogo` **(Superclasse)** $\leftarrow$ `Peca` e `Servico` (**Subclasses** utilizando `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)`).

---

### 3.2. Especificação Detalhada das Entidades

#### 1\. `Cliente.java`

* **Anotações:** `@Entity`, `@Table(name = "clientes")`  
* **Atributos:**  
  * `id` (`Long` — `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`)  
  * `nome` (`String` — obrigatório, máx. 120 caracteres)  
  * `telefone` (`String` — opcional, máx. 20 caracteres)  
  * `cpfCnpj` (`String` — único, opcional, máx. 18 caracteres)  
  * `veiculos` (`List<Veiculo>` — `@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)`)  
* **Validações:** Lançar `IllegalArgumentException` caso `nome` seja nulo ou vazio.

#### 2\. `Veiculo.java`

* **Anotações:** `@Entity`, `@Table(name = "veiculos")`  
* **Atributos:**  
  * `id` (`Long` — PK)  
  * `placa` (`String` — obrigatório, único, convertido automaticamente para maiúsculo, formato Mercosul ou antigo)  
  * `marca` (`String` — ex.: Fiat, Volkswagen, Chevrolet)  
  * `modelo` (`String` — ex.: Gol 1.0, Strada)  
  * `ano` (`Integer` — opcional)  
  * `cliente` (`Cliente` — `@ManyToOne(optional = false)`, `@JoinColumn(name = "cliente_id")`)  
  * `ordensServico` (`List<OrdemServico>` — `@OneToMany(mappedBy = "veiculo")`)  
* **Validações:** Placa e Cliente proprietário são obrigatórios.

#### 3\. `ItemCatalogo.java` (Superclasse Abstrata — Requisito de Herança e Polimorfismo)

* **Anotações:** `@Entity`, `@Table(name = "itens_catalogo")`, `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)`, `@DiscriminatorColumn(name = "tipo_item")`  
* **Atributos:**  
  * `id` (`Long` — PK)  
  * `descricao` (`String` — obrigatório)  
  * `valorUnitario` (`BigDecimal` — obrigatório, deve ser $>0$)  
* **Métodos polimórficos:**  
  * `public abstract String getTipoDescricao();` (retorna `"PEÇA"` ou `"SERVIÇO"` para exibição na `TableView`)  
  * `public abstract BigDecimal calcularSubtotal(int quantidade);`

#### 4\. `Peca.java` (Subclasse de `ItemCatalogo`)

* **Anotações:** `@Entity`, `@DiscriminatorValue("PECA")`  
* **Atributos específicos:**  
  * `codigoFabricante` (`String` — opcional)  
  * `quantidadeEstoque` (`Integer` — não negativo, padrão `0`)  
* **Comportamento:** Sobrescreve `getTipoDescricao()` e possui método `baixarEstoque(int qtd)` validando saldo disponível.

#### 5\. `Servico.java` (Subclasse de `ItemCatalogo`)

* **Anotações:** `@Entity`, `@DiscriminatorValue("SERVICO")`  
* **Atributos específicos:**  
  * `tempoEstimadoHoras` (`Double` — opcional)  
  * `garantiaDias` (`Integer` — padrão `90`)  
* **Comportamento:** Sobrescreve `getTipoDescricao()` e `calcularSubtotal(int quantidade)`.

#### 6\. `StatusOS.java` (Enum)

* Valores: `ORCAMENTO`, `EM_EXECUCAO`, `FINALIZADO`, `CANCELADO`.

#### 7\. `OrdemServico.java`

* **Anotações:** `@Entity`, `@Table(name = "ordens_servico")`  
* **Atributos:**  
  * `id` (`Long` — PK, número do Orçamento/OS)  
  * `dataAbertura` (`LocalDateTime` — preenchido automaticamente com `LocalDateTime.now()`)  
  * `dataFinalizacao` (`LocalDateTime` — preenchido ao mudar status para `FINALIZADO`)  
  * `status` (`StatusOS` — `@Enumerated(EnumType.STRING)`, inicia como `StatusOS.ORCAMENTO`)  
  * `observacoesProblema` (`String` — relato do cliente / diagnóstico mecânico)  
  * `desconto` (`BigDecimal` — padrão `BigDecimal.ZERO`)  
  * `veiculo` (`Veiculo` — `@ManyToOne(optional = false)`, `@JoinColumn(name = "veiculo_id")`)  
  * `itens` (`List<ItemOrdemServico>` — `@OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)`)  
* **Métodos de Negócio:**  
  * `adicionarItem(ItemCatalogo item, int quantidade)`: cria `ItemOrdemServico` e vincula à lista.  
  * `calcularValorTotal()`: soma os subtotais dos itens e subtrai `desconto` (usando Java Stream API).  
  * `aprovarOrcamento()`: altera status de `ORCAMENTO` para `EM_EXECUCAO`.  
  * `finalizarServico()`: altera status para `FINALIZADO`, registra `dataFinalizacao` e baixa estoque das peças utilizadas.

#### 8\. `ItemOrdemServico.java` (Entidade Associativa N:N)

* **Anotações:** `@Entity`, `@Table(name = "itens_ordem_servico")`  
* **Atributos:**  
  * `id` (`Long` — PK)  
  * `ordemServico` (`OrdemServico` — `@ManyToOne(optional = false)`, `@JoinColumn(name = "os_id")`)  
  * `itemCatalogo` (`ItemCatalogo` — `@ManyToOne(optional = false)`, `@JoinColumn(name = "item_id")`)  
  * `quantidade` (`Integer` — obrigatório, $>0$)  
  * `valorUnitarioPraticado` (`BigDecimal` — cópia do preço no momento da criação da OS)  
* **Método:** `getSubtotal()` retorna `valorUnitarioPraticado.multiply(BigDecimal.valueOf(quantidade))`.

---

## 4\. Requisitos Funcionais e Consultas JPQL Obrigatórias

### 4.1. Telas JavaFX

1. **Menu Principal (`main-view.fxml`):** Barra superior ou lateral alternando entre *Clientes*, *Veículos*, *Peças & Serviços* e *Orçamentos / OS*.  
2. **CRUD de Clientes e Veículos:** Formulário de cadastro, botões *Salvar*, *Limpar* e *Excluir*, `TableView` para listagem e campo de busca dinâmica.  
3. **CRUD de Catálogo (`Peca` / `Servico`):** RadioButton ou ComboBox para alternar o cadastro entre *Peça* e *Serviço*, exibindo os campos específicos de cada subclasse.  
4. **Tela de Orçamento / Ordem de Serviço (`os-view.fxml`):**  
   * Seleção do Veículo (com busca por placa ou cliente).  
   * Adição de múltiplos itens (Peças ou Serviços) com quantidade e cálculo automático do total em tempo real.  
   * Botões de fluxo de status: **Salvar como Orçamento**, **Aprovar / Iniciar OS**, **Finalizar OS** e **Gerar Recibo / Orçamento (TXT/HTML para impressão)**.

### 4.2. Consultas JPQL (Mínimo 2 exigidas na rubrica)

Implementar no `OrdemServicoDAO`:

1. **Histórico de Manutenção por Placa ou Cliente:**

```jpql
SELECT os FROM OrdemServico os
WHERE UPPER(os.veiculo.placa) LIKE :filtro
   OR LOWER(os.veiculo.cliente.nome) LIKE :filtro
ORDER BY os.dataAbertura DESC
```

2. **Relatório Financeiro por Período e Status (Orçamentos vs. Serviços Finalizados):**

```jpql
SELECT os.status, COUNT(os), SUM(os.desconto)
FROM OrdemServico os
WHERE os.dataAbertura BETWEEN :inicio AND :fim
GROUP BY os.status
```

*(Complementado via Java Stream API para totalizar o faturamento líquido dos serviços finalizados).*

---

## 5\. Divisão de Tarefas da Equipe (Sugestão para 3 a 4 Integrantes)

| Integrante / Papel | Responsabilidade Técnica | Entregáveis no Git |
| :---- | :---- | :---- |
| **Dev 1 — Arquitetura & Núcleo** | Configuração do projeto Maven (Java 21 \+ JavaFX \+ H2), `persistence.xml`, `JPAUtil`, `MainController` (navegação entre telas) e `Cliente` (Model \+ DAO \+ View \+ Controller). | Projeto base compilando \+ CRUD de `Cliente` funcionando. |
| **Dev 2 — Veículos & Histórico** | Entidade `Veiculo` (relacionamento `1:N` com `Cliente`), `VeiculoDAO`, tela `veiculo-view.fxml` e filtro de histórico de OS por placa. | CRUD de `Veiculo` vinculado ao `Cliente` \+ consulta JPQL de histórico. |
| **Dev 3 — Catálogo (POO / Herança)** | Hierarquia `ItemCatalogo`, `Peca` e `Servico` (`@Inheritance`), `ItemCatalogadoDAO` e tela `catalogo-view.fxml` com `TableView` e filtros. | CRUD polimórfico de Peças e Serviços \+ controle básico de estoque. |
| **Dev 4 — Orçamento / OS & Relatórios** | Entidades `OrdemServico`, `ItemOrdemServico` e `StatusOS`, `OrdemServicoDAO`, tela `os-view.fxml`, geração de recibo imprimível (`ReciboUtil`) e pacote Uber JAR final. | Fluxo completo Orçamento $\rightarrow$ OS \+ Recibo \+ `.jar` executável. |

---

## 6\. Regras de Ouro para o Repositório Git e Entrega

1. **Commits de todos os membros:** Cada integrante deve clonar o repositório e realizar commits na sua própria conta GitHub (critério avaliado pelo professor).  
2. **Não subir arquivos de banco local:** Adicionar `dados/` e `*.db` no `.gitignore` para não gerar conflito de merge no H2.  
3. **LGPD:** Nenhum dado real de clientes da oficina deve ser commitado no GitHub.

**Build Final:** Gerar o executável com `mvn clean package` (que cria o Uber JAR via `maven-shade-plugin`) e testar no notebook da oficina junto com a pasta de backup.Instituição: UNIFAN — Engenharia de Software (4º Período)  
Disciplina: Programação Orientada a Objetos II — Prof. Daniel Corrêa da Silva  
Tecnologias: Java 21, JavaFX 21, JPA / Hibernate 6, Banco Embarcado H2, Maven  
Prazo de Entrega: 04/12/2026

---

## 1\. Visão Geral e Objetivo do Sistema

Desenvolver uma aplicação desktop local (offline) em Java 21 com interface gráfica JavaFX e persistência via JPA/Hibernate (banco H2 embarcado) para atender uma oficina mecânica / retífica de motores local.

O sistema substitui controles manuais e sistemas pagos complexos, permitindo o cadastro de clientes e veículos, o catálogo de peças e serviços, a emissão de orçamentos que evoluem para Ordens de Serviço (OS) e a consulta do histórico de manutenção por placa ou cliente.

---

## 2\. Arquitetura e Organização do Projeto (MVC \+ DAO)

Todos os integrantes devem seguir rigorosamente a seguinte estrutura de pacotes dentro de src/main/java/br/com/oficina:

```
br.com.oficina
├── Launcher.java                # Ponto de entrada do Uber JAR
├── App.java                     # Inicialização da janela principal JavaFX
├── model/                       # Entidades JPA, Enums e regras de validação
│   ├── Cliente.java
│   ├── Veiculo.java
│   ├── ItemCatalogo.java        # Superclasse abstrata (@Inheritance)
│   ├── Peca.java                # Subclasse de ItemCatalogo
│   ├── Servico.java             # Subclasse de ItemCatalogo
│   ├── OrdemServico.java
│   ├── ItemOrdemServico.java
│   └── StatusOS.java            # Enum (ORCAMENTO, EM_EXECUCAO, FINALIZADO, CANCELADO)
├── dao/                         # Camada de persistência (JPA / JPQL)
│   ├── JPAUtil.java
│   ├── ClienteDAO.java
│   ├── VeiculoDAO.java
│   ├── ItemCatalogoDAO.java
│   └── OrdemServicoDAO.java
├── controller/                  # Controladores das telas FXML e eventos
│   ├── MainController.java
│   ├── ClienteController.java
│   ├── VeiculoController.java
│   ├── CatalogoController.java
│   └── OrdemServicoController.java
└── util/                        # Classes auxiliares (Alertas, Formatação, Impressão/Recibo)
    ├── AlertaUtil.java
    └── ReciboUtil.java
```

E em src/main/resources:

```
src/main/resources
├── META-INF/
│   └── persistence.xml          # Configuração da unidade de persistência H2
└── fxml/
    ├── main-view.fxml           # Tela principal com menu de navegação
    ├── cliente-view.fxml
    ├── veiculo-view.fxml
    ├── catalogo-view.fxml
    └── os-view.fxml
```

---

## 3\. Modelagem de Classes e Relacionamentos JPA (model)

Para atender aos critérios de POO e JPA da disciplina, a camada de domínio deve implementar encapsulamento, validações nos setters/construtores, herança mapeada e relacionamentos 1:N e N:N.

### 3.1. Diagrama de Relacionamentos

* Cliente (1) $\leftrightarrow$ (N) Veiculo (Um cliente pode possuir vários veículos).  
* Veiculo (1) $\leftrightarrow$ (N) OrdemServico (Um veículo possui um histórico de vários orçamentos/ordens de serviço).  
* OrdemServico (1) $\leftrightarrow$ (N) ItemOrdemServico (N) $\leftrightarrow$ (1) ItemCatalogo (Relacionamento N:N entre Ordem de Serviço e Peças/Serviços, resolvido pela entidade associativa ItemOrdemServico para registrar quantidade e valor unitário praticado na época).  
* ItemCatalogo (Superclasse) $\leftarrow$ Peca e Servico (Subclasses utilizando @Inheritance(strategy \= InheritanceType.SINGLE\_TABLE)).

---

### 3.2. Especificação Detalhada das Entidades

#### 1\. Cliente.java

* Anotações: @Entity, @Table(name \= "clientes")  
* Atributos:  
  * id (Long — @Id, @GeneratedValue(strategy \= GenerationType.IDENTITY))  
  * nome (String — obrigatório, máx. 120 caracteres)  
  * telefone (String — opcional, máx. 20 caracteres)  
  * cpfCnpj (String — único, opcional, máx. 18 caracteres)  
  * veiculos (List\<Veiculo\> — @OneToMany(mappedBy \= "cliente", cascade \= CascadeType.ALL, orphanRemoval \= true))  
* Validações: Lançar IllegalArgumentException caso nome seja nulo ou vazio.

#### 2\. Veiculo.java

* Anotações: @Entity, @Table(name \= "veiculos")  
* Atributos:  
  * id (Long — PK)  
  * placa (String — obrigatório, único, convertido automaticamente para maiúsculo, formato Mercosul ou antigo)  
  * marca (String — ex.: Fiat, Volkswagen, Chevrolet)  
  * modelo (String — ex.: Gol 1.0, Strada)  
  * ano (Integer — opcional)  
  * cliente (Cliente — @ManyToOne(optional \= false), @JoinColumn(name \= "cliente\_id"))  
  * ordensServico (List\<OrdemServico\> — @OneToMany(mappedBy \= "veiculo"))  
* Validações: Placa e Cliente proprietário são obrigatórios.

#### 3\. ItemCatalogo.java (Superclasse Abstrata — Requisito de Herança e Polimorfismo)

* Anotações: @Entity, @Table(name \= "itens\_catalogo"), @Inheritance(strategy \= InheritanceType.SINGLE\_TABLE), @DiscriminatorColumn(name \= "tipo\_item")  
* Atributos:  
  * id (Long — PK)  
  * descricao (String — obrigatório)  
  * valorUnitario (BigDecimal — obrigatório, deve ser $>0$)  
* Métodos polimórficos:  
  * public abstract String getTipoDescricao(); (retorna "PEÇA" ou "SERVIÇO" para exibição na TableView)  
  * public abstract BigDecimal calcularSubtotal(int quantidade);

#### 4\. Peca.java (Subclasse de ItemCatalogo)

* Anotações: @Entity, @DiscriminatorValue("PECA")  
* Atributos específicos:  
  * codigoFabricante (String — opcional)  
  * quantidadeEstoque (Integer — não negativo, padrão 0\)  
* Comportamento: Sobrescreve getTipoDescricao() e possui método baixarEstoque(int qtd) validando saldo disponível.

#### 5\. Servico.java (Subclasse de ItemCatalogo)

* Anotações: @Entity, @DiscriminatorValue("SERVICO")  
* Atributos específicos:  
  * tempoEstimadoHoras (Double — opcional)  
  * garantiaDias (Integer — padrão 90\)  
* Comportamento: Sobrescreve getTipoDescricao() e calcularSubtotal(int quantidade).

#### 6\. StatusOS.java (Enum)

* Valores: ORCAMENTO, EM\_EXECUCAO, FINALIZADO, CANCELADO.

#### 7\. OrdemServico.java

* Anotações: @Entity, @Table(name \= "ordens\_servico")  
* Atributos:  
  * id (Long — PK, número do Orçamento/OS)  
  * dataAbertura (LocalDateTime — preenchido automaticamente com LocalDateTime.now())  
  * dataFinalizacao (LocalDateTime — preenchido ao mudar status para FINALIZADO)  
  * status (StatusOS — @Enumerated(EnumType.STRING), inicia como StatusOS.ORCAMENTO)  
  * observacoesProblema (String — relato do cliente / diagnóstico mecânico)  
  * desconto (BigDecimal — padrão BigDecimal.ZERO)  
  * veiculo (Veiculo — @ManyToOne(optional \= false), @JoinColumn(name \= "veiculo\_id"))  
  * itens (List\<ItemOrdemServico\> — @OneToMany(mappedBy \= "ordemServico", cascade \= CascadeType.ALL, orphanRemoval \= true))  
* Métodos de Negócio:  
  * adicionarItem(ItemCatalogo item, int quantidade): cria ItemOrdemServico e vincula à lista.  
  * calcularValorTotal(): soma os subtotais dos itens e subtrai desconto (usando Java Stream API).  
  * aprovarOrcamento(): altera status de ORCAMENTO para EM\_EXECUCAO.  
  * finalizarServico(): altera status para FINALIZADO, registra dataFinalizacao e baixa estoque das peças utilizadas.

#### 8\. ItemOrdemServico.java (Entidade Associativa N:N)

* Anotações: @Entity, @Table(name \= "itens\_ordem\_servico")  
* Atributos:  
  * id (Long — PK)  
  * ordemServico (OrdemServico — @ManyToOne(optional \= false), @JoinColumn(name \= "os\_id"))  
  * itemCatalogo (ItemCatalogo — @ManyToOne(optional \= false), @JoinColumn(name \= "item\_id"))  
  * quantidade (Integer — obrigatório, $>0$)  
  * valorUnitarioPraticado (BigDecimal — cópia do preço no momento da criação da OS)  
* Método: getSubtotal() retorna valorUnitarioPraticado.multiply(BigDecimal.valueOf(quantidade)).

---

## 4\. Requisitos Funcionais e Consultas JPQL Obrigatórias

### 4.1. Telas JavaFX

5. Menu Principal (main-view.fxml): Barra superior ou lateral alternando entre Clientes, Veículos, Peças & Serviços e Orçamentos / OS.  
6. CRUD de Clientes e Veículos: Formulário de cadastro, botões Salvar, Limpar e Excluir, TableView para listagem e campo de busca dinâmica.  
7. CRUD de Catálogo (Peca / Servico): RadioButton ou ComboBox para alternar o cadastro entre Peça e Serviço, exibindo os campos específicos de cada subclasse.  
8. Tela de Orçamento / Ordem de Serviço (os-view.fxml):  
   * Seleção do Veículo (com busca por placa ou cliente).  
   * Adição de múltiplos itens (Peças ou Serviços) com quantidade e cálculo automático do total em tempo real.  
   * Botões de fluxo de status: Salvar como Orçamento, Aprovar / Iniciar OS, Finalizar OS e Gerar Recibo / Orçamento (TXT/HTML para impressão).

### 4.2. Consultas JPQL (Mínimo 2 exigidas na rubrica)

Implementar no OrdemServicoDAO:

3. Histórico de Manutenção por Placa ou Cliente:

```jpql
SELECT os FROM OrdemServico os
WHERE UPPER(os.veiculo.placa) LIKE :filtro
   OR LOWER(os.veiculo.cliente.nome) LIKE :filtro
ORDER BY os.dataAbertura DESC
```

4. Relatório Financeiro por Período e Status (Orçamentos vs. Serviços Finalizados):

```jpql
SELECT os.status, COUNT(os), SUM(os.desconto)
FROM OrdemServico os
WHERE os.dataAbertura BETWEEN :inicio AND :fim
GROUP BY os.status
```

(Complementado via Java Stream API para totalizar o faturamento líquido dos serviços finalizados).

---

## 5\. Divisão de Tarefas da Equipe (Sugestão para 3 a 4 Integrantes)

| Integrante / Papel | Responsabilidade Técnica | Entregáveis no Git |
| :---- | :---- | :---- |
| Dev 1 — Arquitetura & Núcleo | Configuração do projeto Maven (Java 21 \+ JavaFX \+ H2), persistence.xml, JPAUtil, MainController (navegação entre telas) e Cliente (Model \+ DAO \+ View \+ Controller). | Projeto base compilando \+ CRUD de Cliente funcionando. |
| Dev 2 — Veículos & Histórico | Entidade Veiculo (relacionamento 1:N com Cliente), VeiculoDAO, tela veiculo-view.fxml e filtro de histórico de OS por placa. | CRUD de Veiculo vinculado ao Cliente \+ consulta JPQL de histórico. |
| Dev 3 — Catálogo (POO / Herança) | Hierarquia ItemCatalogo, Peca e Servico (@Inheritance), ItemCatalogoDAO e tela catalogo-view.fxml com TableView e filtros. | CRUD polimórfico de Peças e Serviços \+ controle básico de estoque. |
| Dev 4 — Orçamento / OS & Relatórios | Entidades OrdemServico, ItemOrdemServico e StatusOS, OrdemServicoDAO, tela os-view.fxml, geração de recibo imprimível (ReciboUtil) e pacote Uber JAR final. | Fluxo completo Orçamento $\rightarrow$ OS \+ Recibo \+ .jar executável. |

---

## 6\. Regras de Ouro para o Repositório Git e Entrega

4. Commits de todos os membros: Cada integrante deve clonar o repositório e realizar commits na sua própria conta GitHub (critério avaliado pelo professor).  
5. Não subir arquivos de banco local: Adicionar dados/ e \*.db no .gitignore para não gerar conflito de merge no H2.  
6. LGPD: Nenhum dado real de clientes da oficina deve ser commitado no GitHub.  
7. Build Final: Gerar o executável com mvn clean package (que cria o Uber JAR via maven-shade-plugin) e testar no notebook da oficina junto com a pasta de backup.