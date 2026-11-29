# API REST — Gerenciamento de Chamados de Suporte Técnico

Evolução do **Trabalho 01**: a API, antes com dados em memória, agora usa **PostgreSQL +
Spring Data JPA** para persistência, oferece **CRUD completo** (incluindo `PUT` e `DELETE`) e
separa os contratos da API da entidade de banco por meio de **DTOs**.

Autor: Felipe Teixeira Cardoso - UFBA

---

## 1. Tecnologias

- **Java 21**
- **Spring Boot 3.4.1** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`)
- **Spring Data JPA / Hibernate**
- **PostgreSQL 18** (driver `org.postgresql:postgresql`)
- **Maven**
- **Jackson** (conversão Java ↔ JSON)
- **Tomcat embutido**

---

## 2. Pré-requisitos

- JDK 17 ou superior (testado com JDK 21).
- Maven 3.9+ (testado com Maven 3.10).
- **PostgreSQL** instalado e em execução (testado com PostgreSQL 18, porta 5432).

---

## 3. Configuração e execução (aplicação + banco)

### 3.1 Criar o banco no PostgreSQL

```bash
psql -U postgres -c "CREATE DATABASE chamados;"
```

> A tabela `chamados` é criada automaticamente pelo Hibernate
> (`spring.jpa.hibernate.ddl-auto=update`), não é preciso criá-la manualmente.

### 3.2 Configurar a conexão

Os dados de conexão ficam em `src/main/resources/application.properties` e podem ser
sobrescritos por variáveis de ambiente:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/chamados}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.jpa.hibernate.ddl-auto=update
```

Se a senha do seu usuário `postgres` for diferente, defina antes de executar:

```bash
# PowerShell
$env:DB_PASSWORD = "sua_senha"
```

### 3.3 Executar

```bash
mvn spring-boot:run
```

Ou gerar o `.jar` e executar:

```bash
mvn clean package
java -jar target/chamados-api-1.0.0.jar
```

A aplicação sobe em `http://localhost:8080`.

---

## 4. Estrutura do projeto

```
chamados-api
├── pom.xml
└── src/main
    ├── java/com/empresa/chamados
    │   ├── ChamadosApiApplication.java
    │   ├── config
    │   │   └── DataInitializer.java          # seed de 10 chamados (só se o banco estiver vazio)
    │   ├── controller
    │   │   └── ChamadoController.java        # endpoints REST (CRUD)
    │   ├── dto
    │   │   ├── ChamadoRequestDTO.java        # entrada (POST/PUT)
    │   │   ├── ChamadoResponseDTO.java       # saída (respostas)
    │   │   └── ResumoStatus.java             # DTO do resumo por status
    │   ├── model
    │   │   ├── Chamado.java                  # entidade JPA (@Entity)
    │   │   ├── Prioridade.java
    │   │   └── Status.java
    │   └── repository
    │       └── ChamadoRepository.java        # Spring Data JPA
    └── resources
        └── application.properties
```

---

## 5. Modelo de dados (entidade JPA)

A entidade `Chamado` é mapeada para a tabela `chamados`:

| Campo        | Tipo       | Valores possíveis                                |
|--------------|------------|--------------------------------------------------|
| `id`         | `Long`     | chave primária, gerada pelo banco (`IDENTITY`)    |
| `titulo`     | `String`   | descrição resumida                                |
| `solicitante`| `String`   | pessoa que abriu o chamado                        |
| `setor`      | `String`   | departamento de origem                            |
| `prioridade` | `enum`     | `BAIXA`, `MEDIA`, `ALTA` (armazenado como texto)  |
| `status`     | `enum`     | `ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO`             |

---

## 6. Endpoints

| Método | Endpoint                                | Descrição                                                     | Sucesso |
|--------|-----------------------------------------|---------------------------------------------------------------|---------|
| GET    | `/chamados`                             | Lista todos os chamados                                       | 200     |
| GET    | `/chamados/{id}`                        | Consulta por ID                                               | 200 / 404 |
| GET    | `/chamados/setor?nome=financeiro`       | Filtra por setor (case-insensitive)                           | 200     |
| GET    | `/chamados/prioridade?nivel=alta`       | Filtra por prioridade (case-insensitive)                      | 200     |
| GET    | `/chamados/busca?texto=impressora`      | Busca pelo título (case-insensitive)                          | 200     |
| GET    | `/chamados/criticos`                    | Chamados de prioridade `ALTA` ainda não resolvidos            | 200     |
| GET    | `/chamados/resumo`                      | Quantidades por status + total                                | 200     |
| POST   | `/chamados`                             | Cadastra um chamado                                           | **201** |
| PUT    | `/chamados/{id}`                        | Atualiza um chamado existente                                 | 200 / 404 |
| DELETE | `/chamados/{id}`                        | Exclui um chamado                                             | **204** / 404 |

