# Você Aluga

Sistema de gestão da locadora de veículos **Você Aluga**, desenvolvido para a disciplina de
Engenharia de Software (CEFET/RJ — Campus Maria da Graça).

- **Linguagem:** Java 21
- **Interface:** JavaFX 21 (FXML)
- **Arquitetura:** MVC, com DAO, Factory e Observer
- **Banco de dados:** MySQL 8 (JDBC)
- **Testes:** JUnit 5 + Mockito, cobertura com JaCoCo

## Como executar

Pré-requisitos: JDK 21, Maven 3.8+ e Docker.

1. Suba o banco (o schema e os dados de exemplo são carregados automaticamente na primeira vez):

   ```bash
   docker compose up -d
   ```

2. Execute a aplicação:

   ```bash
   mvn javafx:run
   ```

3. Entre com um dos usuários de exemplo (senha `123456` para todos):

   | Login | Papel | Filial |
   |---|---|---|
   | `gerente.centro` | Gerente | Rio Centro |
   | `agente.centro` | Agente de locação | Rio Centro |
   | `gerente.barra` | Gerente | Rio Barra |
   | `agente.sp` | Agente de locação | São Paulo Paulista |

Para recriar o banco do zero (os dados de exemplo usam datas relativas ao dia da carga):

```bash
docker compose down -v
docker compose up -d
```

Backup do banco (RNF05), com o contêiner no ar (gera `backups/voce_aluga_AAAAMMDD_HHMMSS.sql`):

```powershell
.\database\backup.ps1
```

Em Linux/macOS use `./database/backup.sh`. O cabeçalho de cada script explica como agendar e como restaurar.

A conexão é configurada em `src/main/resources/br/cefet/vocealuga/database.properties`
(porta 3307) e pode ser sobrescrita com `-Ddb.url=... -Ddb.usuario=... -Ddb.senha=...`.

## Testes

```bash
mvn test
```

Relatórios gerados:

- resultados por caso de teste: `target/surefire-reports/`
- cobertura: `target/site/jacoco/index.html`

## Estrutura

```
src/main/java/br/cefet/vocealuga/
├── App.java                 cria o Model e abre a primeira visão
├── controller/              um controlador por visão (FXML)
└── model/                   regras de negócio e persistência
    ├── *Model.java          regras de cada processo (um por diagrama de atividades)
    ├── entity/              TransferObjects, um por tabela, e enums
    ├── dao/                 interfaces de acesso a dados
    │   ├── mysql/           implementações JDBC
    │   └── simulated/       operadora de cartão simulada
    ├── factory/             ConnectionFactory e DAOFactory
    └── observer/            Observavel e Observador
src/main/resources/br/cefet/vocealuga/view/   visões (FXML e CSS)
database/                    schema.sql (modelo físico) e seed.sql (dados de exemplo)
diagrama-de-atividades/      diagramas de atividades (PlantUML)
docs/                        arquitetura, plano e resultados de testes, ajustes da documentação
```

## Documentação

- [Arquitetura MVC](docs/diagrams/mvc/mvc.puml), [colaboração MVC](docs/diagrams/sequence/mvc-sequencia.puml) e [diagrama de pacotes](docs/diagrams/package/pacotes.puml)
- [Plano de testes](docs/tests/PLANO_DE_TESTES.md) e [resultados](docs/tests/RESULTADOS_DOS_TESTES.md)
- [Ajustes pendentes na documentação](docs/AJUSTES_DOCUMENTACAO.md)

### Visualizar o banco de dados

A pasta [`docs/banco`](docs/banco) traz a documentação do banco em páginas web, sem precisar instalar
MySQL, Docker ou DBeaver: basta baixar o repositório e abrir o arquivo `docs/banco/index.html` no navegador
(duplo clique no arquivo).

- **Tables:** lista das 38 tabelas; clique em uma tabela para ver colunas, tipos, chaves, índices e o diagrama
  das tabelas relacionadas.
- **Relationships:** diagrama de entidade-relacionamento completo.
- **Dados:** registros dos dados de exemplo (`database/seed.sql`) de cada tabela.

## Equipe

Anna Beatriz, Felipe Costa e Jeovanna Picanço — Prof. Sildenir Alves Ribeiro.
