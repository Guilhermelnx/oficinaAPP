# Oficina Mecânica — Sistema de Gestão (oficinaAPP)

Aplicação desktop desenvolvida em Java para o controle operacional e financeiro de oficinas mecânicas. O sistema centraliza o cadastro de clientes e veículos, o catálogo de peças e serviços, a abertura de orçamentos, o acompanhamento de ordens de serviço (OS), a baixa automática de estoque e a emissão de comprovantes.

---

## Funcionalidades

* **Gestão de Clientes:** Cadastro, edição, exclusão e busca por nome ou documento, com validação de unicidade de CPF/CNPJ e normalização de registros.
* **Gestão de Veículos:** Vínculo direto entre veículo e proprietário, padronização automática de placas em caixa alta e consulta integrada.
* **Catálogo de Peças e Serviços:** Controle unificado utilizando herança JPA (`SINGLE_TABLE`), diferenciando peças (código de fabricante e saldo em estoque) de serviços (tempo estimado e prazo de garantia).
* **Orçamentos e Ordens de Serviço (OS):**
  * Montagem de orçamentos com múltiplos itens do catálogo, cálculo automático de subtotais, aplicação de descontos e total líquido.
  * Máquina de estados controlada (`Orçamento` → `Em Execução` → `Finalizado` / `Cancelado`), bloqueando alterações de itens e valores após a aprovação.
  * **Baixa Automática de Estoque:** Ao finalizar uma OS, o sistema abate em transação única as quantidades das peças utilizadas no banco de dados.
  * **Histórico e Faturamento:** Busca rápida por placa ou cliente e indicador acumulado do faturamento líquido das ordens finalizadas.
* **Emissão de Recibos e Orçamentos (`.txt`):** Exportação de comprovante formatado contendo dados do cliente, veículo, discriminação de peças/serviços, garantias, descontos e totais.

---

## Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Interface Gráfica:** JavaFX 21 (FXML)
* **Persistência / ORM:** Hibernate ORM 6.6 + Jakarta Persistence (JPA 3.1)
* **Banco de Dados:** H2 Database 2.3 (embarcado em arquivo local `./dados/oficina_db`)
* **Gerenciador de Dependências e Build:** Apache Maven (com Maven Wrapper)

---

## Estrutura do Projeto

```text
oficinaAPP/
├── src/
│   └── main/
│       ├── java/br/com/oficina/
│       │   ├── controller/   # Controladores das telas JavaFX
│       │   ├── dao/          # Camada de acesso a dados e consultas JPQL
│       │   ├── model/        # Entidades JPA e regras de domínio
│       │   ├── util/         # Utilitários (JPAUtil, AlertaUtil, ReciboUtil)
│       │   ├── App.java      # Inicialização da janela principal JavaFX
│       │   └── Launcher.java # Ponto de entrada da aplicação
│       └── resources/
│           ├── fxml/         # Layouts das telas (main, cliente, veiculo, catalogo, os)
│           └── META-INF/     # Configuração de persistência (persistence.xml)
├── pom.xml
└── README.md

Como Executar o Projeto
Pré-requisitos

    JDK 21 instalado e configurado na variável de ambiente JAVA_HOME.

Executando em ambiente de desenvolvimento

    Clone o repositório:
    Bash

    git clone [https://github.com/Guilhermelnx/oficinaAPP.git](https://github.com/Guilhermelnx/oficinaAPP.git)
    cd oficinaAPP

    Compile e execute via Maven Wrapper (Windows):
    PowerShell

    .\mvnw.cmd clean compile exec:java -Dexec.mainClass="br.com.oficina.Launcher"

    (Ou abra o projeto no IntelliJ IDEA e execute diretamente a classe br.com.oficina.Launcher).

Gerando o Executável Desktop (.exe portátil)

Para gerar o pacote standalone com runtime Java embutido:

    Gere o Fat JAR com o Maven:
    PowerShell

    .\mvnw.cmd clean package -DskipTests

    Empacote a aplicação com o jpackage:
    PowerShell

    mkdir dist-jar
    copy target\OficinaMecanica.jar dist-jar\
    jpackage --type app-image --name "OficinaMecanica" --input dist-jar --main-jar OficinaMecanica.jar --main-class br.com.oficina.Launcher --dest dist-app

    A pasta dist-app\OficinaMecanica\ conterá o executável OficinaMecanica.exe pronto para distribuição.

Equipe de Desenvolvimento

    Guilherme Conceição Campos (@Guilhermelnx)

    Gilvan Junior (@gilvandr)

    Matheus Castro de Souza (@MatheusCastro1227)