Regras:

- Todas as consultas usam o `ChamadoRepository`.
- Filtros e buscas continuam **sem diferenciar maiúsculas de minúsculas**.
- `PUT` altera o registro existente (não cria outro).
- `DELETE` remove o registro do banco.
- IDs inexistentes em consulta, atualização e exclusão retornam **404**.
- Cadastro retorna **201 Created**.

---

## 7. Dados iniciais (10 chamados fictícios)

O `DataInitializer` insere os 10 chamados **apenas se a tabela estiver vazia**. Assim, os dados
sobrevivem ao reinício e não são duplicados.

| ID | Título                                  | Solicitante     | Setor          | Prioridade | Status        |
|----|-----------------------------------------|-----------------|----------------|------------|---------------|
| 1  | Computador não liga                     | João Silva      | TI             | ALTA       | ABERTO        |
| 2  | Impressora sem toner                    | Maria Souza     | Financeiro     | MEDIA      | ABERTO        |
| 3  | Rede wifi instável                      | Pedro Santos    | TI             | ALTA       | EM_ANDAMENTO  |
| 4  | Acesso bloqueado ao sistema             | Ana Lima        | RH             | ALTA       | ABERTO        |
| 5  | Atualização de software                 | Carlos Pereira  | Comercial      | BAIXA      | RESOLVIDO     |
| 6  | Troca de mouse com defeito              | Fernanda Costa  | Operações      | BAIXA      | RESOLVIDO     |
| 7  | Configuração de e-mail                  | Ricardo Alves   | Financeiro     | MEDIA      | EM_ANDAMENTO  |
| 8  | Impressora não imprime frente e verso   | Juliana Rocha   | Administrativo | MEDIA      | ABERTO        |
| 9  | Reset de senha do ERP                   | Marcos Oliveira | Vendas         | ALTA       | RESOLVIDO     |
| 10 | Instalação de impressora nova           | Beatriz Mendes  | RH             | BAIXA      | EM_ANDAMENTO  |

---

## 8. Testes e demonstração

Foram executadas requisições reais contra a API em execução, com o PostgreSQL. Abaixo estão as
evidências (request, código HTTP, resposta e explicação).

### Teste 1 — Listar todos os chamados

**Requisição:** `GET /chamados` → **HTTP 200**

```json
[
  { "id": 1,  "titulo": "Computador não liga",                   "solicitante": "João Silva",     "setor": "TI",            "prioridade": "ALTA",  "status": "ABERTO" },
  { "id": 2,  "titulo": "Impressora sem toner",                  "solicitante": "Maria Souza",    "setor": "Financeiro",    "prioridade": "MEDIA", "status": "ABERTO" },
  { "id": 3,  "titulo": "Rede wifi instável",                    "solicitante": "Pedro Santos",   "setor": "TI",            "prioridade": "ALTA",  "status": "EM_ANDAMENTO" },
  { "id": 4,  "titulo": "Acesso bloqueado ao sistema",           "solicitante": "Ana Lima",       "setor": "RH",            "prioridade": "ALTA",  "status": "ABERTO" },
  { "id": 5,  "titulo": "Atualização de software",               "solicitante": "Carlos Pereira", "setor": "Comercial",     "prioridade": "BAIXA", "status": "RESOLVIDO" },
  { "id": 6,  "titulo": "Troca de mouse com defeito",            "solicitante": "Fernanda Costa", "setor": "Operações",     "prioridade": "BAIXA", "status": "RESOLVIDO" },
  { "id": 7,  "titulo": "Configuração de e-mail",                "solicitante": "Ricardo Alves",  "setor": "Financeiro",    "prioridade": "MEDIA", "status": "EM_ANDAMENTO" },
  { "id": 8,  "titulo": "Impressora não imprime frente e verso", "solicitante": "Juliana Rocha",  "setor": "Administrativo","prioridade": "MEDIA", "status": "ABERTO" },
  { "id": 9,  "titulo": "Reset de senha do ERP",                 "solicitante": "Marcos Oliveira","setor": "Vendas",        "prioridade": "ALTA",  "status": "RESOLVIDO" },
  { "id": 10, "titulo": "Instalação de impressora nova",         "solicitante": "Beatriz Mendes", "setor": "RH",            "prioridade": "BAIXA", "status": "EM_ANDAMENTO" }
]
```
![teste1.png](images/teste1.png)


