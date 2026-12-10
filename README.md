# routers-camel

Projeto de exemplo mostrando a integração entre Apache Camel, Spring Boot
e jOOQ, com rotas simples de Direct, Timer, File e REST para usuários.

## O que faz

Rotas Camel (em `adapters/in/camel/routes/`):

| Rota | O que faz |
| --- | --- |
| `direct:insertUser` | Recebe um usuário e o salva no banco via `UserRouteAdapter`. |
| `direct:findUser` | Busca um usuário pelo `id` (header `id`) e o devolve no corpo. |
| `timer:foo` (10s) | Imprime `Timer Route Online` no console a cada 10 segundos. |
| `file://` | Observa a pasta de entrada, processa cada arquivo linha a linha (`FileProcessor`) e o move para a pasta de saída. |
| REST `/user` | `POST /user/include` cria um usuário; `GET /user/{id}` busca um usuário por id. |

O usuário é persistido na tabela `users` (H2) com jOOQ; o domínio
(`User`, `UserService`) não conhece Camel, Spring ou jOOQ.

## Stack

- Java 25
- Spring Boot 4.2.0 (Spring MVC, jOOQ 3.21 gerenciado pelo BOM do Boot)
- Apache Camel 4.24.0 (LTS, com suporte a Java 25)
- H2 (arquivo em execução; em memória nos testes)
- JUnit 5 + Mockito + RestTestClient
- Maven Wrapper

## Como rodar

```bash
./mvnw spring-boot:run
# ou, depois do build:
java -jar target/routers-camel-1.0-SNAPSHOT.jar
```

A aplicação sobe na porta 8080. Exemplos:

```bash
# criar um usuário
curl -X POST http://localhost:8080/user/include \
  -H 'Content-Type: application/json' \
  -d '{"id":1,"name":"Bruno","email":"bruno@example.com"}'

# buscar o usuário
curl http://localhost:8080/user/1
```

Para testar a rota de arquivos, coloque um arquivo em `./camel/input/` —
ele é processado e movido para `./camel/output/`.

## Configuração

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:h2:file:./data/cameljooq` | URL JDBC do H2 |
| `DATABASE_USERNAME` | `sa` | Usuário do banco |
| `DATABASE_PASSWORD` | — (vazio) | Senha do banco (só H2 local) |
| `CAMEL_FILE_INPUT` | `./camel/input` | Pasta observada pela rota de arquivos |
| `CAMEL_FILE_OUTPUT` | `./camel/output` | Pasta de destino da rota de arquivos |

Nunca coloque credenciais reais em arquivos commitados; use variáveis de
ambiente. O banco local é um H2 em arquivo, criado na primeira execução
a partir de `schema.sql` (idempotente).

## Testes

```bash
./mvnw -B verify
```

Os testes usam H2 em memória — nenhum serviço externo é necessário. São
5 classes de teste:

- `UserServiceTest` — validação do domínio sem Spring.
- `JooqUserRepositoryTest` — salvar e buscar com jOOQ no H2.
- `UserRoutesTest` — rotas `direct:insertUser` / `direct:findUser` com `ProducerTemplate`.
- `RestUserRouteTest` — `POST /user/include` e `GET /user/{id}` com RestTestClient, incluindo o 400 de usuário inválido.
- `FileRouteTest` — arquivo colocado na pasta de entrada chega à pasta de saída.

A rota de timer não tem teste (só imprime um heartbeat a cada 10s).

## Organização do código (arquitetura hexagonal)

```
src/main/java/org/br/camel/
├── RoutersCamelApplication.java
├── domain/
│   ├── model/          # User (record puro)
│   ├── exceptions/     # UserValidationException
│   ├── ports/in/       # UserUseCase
│   ├── ports/out/      # UserRepositoryPort
│   └── service/        # UserService
├── adapters/
│   ├── in/camel/       # FileProcessor, UserPayload, UserRouteAdapter
│   │   └── routes/     # FileRoute, FindUserRoute, InsertUserRoute,
│   │                   # RestUserRoute, TimerRoute
│   └── out/persistence/ # JooqUserRepository
└── infrastructure/
    └── config/         # DomainConfig
```

Regras: o domínio não importa Spring, Camel ou jOOQ; os adaptadores
dependem do domínio; a infraestrutura faz o wiring do Spring. O
`DSLContext` do jOOQ e o `DataSource` são auto-configurados pelo Boot
(`spring-boot-starter-jooq`).

## CI

- `.github/workflows/ci.yml` — build e testes em todo push/PR para
  `master`, com JDK 25 (testes em H2, sem serviços externos).
- `.github/workflows/auto-pr.yml` — a cada push em `feature/*`, roda
  build e testes e, se passarem, cria automaticamente um PR para a
  `master`. O merge é sempre manual.

## Desvios do original (detalhes em `RETRY_NOTES.md`)

- **Camel 2.18.1 → 4.24.0, Spring 4.3.6 → Boot 4.2.0, Java 1.8 → 25**:
  WAR + `web.xml` + `applicationContext.xml` substituídos por Spring
  Boot; `log4j.properties` removido (SLF4J + Logback, padrão do Boot).
- **Restlet removido**: o componente `camel-restlet` foi removido do
  Camel já na versão 3. A REST DSL agora usa `platform-http`, servida
  pelo mesmo servidor embutido da aplicação (porta 8080); as URLs
  (`POST /user/include`, `GET /user/{id}`) não mudaram.
- **POST agora persiste**: no original, `POST /user/include` caía em
  `direct:insertUser`, que só imprimia o exchange — o usuário nunca era
  salvo, embora existissem `UserService.insert` e `UserDAO.insert`. A
  rota agora chama o caso de uso e persiste. O `UserProcess` (só
  `System.out.println`) foi removido; o log continua na rota.
- **Tabela `user` → `users`**: `USER` é palavra reservada no H2 2.x e
  o `CREATE TABLE user` original falha no H2 atual. As colunas
  (`id`, `name`, `email`) não mudaram.
- **jOOQ sem codegen**: o original gerava as classes jOOQ em build a
  partir de um H2 em arquivo (`jooq-codegen-maven` + `sql-maven-plugin`).
  As queries agora usam o DSL dinâmico do jOOQ, sem código gerado —
  nada para regenerar e nenhum banco em build.
- **Validação agora existe**: `UserValidationException` existia no
  original mas nunca era usada. O serviço de domínio agora valida
  (id, nome e e-mail obrigatórios) e a rota REST devolve HTTP 400.
- **Credenciais**: usuário/senha do H2 saíram dos arquivos
  `database-config.properties` / `spring-database.properties` e passaram
  a vir de variáveis de ambiente.
- **Pastas de arquivo**: o original lia `camel-props.properties` de um
  arquivo fora do projeto (`${env:APP_CAMEL}`); agora são propriedades
  `app.camel.file.input` / `app.camel.file.output`.
- **`UserVO` → `UserPayload` + `User`**: o VO mutável virou o payload
  REST (adaptador) e o record `User` (domínio).

## Licença

MIT — veja o arquivo `LICENSE`.
