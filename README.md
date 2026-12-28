# Desafio Técnico SOC — Gestão de Agendamentos

[![CI](https://github.com/edmarsantos/soc-desafio-tecnico/actions/workflows/sonarcloud.yml/badge.svg?branch=main)](https://github.com/edmarsantos/soc-desafio-tecnico/actions/workflows/sonarcloud.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=edmarsantos_soc-desafio-tecnico&metric=alert_status)](https://sonarcloud.io/project/overview?id=edmarsantos_soc-desafio-tecnico)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=edmarsantos_soc-desafio-tecnico&metric=coverage)](https://sonarcloud.io/component_measures?id=edmarsantos_soc-desafio-tecnico&metric=coverage)

![Java](https://img.shields.io/badge/Java-8-ED8B00)
![Maven](https://img.shields.io/badge/Maven-3.9.11-C71A36)
![Struts](https://img.shields.io/badge/Apache%20Struts-2.5.28.3-007ACC)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162)
![Tests](https://img.shields.io/badge/Testes-610%20aprovados-brightgreen)
![JaCoCo](https://img.shields.io/badge/JaCoCo-93.72%25-brightgreen)

Aplicação web desenvolvida para o desafio técnico de desenvolvedor Java da SOC, com foco na gestão de funcionários, agendas e compromissos, integridade dos dados, regras de negócio e qualidade de software.

O desenvolvimento foi realizado a partir do projeto base disponibilizado pela SOC, preservando sua estrutura tecnológica e a compatibilidade com Java 8.

Além dos requisitos funcionais solicitados, foram implementados testes automatizados, análise de cobertura de código, integração contínua e análise estática de qualidade.

---

## Indicadores do projeto

| Indicador | Resultado |
|---|---:|
| Requisitos funcionais obrigatórios | 7 de 7 |
| Testes automatizados | 610 |
| Testes unitários | 303 |
| Testes de integração | 307 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Cobertura de linhas — JaCoCo | 93,72% |
| Cobertura de branches — JaCoCo | 94,16% |
| Cobertura de linhas — Business | 99,62% |
| Cobertura de linhas — Action | 95,30% |
| SonarCloud Quality Gate | Passed |
| GitHub Actions | Success |

Os resultados correspondem à baseline validada do projeto. Os badges de integração contínua e SonarCloud refletem os resultados publicados pelas respectivas ferramentas.

---

## Sumário

- [Objetivo](#objetivo)
- [Requisitos do desafio](#requisitos-do-desafio)
- [Funcionalidades](#funcionalidades)
- [Regras de negócio](#regras-de-negócio)
- [Tecnologias utilizadas](#tecnologias-utilizadas)
- [Arquitetura da aplicação](#arquitetura-da-aplicação)
- [Modelagem do banco de dados](#modelagem-do-banco-de-dados)
- [Instalação e execução](#instalação-e-execução)
- [Console H2](#console-h2)
- [Web Service SOAP](#web-service-soap)
- [Relatório e exportação Excel](#relatório-e-exportação-excel)
- [Roteiro de demonstração](#roteiro-de-demonstração)
- [Testes automatizados](#testes-automatizados)
- [Cobertura de código](#cobertura-de-código)
- [Integração contínua e SonarCloud](#integração-contínua-e-sonarcloud)
- [Estratégia de desenvolvimento](#estratégia-de-desenvolvimento)
- [Decisões técnicas](#decisões-técnicas)
- [Limitações e evoluções futuras](#limitações-e-evoluções-futuras)
- [Autor](#autor)

---

## Objetivo

Desenvolver uma aplicação web capaz de gerenciar funcionários, agendas e compromissos, garantindo a consistência das operações e permitindo a consulta de compromissos por período, com apresentação em tela e exportação para Excel.

A solução prioriza:

- Atendimento aos requisitos funcionais.
- Compatibilidade com o projeto base.
- Separação de responsabilidades.
- Integridade e consistência dos dados.
- Validação das regras de negócio.
- Facilidade de instalação e execução.
- Qualidade e manutenção do código.
- Prevenção de regressões por testes automatizados.

### Evolução do projeto base

O projeto original fornecido pela SOC disponibilizava o cadastro e a consulta de funcionários, além de um Web Service SOAP para busca de funcionário.

A partir dessa estrutura, foram desenvolvidos os módulos restantes, as regras de negócio, os relatórios e a infraestrutura de qualidade, mantendo as tecnologias propostas pelo desafio.

---

## Requisitos do desafio

| ID | Requisito solicitado | Status |
|---|---|---|
| RF01 | Completar o CRUD de funcionários | ✅ Implementado |
| RF02 | Criar CRUD de agendas com seleção de período disponível | ✅ Implementado |
| RF03 | Criar CRUD de compromissos | ✅ Implementado |
| RF04 | Excluir os compromissos vinculados ao excluir um funcionário | ✅ Implementado |
| RF05 | Impedir a exclusão de agendas que possuam compromissos vinculados | ✅ Implementado |
| RF06 | Impedir o cadastramento de compromissos fora da disponibilidade da agenda | ✅ Implementado |
| RF07 | Gerar relatório de compromissos por período em HTML e Excel | ✅ Implementado |

### Recursos complementares

| Recurso | Status |
|---|---|
| Pesquisa por código e nome | ✅ Implementado |
| Pesquisa de compromissos por período | ✅ Implementado |
| Validação da alteração de disponibilidade de agendas | ✅ Implementado |
| Confirmação de exclusão de registros | ✅ Implementado |
| Preservação do serviço SOAP | ✅ Implementado |
| Testes unitários e de integração | ✅ Implementado |
| Cobertura de código com JaCoCo | ✅ Implementado |
| Análise estática com SonarCloud | ✅ Implementado |
| Integração contínua com GitHub Actions | ✅ Implementado |

---

## Funcionalidades

### Funcionários

- Cadastro de funcionários.
- Listagem dos registros.
- Pesquisa por código ou nome.
- Edição de funcionários.
- Exclusão de funcionários.
- Exclusão em cascata dos compromissos vinculados.
- Confirmação da exclusão com aviso sobre os compromissos associados.

### Agendas

- Cadastro de agendas.
- Listagem e pesquisa por código ou nome.
- Edição de agendas.
- Definição do período disponível.
- Validação da alteração de disponibilidade.
- Bloqueio da exclusão quando existirem compromissos vinculados.

### Compromissos

- Cadastro de compromissos.
- Vinculação com funcionário e agenda.
- Definição de data e horário.
- Listagem e edição.
- Exclusão de compromissos.
- Pesquisa por código, funcionário, agenda ou período.
- Validação da disponibilidade da agenda.

### Relatórios

- Consulta de compromissos por intervalo de datas.
- Exibição dos resultados em HTML.
- Exportação para Excel no formato `.xlsx`.
- Formatação das colunas de data e horário.
- Ordenação dos registros.

### Web Service SOAP

- Consulta de funcionário por código.
- Preservação do contrato disponibilizado no projeto base.
- Tratamento de funcionário inexistente.
- Validação dos parâmetros recebidos.

---

## Regras de negócio

### Disponibilidade das agendas

| Código | Período | Horários permitidos |
|---:|---|---|
| 1 | Manhã | Antes de 12:00 |
| 2 | Tarde | A partir de 12:00 |
| 3 | Ambos | Qualquer horário válido |

O sistema valida a disponibilidade da agenda durante o cadastro e a edição de compromissos.

Exemplos:

| Agenda | Horário | Resultado |
|---|---|---|
| Manhã | 08:00 | Permitido |
| Manhã | 14:00 | Bloqueado |
| Tarde | 10:00 | Bloqueado |
| Tarde | 15:00 | Permitido |
| Ambos | 08:00 | Permitido |
| Ambos | 15:00 | Permitido |

### Integridade referencial

| Operação | Comportamento |
|---|---|
| Excluir funcionário | Exclui também os compromissos vinculados |
| Excluir agenda sem compromissos | Permitido |
| Excluir agenda com compromissos | Bloqueado |
| Cadastrar compromisso com funcionário inexistente | Bloqueado |
| Cadastrar compromisso com agenda inexistente | Bloqueado |
| Alterar disponibilidade de agenda com compromissos incompatíveis | Bloqueado |

Parte das regras de integridade também é garantida diretamente pelo banco de dados, por meio de chaves estrangeiras e restrições.

### Validações adicionais

- Obrigatoriedade dos campos necessários.
- Nomes limitados a 255 caracteres.
- Códigos numéricos e positivos.
- Validação de datas e horários.
- Rejeição de horários com frações de segundo.
- Validação da data inicial e final nas consultas por período.
- Tratamento de registros inexistentes.

---

## Tecnologias utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 8 | Linguagem de programação |
| Maven | 3.9.11 | Gerenciamento de dependências e build |
| Apache Struts | 2.5.28.3 | Framework MVC |
| JSP | — | Renderização das páginas |
| Bootstrap | 5.1.3 | Interface web |
| JDBC | — | Acesso ao banco de dados |
| H2 Database | 2.1.210 | Banco de dados em memória |
| Eclipse Jetty | 9.4.7 | Servidor de execução local |
| JAX-WS | 2.3.2 | Web Service SOAP |
| Apache POI | 5.5.1 | Geração de planilhas Excel |
| JUnit Jupiter | 5.10.3 | Testes automatizados |
| JaCoCo | 0.8.13 | Cobertura de código |
| SonarCloud | — | Análise estática de qualidade |
| GitHub Actions | — | Integração contínua |
| Git | — | Controle de versão |

---

## Arquitetura da aplicação

A solução utiliza uma arquitetura web monolítica organizada em camadas, preservando o padrão MVC e a estrutura tecnológica do projeto base.

```mermaid
flowchart TD
    U[Usuário / Navegador]
    S[Cliente SOAP]

    U --> WEB[Struts 2 / Camada Web]
    WEB --> ACTION[Action]
    ACTION --> BUSINESS[Business]
    ACTION --> VIEW[JSP / Bootstrap]
    ACTION --> REL[Relatório Excel / Apache POI]

    S --> SOAP[Web Service SOAP / JAX-WS]
    SOAP --> BUSINESS

    BUSINESS --> DAO[DAO / JDBC]
    DAO --> DB[(H2 Database)]
```

### Responsabilidades das camadas

| Camada | Responsabilidade |
|---|---|
| Action | Receber requisições, encaminhar operações à camada de negócio e definir a resposta |
| Business | Centralizar regras de negócio e validações |
| DAO | Realizar operações de persistência utilizando JDBC |
| VO | Representar os dados das entidades |
| Filter | Representar parâmetros de pesquisa |
| Infra | Disponibilizar classes de apoio, enums e coordenação de operações |
| SOAP | Expor operações de integração |
| Relatório | Gerar os arquivos Excel |
| Exception | Representar exceções técnicas e de negócio |

### Estrutura do projeto

```text
soc-desafio-tecnico/
│
├── .github/
│   └── workflows/
│       └── sonarcloud.yml
│
├── src/
│   ├── main/
│   │   ├── java/br/com/soc/sistema/
│   │   │   ├── action/
│   │   │   ├── business/
│   │   │   ├── dao/
│   │   │   ├── exception/
│   │   │   ├── filter/
│   │   │   ├── infra/
│   │   │   ├── relatorio/
│   │   │   ├── soap/
│   │   │   └── vo/
│   │   │
│   │   ├── resources/
│   │   │   ├── struts.xml
│   │   │   ├── ApplicationResources.properties
│   │   │   └── CRIA_TABELAS_E_INSERE_REGISTROS_INICIAIS.sql
│   │   │
│   │   └── webapp/
│   │       ├── funcionario/
│   │       ├── agenda/
│   │       ├── compromisso/
│   │       ├── relatorio/
│   │       └── WEB-INF/
│   │
│   └── test/
│       └── java/br/com/soc/sistema/
│
├── pom.xml
├── .gitignore
└── README.md
```

---

## Modelagem do banco de dados

A aplicação utiliza três entidades principais: funcionário, agenda e compromisso.

```mermaid
erDiagram
    funcionario ||--o{ compromisso : "possui"
    agenda ||--o{ compromisso : "recebe"

    funcionario {
        BIGINT rowid PK
        VARCHAR nm_funcionario
    }

    agenda {
        BIGINT rowid PK
        VARCHAR nm_agenda
        INTEGER periodo_disponivel
    }

    compromisso {
        BIGINT rowid PK
        BIGINT id_funcionario FK
        BIGINT id_agenda FK
        DATE dt_compromisso
        TIME hr_compromisso
    }
```

### Restrições de integridade

- Chaves primárias geradas automaticamente.
- Funcionário e agenda obrigatórios nos compromissos.
- Data e horário obrigatórios.
- Período disponível restrito aos valores 1, 2 e 3.
- `ON DELETE CASCADE` no relacionamento com funcionário.
- `ON DELETE RESTRICT` no relacionamento com agenda.

O script de inicialização está disponível em:

[`CRIA_TABELAS_E_INSERE_REGISTROS_INICIAIS.sql`](src/main/resources/CRIA_TABELAS_E_INSERE_REGISTROS_INICIAIS.sql)

### Dados iniciais

O banco é inicializado automaticamente com:

- Quatro funcionários.
- Três agendas.
- Nenhum compromisso cadastrado.

O H2 utiliza armazenamento em memória. Os dados são reinicializados quando a aplicação é encerrada e iniciada novamente.

Não é necessária a instalação de um servidor de banco de dados externo.

---

## Instalação e execução

### Pré-requisitos

- JDK 8.
- Apache Maven.
- Git.

O projeto foi desenvolvido e validado utilizando Java 8 e Maven 3.9.11.

Confirme a configuração do ambiente:

```bash
java -version
mvn -version
```

O Maven deve estar utilizando o Java 8.

### 1. Clonar o repositório

```bash
git clone https://github.com/edmarsantos/soc-desafio-tecnico.git
```

### 2. Acessar o diretório

```bash
cd soc-desafio-tecnico
```

### 3. Compilar e executar os testes

```bash
mvn clean package
```

O resultado esperado é:

```text
Tests run: 610, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

O artefato gerado estará disponível em:

```text
target/avaliacao.war
```

### 4. Iniciar a aplicação

```bash
mvn jetty:run
```

### 5. Acessar a aplicação

| Recurso | Endereço |
|---|---|
| Aplicação web | http://localhost:8080/avaliacao |
| Console H2 | http://localhost:8080/avaliacao/h2-console |
| Web Service SOAP | http://localhost:8080/avaliacao/soap |
| WSDL | http://localhost:8080/avaliacao/soap?wsdl |

Para encerrar a execução, utilize `Ctrl+C`.

Caso a porta 8080 esteja ocupada, é possível utilizar uma porta alternativa:

```bash
mvn jetty:run "-Djetty.http.port=8081"
```

Nesse caso, ajuste os endereços de acesso para a porta selecionada.

---

## Console H2

O console H2 permite consultar os registros armazenados durante a execução da aplicação.

Antes de acessar o console, abra a aplicação web para inicializar o banco de dados.

Acesse:

http://localhost:8080/avaliacao/h2-console

Utilize as seguintes configurações:

| Campo | Valor |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:avaliacao` |
| User Name | Deixar vazio |
| Password | Deixar vazio |

Exemplos de consultas:

```sql
SELECT * FROM funcionario;

SELECT * FROM agenda;

SELECT * FROM compromisso;
```

A configuração utilizada destina-se exclusivamente ao ambiente local de avaliação.

---

## Web Service SOAP

O projeto preserva o Web Service SOAP disponibilizado pela SOC para consulta de funcionários.

### WSDL

```text
http://localhost:8080/avaliacao/soap?wsdl
```

### Operação

```text
buscarFuncionario
```

### Exemplo de requisição

Método: `POST`

URL:

```text
http://localhost:8080/avaliacao/soap
```

Content-Type:

```text
text/xml; charset=UTF-8
```

Body:

```xml
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:soap="http://soap.sistema.soc.com.br/">

    <soapenv:Header/>

    <soapenv:Body>
        <soap:buscarFuncionario>
            <arg0>1</arg0>
        </soap:buscarFuncionario>
    </soapenv:Body>

</soapenv:Envelope>
```

### Comportamento esperado

| Cenário | Resultado |
|---|---|
| Funcionário existente | Retorna código e nome |
| Funcionário inexistente | Funcionário não encontrado |
| Código inválido | SOAP Fault com mensagem de validação |

Exemplo de retorno para o código 1, considerando os dados iniciais:

```text
FuncionarioVo [rowid=1, nome=João]
```

A operação pode ser testada utilizando Postman ou SoapUI.

---

## Relatório e exportação Excel

O módulo de relatórios permite consultar os compromissos cadastrados em determinado intervalo de datas.

### Filtros

- Data inicial.
- Data final.

Ambos os campos são obrigatórios.

### Informações apresentadas

| Coluna |
|---|
| Código do funcionário |
| Nome do funcionário |
| Código da agenda |
| Nome da agenda |
| Data do compromisso |
| Horário do compromisso |

O relatório pode ser utilizado em dois formatos:

- HTML, com exibição diretamente na interface web.
- Excel, utilizando o formato `.xlsx`.

### Exportação

A geração da planilha é realizada com Apache POI.

O arquivo disponibilizado para download é:

```text
relatorio-compromissos.xlsx
```

A exportação preserva os dados consultados e utiliza tipos apropriados para data e horário no Excel.

Como o banco inicial não possui compromissos, cadastre alguns registros antes de realizar o primeiro teste do relatório.

---

## Roteiro de demonstração

Para facilitar a avaliação das principais funcionalidades, sugere-se o seguinte roteiro:

| Etapa | Operação | Resultado esperado |
|---:|---|---|
| 1 | Cadastrar um funcionário | Registro disponível na listagem |
| 2 | Cadastrar uma agenda do período da manhã | Agenda disponível para seleção |
| 3 | Cadastrar compromisso às 08:00 | Cadastro permitido |
| 4 | Tentar cadastrar compromisso às 15:00 na agenda da manhã | Cadastro bloqueado |
| 5 | Tentar alterar a disponibilidade da agenda para tarde | Alteração bloqueada |
| 6 | Tentar excluir a agenda vinculada | Exclusão bloqueada |
| 7 | Consultar o relatório no período do compromisso | Registro exibido em HTML |
| 8 | Exportar o relatório | Download do arquivo Excel |
| 9 | Consultar o funcionário pelo serviço SOAP | Funcionário localizado |
| 10 | Excluir o funcionário cadastrado | Compromissos vinculados excluídos |
| 11 | Excluir a agenda sem compromissos | Exclusão permitida |

Esse roteiro contempla as principais regras de negócio solicitadas no desafio.

---

## Testes automatizados

O projeto utiliza JUnit 5 para validar o comportamento das funcionalidades e prevenir regressões.

### Distribuição dos testes

| Categoria | Quantidade |
|---|---:|
| Testes unitários | 303 |
| Testes de integração | 307 |
| **Total** | **610** |

### Cenários contemplados

- Regras de negócio.
- Validação dos campos obrigatórios.
- Busca e persistência de funcionários.
- Disponibilidade das agendas.
- Cadastro e edição de compromissos.
- Integridade referencial.
- Exclusão em cascata.
- Bloqueio de exclusão de agendas.
- Consultas por período.
- Integração com banco H2.
- Camada Action.
- Contrato e implementação SOAP.
- Relatório de compromissos.
- Conteúdo e estrutura da planilha Excel.

Os testes de integração utilizam uma instância real do H2, permitindo verificar o comportamento conjunto das regras de negócio e da camada de persistência.

Os testes da camada Action exercitam diretamente os métodos das Actions. A validação das telas no navegador foi realizada manualmente.

### Executar os testes

```bash
mvn clean test
```

### Executar os testes com cobertura

```bash
mvn clean verify -Pcoverage
```

### Resultado consolidado

```text
Tests run: 610
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Os relatórios de execução são disponibilizados em:

```text
target/surefire-reports/
```

---

## Cobertura de código

A análise de cobertura é realizada com JaCoCo, por meio do profile Maven `coverage`.

### Indicadores

| Métrica | Cobertura |
|---|---:|
| Linhas de código | 93,72% |
| Branches | 94,16% |
| Linhas da camada Business | 99,62% |
| Linhas da camada Action | 95,30% |

A estratégia de cobertura priorizou as regras de negócio, a integridade dos dados e os fluxos relevantes das funcionalidades implementadas.

Para gerar os relatórios:

```bash
mvn clean verify -Pcoverage
```

Abra o arquivo:

```text
target/site/jacoco/index.html
```

Também são disponibilizados os formatos XML e CSV.

Cobertura de código representa a proporção de código exercitada pelos testes, não uma garantia de ausência de defeitos ou vulnerabilidades.

---

## Integração contínua e SonarCloud

O projeto possui um pipeline de integração contínua implementado com GitHub Actions.

O workflow está disponível em:

[.github/workflows/sonarcloud.yml](.github/workflows/sonarcloud.yml)

### Fluxo de integração contínua

```mermaid
flowchart TD
    A[Push nas branches configuradas / Pull Request]
    B[Checkout do projeto]
    C[Configuração Java 8]
    D[Build Maven]
    E[Execução dos testes]
    F[Geração do WAR e JaCoCo]
    G[Publicação dos relatórios]
    H{Análise SonarCloud habilitada?}
    I[Configuração Java 21]
    J[Análise SonarCloud]
    K[Quality Gate]
    L[Resultado do pipeline]

    A --> B --> C --> D --> E --> F --> G --> H
    H -->|Sim| I --> J --> K --> L
    H -->|Não| L
```

### Etapas do pipeline

1. Checkout do código.
2. Configuração do Java 8.
3. Compilação e execução dos testes.
4. Geração dos relatórios JaCoCo.
5. Geração do artefato WAR.
6. Publicação dos relatórios de testes e cobertura.
7. Configuração do Java 21 exclusivamente para análise SonarCloud.
8. Análise estática de qualidade.
9. Verificação do Quality Gate.

A etapa SonarCloud é executada na branch `main` e nos Pull Requests originados no próprio repositório, conforme as condições do workflow.

### Compatibilidade com Java 8

O Java 21 utilizado pelo SonarScanner não altera a versão Java da aplicação.

A compilação, a execução dos testes e a geração do WAR continuam sendo realizadas com Java 8.

### Resultados e artefatos

- [GitHub Actions — Histórico de execuções](https://github.com/edmarsantos/soc-desafio-tecnico/actions)
- [SonarCloud — Dashboard de qualidade](https://sonarcloud.io/project/overview?id=edmarsantos_soc-desafio-tecnico)

![Dashboard de qualidade do SonarCloud](docs/images/sonarcloud-dashboard.webp)

Os relatórios Surefire e JaCoCo podem ser baixados pelos artefatos disponibilizados em cada execução correspondente do pipeline.

O indicador de cobertura do SonarCloud combina informações de linhas e condições, podendo apresentar valor diferente da cobertura de linhas exibida pelo JaCoCo.

---

## Estratégia de desenvolvimento

O desenvolvimento foi organizado de forma incremental, com branches por funcionalidade, commits descritivos e integração por Pull Requests.

| Etapa | Branch | Pull Request |
|---|---|---|
| Fundação do projeto | `feature/project-foundation` | [PR #2](https://github.com/edmarsantos/soc-desafio-tecnico/pull/2) |
| CRUD de funcionários | `feature/employee-crud` | [PR #3](https://github.com/edmarsantos/soc-desafio-tecnico/pull/3) |
| CRUD de agendas | `feature/agenda-crud` | [PR #4](https://github.com/edmarsantos/soc-desafio-tecnico/pull/4) |
| CRUD de compromissos | `feature/appointment-crud` | [PR #5](https://github.com/edmarsantos/soc-desafio-tecnico/pull/5) |
| Regras de negócio | `feature/business-rules` | [PR #6](https://github.com/edmarsantos/soc-desafio-tecnico/pull/6) |
| Relatório e Excel | `feature/appointment-report` | [PR #7](https://github.com/edmarsantos/soc-desafio-tecnico/pull/7) |
| Testes e qualidade | `feature/project-quality` | [PR #8](https://github.com/edmarsantos/soc-desafio-tecnico/pull/8) |
| Documentação | `feature/project-documentation` | [PR #9](https://github.com/edmarsantos/soc-desafio-tecnico/pull/9) |

Essa estratégia permitiu evoluir a aplicação de maneira organizada, validar as funcionalidades por etapas e reduzir o risco de regressões.

---

## Decisões técnicas

| Decisão | Justificativa |
|---|---|
| Aproveitar o projeto base | Preservar as tecnologias e a proposta original do desafio |
| Manter Java 8 | Garantir compatibilidade com o ambiente solicitado |
| Organizar a aplicação em camadas | Separar responsabilidades e facilitar a manutenção |
| Centralizar validações na camada Business | Evitar duplicação das regras de negócio |
| Utilizar restrições no banco | Reforçar a integridade referencial |
| Coordenar operações críticas | Evitar inconsistências entre operações concorrentes dentro da mesma instância |
| Utilizar H2 em memória | Simplificar a instalação e avaliação |
| Utilizar Apache POI | Gerar documentos Excel com tipos de dados apropriados |
| Implementar testes automatizados | Validar os comportamentos e prevenir regressões |
| Utilizar JaCoCo e SonarCloud | Obter visibilidade sobre cobertura e qualidade de código |
| Utilizar GitHub Actions | Automatizar a validação do projeto |

---

## Limitações e evoluções futuras

A aplicação foi desenvolvida para avaliação técnica, respeitando o escopo e a estrutura do desafio.

### Limitações conhecidas

- O banco H2 utiliza armazenamento em memória.
- A aplicação não possui autenticação ou autorização por perfil.
- A aplicação não impede compromissos simultâneos; a regra implementada considera a disponibilidade do período da agenda.
- A coordenação das operações é restrita a uma única instância da aplicação.
- A pesquisa por nome utiliza os curingas disponíveis nas consultas SQL.
- Não foram implementados testes automatizados de navegador.
- Algumas dependências legadas possuem vulnerabilidades conhecidas e exigiriam revisão antes de uma utilização em produção.

### Considerações de segurança

O projeto destina-se exclusivamente à avaliação técnica em ambiente local e isolado.

O servidor Jetty pode aceitar conexões provenientes de outras interfaces de rede. Utilize mecanismos de proteção do ambiente para impedir acessos externos não autorizados.

**Não exponha a aplicação ou o console H2 à internet.**

Uma implantação em produção exigiria, entre outras medidas, atualização das dependências legadas, autenticação, controle de acesso, restrição dos serviços administrativos e revisão de segurança.

### Possíveis evoluções

- Atualização do framework e das dependências legadas.
- Autenticação e autorização.
- Persistência em banco de dados externo.
- Validação de conflitos entre compromissos.
- Paginação de resultados.
- Testes automatizados de interface.
- Análise automatizada de vulnerabilidades das dependências.
- Monitoramento e observabilidade.

Essas evoluções não integram o escopo funcional obrigatório desta entrega.

---

## Autor

**Edmar Santos**

Pós-graduando em Engenharia e Arquitetura de Software — FIAP.


[![GitHub](https://img.shields.io/badge/GitHub-edmarsantos-181717?logo=github)](https://github.com/edmarsantos)

---

Projeto desenvolvido para fins de avaliação técnica no processo seletivo da SOC.