**Explicação:** retorna os 10 chamados gravados no PostgreSQL, em ordem de ID.

---

### Teste 2 — Consultar por ID

**Requisição:** `GET /chamados/1` → **HTTP 200**

```json
{ "id": 1, "titulo": "Computador não liga", "solicitante": "João Silva", "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" }
```
![teste2.png](images/teste2.png)

**Explicação:** consulta um único registro pelo ID usando `repository.findById`.

---

### Teste 3 — Filtrar por setor

**Requisição:** `GET /chamados/setor?nome=financeiro` → **HTTP 200**

```json
[
  { "id": 2, "titulo": "Impressora sem toner",   "solicitante": "Maria Souza",   "setor": "Financeiro", "prioridade": "MEDIA", "status": "ABERTO" },
  { "id": 7, "titulo": "Configuração de e-mail", "solicitante": "Ricardo Alves", "setor": "Financeiro", "prioridade": "MEDIA", "status": "EM_ANDAMENTO" }
]
```
![teste3.png](images/teste3.png)

**Explicação:** `findBySetorIgnoreCase` — `financeiro` (minúsculo) encontra `Financeiro`.

---

### Teste 4 — Filtrar por prioridade

**Requisição:** `GET /chamados/prioridade?nivel=alta` → **HTTP 200**

```json
[
  { "id": 1, "titulo": "Computador não liga",         "solicitante": "João Silva",     "setor": "TI",     "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 3, "titulo": "Rede wifi instável",          "solicitante": "Pedro Santos",   "setor": "TI",     "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 4, "titulo": "Acesso bloqueado ao sistema", "solicitante": "Ana Lima",       "setor": "RH",     "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 9, "titulo": "Reset de senha do ERP",       "solicitante": "Marcos Oliveira","setor": "Vendas", "prioridade": "ALTA", "status": "RESOLVIDO" }
]
```
![teste4.png](images/teste4.png)

**Explicação:** `findByPrioridade` com o enum convertido de `alta` → `ALTA`.

---

### Teste 5 — Buscar pelo título

**Requisição:** `GET /chamados/busca?texto=impressora` → **HTTP 200**

```json
[
  { "id": 2,  "titulo": "Impressora sem toner",                  "solicitante": "Maria Souza",   "setor": "Financeiro",     "prioridade": "MEDIA", "status": "ABERTO" },
  { "id": 8,  "titulo": "Impressora não imprime frente e verso", "solicitante": "Juliana Rocha", "setor": "Administrativo", "prioridade": "MEDIA", "status": "ABERTO" },
  { "id": 10, "titulo": "Instalação de impressora nova",         "solicitante": "Beatriz Mendes","setor": "RH",             "prioridade": "BAIXA", "status": "EM_ANDAMENTO" }
]
```
![teste5.png](images/teste5.png)

**Explicação:** `findByTituloContainingIgnoreCase` — busca parcial e case-insensitive.

---

### Teste 6 — Chamados críticos

**Requisição:** `GET /chamados/criticos` → **HTTP 200**

```json
[
  { "id": 1, "titulo": "Computador não liga",         "solicitante": "João Silva",  "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" },
  { "id": 3, "titulo": "Rede wifi instável",          "solicitante": "Pedro Santos", "setor": "TI", "prioridade": "ALTA", "status": "EM_ANDAMENTO" },
  { "id": 4, "titulo": "Acesso bloqueado ao sistema", "solicitante": "Ana Lima",     "setor": "RH", "prioridade": "ALTA", "status": "ABERTO" }
]
```
![teste6.png](images/teste6.png)

**Explicação:** `findByPrioridadeAndStatusNot(ALTA, RESOLVIDO)` — o chamado 9 (ALTA/resolvido) fica de fora.

---

### Teste 7 — Resumo por status

**Requisição:** `GET /chamados/resumo` → **HTTP 200**

```json
{ "abertos": 4, "emAndamento": 3, "resolvidos": 3, "total": 10 }
```
![teste7.png](images/teste7.png)

**Explicação:** contagens via `countByStatus` + `count()`.

---

### Teste 8 — Cadastrar um chamado (POST)

