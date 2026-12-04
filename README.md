# 🔧 Oficina Mecânica — Sistema de Gestão (oficinaAPP)

Sistema desktop desenvolvido em **Java** para o gerenciamento operacional e financeiro de oficinas mecânicas. A aplicação centraliza o cadastro de clientes e veículos, o gerenciamento de peças e serviços, a criação de orçamentos, o acompanhamento de ordens de serviço (OS), o controle automático de estoque e a emissão de comprovantes.

O objetivo do projeto é simplificar a rotina de uma oficina mecânica, reunindo em uma única aplicação os principais processos administrativos e operacionais.

---

## 📌 Funcionalidades

### 👥 Gestão de Clientes
- Cadastro, edição, exclusão e consulta de clientes.
- Busca por nome ou documento.
- Validação de unicidade de CPF/CNPJ.
- Normalização dos dados cadastrados.

### 🚗 Gestão de Veículos
- Cadastro e gerenciamento de veículos.
- Associação direta entre veículos e seus respectivos proprietários.
- Padronização automática das placas em letras maiúsculas.
- Consulta integrada com os dados dos clientes.

### 📦 Catálogo de Peças e Serviços
- Gerenciamento unificado de peças e serviços.
- Utilização de herança JPA com estratégia `SINGLE_TABLE`.
- **Peças:** controle de código do fabricante e quantidade disponível em estoque.
- **Serviços:** definição de tempo estimado de execução e prazo de garantia.

### 📝 Orçamentos e Ordens de Serviço (OS)
- Criação de orçamentos com múltiplos itens do catálogo.
- Cálculo automático de subtotais, descontos e valor total líquido.
- Controle do ciclo de vida das ordens de serviço por meio de uma máquina de estados:

  `Orçamento` → `Em Execução` → `Finalizado` / `Cancelado`

- Bloqueio de alterações nos itens e valores após a aprovação do orçamento.
- Baixa automática de estoque: ao finalizar uma OS, as quantidades das peças utilizadas são abatidas do banco de dados em uma única transação.
- Consulta do histórico de serviços por placa ou cliente.
- Indicador de faturamento líquido acumulado das ordens de serviço finalizadas.

### 🧾 Emissão de Recibos e Orçamentos
- Exportação de documentos em formato `.txt`.
- Comprovantes formatados com:
  - Dados do cliente e do veículo.
  - Discriminação de peças e serviços.
  - Informações sobre garantias.
  - Descontos aplicados.
  - Valores totais do orçamento ou serviço.

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Aplicação |
|---|---|
| **Java 21** | Linguagem principal |
| **JavaFX 21** | Desenvolvimento da interface gráfica |
| **FXML** | Estruturação dos layouts das telas |
| **Hibernate ORM 6.6** | Mapeamento objeto-relacional (ORM) |
| **Jakarta Persistence (JPA 3.1)** | Persistência e gerenciamento das entidades |
| **H2 Database 2.3** | Banco de dados relacional embarcado |
| **Apache Maven** | Gerenciamento de dependências e build |
| **Maven Wrapper** | Padronização da execução do Maven |

### Banco de Dados

O projeto utiliza o **H2 Database** em modo embarcado, armazenando os dados localmente em arquivos.

Caminho padrão do banco de dados:

```text
./dados/oficina_db
```

Isso permite executar a aplicação sem a necessidade de instalar ou configurar um servidor de banco de dados externo.

---

## 📁 Estrutura do Projeto

```text
oficinaAPP/
├── src/
│   └── main/
│       ├── java/
│       │   └── br/com/oficina/
│       │       ├── controller/   # Controladores das telas JavaFX
│       │       ├── dao/          # Acesso a dados e consultas JPQL
│       │       ├── model/        # Entidades JPA e regras de domínio
│       │       ├── util/         # Classes utilitárias
│       │       ├── App.java      # Inicialização da janela principal
│       │       └── Launcher.java # Ponto de entrada da aplicação
│       │
│       └── resources/
│           ├── fxml/             # Layouts das telas
│           └── META-INF/
│               └── persistence.xml # Configuração da persistência
│
├── dados/                        # Arquivos locais do banco H2
├── pom.xml                       # Configurações e dependências Maven
├── mvnw                          # Maven Wrapper (Linux/macOS)
├── mvnw.cmd                      # Maven Wrapper (Windows)
└── README.md
```

---

## 🚀 Como Executar o Projeto

### Pré-requisitos

Antes de executar a aplicação, certifique-se de possuir:

- **JDK 21** instalado.
- Variável de ambiente `JAVA_HOME` configurada.
- Git instalado (para clonar o repositório).

### 1. Clonar o repositório

Abra o terminal e execute:

```bash
git clone https://github.com/Guilhermelnx/oficinaAPP.git
```

Entre na pasta do projeto:

```bash
cd oficinaAPP
```

### 2. Executar em ambiente de desenvolvimento

No Windows, utilize o Maven Wrapper:

```powershell
.\mvnw.cmd clean compile exec:java -Dexec.mainClass="br.com.oficina.Launcher"
```

Alternativamente, abra o projeto no **IntelliJ IDEA** e execute a classe:

```text
br.com.oficina.Launcher
```

O Maven será responsável por baixar as dependências necessárias e compilar o projeto.

---

## 📦 Gerando o Executável Desktop

O projeto pode ser empacotado para distribuição em outras máquinas Windows utilizando o `jpackage`, ferramenta disponibilizada pelo JDK.

O procedimento gera uma aplicação no formato `app-image`, incluindo um runtime Java, evitando que o usuário final precise instalar o JDK separadamente.

### 1. Gerar o JAR

Execute:

```powershell
.\mvnw.cmd clean package -DskipTests
```

### 2. Preparar os arquivos

Crie uma pasta para armazenar o JAR:

```powershell
mkdir dist-jar
```

Copie o arquivo gerado pelo Maven:

```powershell
copy target\OficinaMecanica.jar dist-jar\
```

### 3. Gerar a aplicação executável

Execute o comando:

```powershell
jpackage --type app-image --name "OficinaMecanica" --input dist-jar --main-jar OficinaMecanica.jar --main-class br.com.oficina.Launcher --dest dist-app
```

Após a conclusão, a estrutura gerada será semelhante a:

```text
dist-app/
└── OficinaMecanica/
    ├── OficinaMecanica.exe
    └── app/
        ├── OficinaMecanica.jar
        └── runtime/
```

O executável estará disponível em:

```text
dist-app\OficinaMecanica\OficinaMecanica.exe
```

**Importante:** para distribuir a aplicação, envie a pasta `OficinaMecanica` completa, e não apenas o arquivo `.exe`, pois ela contém os arquivos e o runtime necessários para a execução.

---

## 👨‍💻 Equipe de Desenvolvimento

| Integrante | GitHub |
|---|---|
| **Guilherme Conceição Campos** | [@Guilhermelnx](https://github.com/Guilhermelnx) |
| **Gilvan Junior** | [@gilvandr](https://github.com/gilvandr) |
| **Matheus Castro de Souza** | [@MatheusCastro1227](https://github.com/MatheusCastro1227) |

---

## 🔗 Repositório

O código-fonte e o desenvolvimento do projeto estão disponíveis no GitHub:

**[github.com/Guilhermelnx/oficinaAPP](https://github.com/Guilhermelnx/oficinaAPP)**