**Requisição:**
```http
POST /chamados
Content-Type: application/json
```
```json
{ "titulo": "Impressora do RH sem conexão", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "ALTA", "status": "ABERTO" }
```

**Resposta:** **HTTP 201 Created**
```json
{ "id": 11, "titulo": "Impressora do RH sem conexão", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "ALTA", "status": "ABERTO" }
```
![teste 8.png](images/teste%208.png)

**Explicação:** o `ChamadoRequestDTO` é convertido em entidade, salvo no banco (ID gerado) e devolvido como `ChamadoResponseDTO` com 201.

---

### Teste 9 — Atualizar um chamado (PUT)

**Requisição:**
```http
PUT /chamados/11
Content-Type: application/json
```
```json
{ "titulo": "Impressora do RH resolvida", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" }
```

**Resposta:** **HTTP 200 OK**
```json
{ "id": 11, "titulo": "Impressora do RH resolvida", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" }
```

![teste9.png](images/teste9.png)

**Explicação:** carrega o registro existente, altera os campos e salva — o mesmo ID, sem criar outro.

---

### Teste 10 — Conferir a atualização

**Requisição:** `GET /chamados/11` → **HTTP 200**

```json
{ "id": 11, "titulo": "Impressora do RH resolvida", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "MEDIA", "status": "RESOLVIDO" }
```

![teste10.png](images/teste10.png)

**Explicação:** confirma que a alteração foi persistida.

---

### Teste 11 — Excluir um chamado (DELETE)

**Requisição:** `DELETE /chamados/11` → **HTTP 204 No Content**

![teste11.png](images/teste11.png)

**Explicação:** `repository.deleteById` remove o registro; resposta sem corpo (204).

---

### Teste 12 — Consultar após a exclusão

**Requisição:** `GET /chamados/11` → **HTTP 404 Not Found**

```json
{ "erro": "Chamado 11 não encontrado." }
```

![teste12.png](images/teste12.png)

**Explicação:** o registro não existe mais.

---

### Teste 13 — PUT em ID inexistente

**Requisição:**
```http
PUT /chamados/999
Content-Type: application/json
```
```json
{ "titulo": "Teste inexistente", "solicitante": "Lucas Ferreira", "setor": "RH", "prioridade": "MEDIA", "status": "ABERTO" }
```

**Resposta:** **HTTP 404 Not Found**
```json
{ "erro": "Chamado 999 não encontrado." }
```

![teste13.png](images/teste13.png)

**Explicação:** atualização de ID inexistente retorna 404.

---

### Teste 14 — DELETE em ID inexistente

**Requisição:** `DELETE /chamados/999` → **HTTP 404**

```json
{ "erro": "Chamado 999 não encontrado." }
```

![teste14.png](images/teste14.png)

**Explicação:** exclusão de ID inexistente retorna 404.

---

### Teste 15 — Persistência após reiniciar a aplicação

1. Com a API no ar, foi cadastrado um chamado:

```http
POST /chamados
Content-Type: application/json
```
```json
{ "titulo": "Chamado persistente de teste", "solicitante": "Teste Persistencia", "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" }
```

**Resposta:** **HTTP 201 Created**
```json
{ "id": 12, "titulo": "Chamado persistente de teste", "solicitante": "Teste Persistencia", "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" }
```

![teste15-1.png](images/teste15-1.png)

2. A API foi **encerrada** e **reiniciada** (o PostgreSQL permaneceu no ar).
3. Após o reinício, a consulta retornou o mesmo chamado (**HTTP 200 OK**):

```http
GET /chamados/12
```
```json
{ "id": 12, "titulo": "Chamado persistente de teste", "solicitante": "Teste Persistencia", "setor": "TI", "prioridade": "ALTA", "status": "ABERTO" }
```

![teste15-2.png](images/teste15-2.png)

E o resumo após o reinício (**HTTP 200 OK**):

```http
GET /chamados/resumo
```
```json
{ "abertos": 5, "emAndamento": 3, "resolvidos": 3, "total": 11 }
```

![teste15-3.png](images/teste15-3.png)

**Explicação:** o total passou a 11 (10 iniciais + o chamado 12; o 11 havia sido excluído), e o
`DataInitializer` **não reinseriu** os 10 iniciais porque a tabela já não estava vazia. Isso prova
que os dados sobrevivem ao reinício.

---

## 9. Análise técnica

### 9.1 Quais alterações foram realizadas em relação ao Trabalho 01

- O armazenamento em `ArrayList` no Controller foi **removido** e substituído por persistência no
  PostgreSQL.
- `Chamado` passou de POJO para **entidade JPA** (`@Entity`, `@Table`, `@Id`,
  `@GeneratedValue`, `@Enumerated`).
- Foi criado o **`ChamadoRepository`** (`JpaRepository`).
- Foram criados **DTOs** de entrada (`ChamadoRequestDTO`) e saída (`ChamadoResponseDTO`).
- Foram adicionados os endpoints **`PUT /chamados/{id}`** e **`DELETE /chamados/{id}`**.
- O seed dos 10 chamados saiu do Controller e foi para o **`DataInitializer`** (executa só com
  banco vazio).
- O `pom.xml` recebeu `spring-boot-starter-data-jpa` e o driver `postgresql`.
- O `application.properties` recebeu a configuração de datasource e JPA.
- Os 8 endpoints do Trabalho 01 continuam funcionando com o **mesmo contrato JSON** (graças ao
  `ChamadoResponseDTO`).

### 9.2 Como o Spring Data JPA e o Repository substituíram o armazenamento em memória

No Trabalho 01, o Controller mantinha uma `List<Chamado>` e um `AtomicLong` para os IDs. Agora o
Controller depende de `ChamadoRepository`, uma interface que estende `JpaRepository<Chamado, Long>`.
O Spring Data JPA **gera a implementação em tempo de execução** (proxies) e fornece métodos prontos
como `findAll`, `findById`, `save`, `deleteById`, `existsById` e `count`.

Além disso, os filtros usam **query derivation**: métodos como `findBySetorIgnoreCase`,
`findByPrioridade`, `findByTituloContainingIgnoreCase` e
`findByPrioridadeAndStatusNot` viram consultas automaticamente, sem SQL manual.

### 9.3 Como funciona a persistência dos chamados no PostgreSQL

- O Hibernate (implementação da JPA usada pelo Spring Boot) mapeia a entidade `Chamado` para a
  tabela `chamados`.
- O `spring.jpa.hibernate.ddl-auto=update` cria/atualiza o schema automaticamente.
- O driver JDBC do PostgreSQL (`org.postgresql:postgresql`) é configurado pelo
  `spring.datasource.url/username/password`.
- Cada `save`/`delete` é traduzido em `INSERT`/`UPDATE`/`DELETE` e confirmado em transação no banco.
- Como os dados ficam no disco do PostgreSQL (e não no heap da JVM), eles permanecem após reiniciar
  a aplicação.

### 9.4 Qual é a diferença entre entidade JPA e DTO

- **Entidade JPA** (`Chamado`): classe mapeada para uma tabela, com anotações de persistência e
  ciclo de vida gerenciado pelo Hibernate. Representa o **estado no banco**.
- **DTO** (`ChamadoRequestDTO` / `ChamadoResponseDTO`): objetos simples usados **só na borda da
  API**, para transportar dados de entrada/saída. Não têm anotações de persistência e não são
  gerenciados pelo Hibernate.

Separar os dois evita expor o modelo de banco, controla quais campos entram/saem (o `id`, por
exemplo, não é aceito no `POST`) e mantém o contrato JSON estável mesmo que a entidade mude.

### 9.5 Como funcionam as operações de atualização e exclusão

- **`PUT /chamados/{id}`**: o Controller usa `repository.findById(id)`; se não existir, retorna 404.
  Se existir, copia os dados do `ChamadoRequestDTO` para a entidade e chama `repository.save`.
  Como a entidade já tem ID, o Hibernate faz `UPDATE` — **não cria um novo registro** — e responde
  200 com o `ChamadoResponseDTO`.
- **`DELETE /chamados/{id}`**: verifica `existsById(id)`; se não existir, retorna 404. Se existir,
  chama `deleteById(id)`, que gera um `DELETE` no banco, e responde **204 No Content**.

### 9.6 Como configurar e executar a aplicação e o banco de dados

1. Suba o PostgreSQL (serviço padrão na porta 5432).
2. Crie o banco: `psql -U postgres -c "CREATE DATABASE chamados;"`.
3. Ajuste as credenciais em `application.properties` ou via variáveis de ambiente
   `DB_URL`, `DB_USER` e `DB_PASSWORD`.
4. Execute `mvn spring-boot:run` (ou `mvn clean package` + `java -jar target/chamados-api-1.0.0.jar`).
5. A API estará em `http://localhost:8080`; na primeira execução, a tabela é criada e os 10
   chamados são inseridos. Nas execuções seguintes, os dados já existentes são preservados.
