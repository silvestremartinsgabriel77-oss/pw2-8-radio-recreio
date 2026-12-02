Gabriel Silvestre Martins e Enzo Arantes Duarte
============================================================

# Trabalho Final de Programação Web II — Rádio Recreio

API REST para cadastrar sugestões de músicas para o intervalo escolar e permitir que a comunidade vote nas faixas. Uma música é aprovada automaticamente quando alcança 15 votos, desde que respeite o limite de duração de cinco minutos.

## Integrantes

- Gabriel Silvestre Martins
- Enzo Arantes Duarte

## Tecnologias

- Java 17
- Spring Boot 3.5.16
- Spring Web (API REST)
- Spring Data JPA / Hibernate
- Microsoft SQL Server e driver JDBC
- Bean Validation
- Lombok
- Maven
- JUnit 5 e Mockito para testes

## Regras de negócio

1. Uma música deve ter título, artista, link de plataforma e duração informados.
2. A duração permitida é de 1 a 300 segundos (cinco minutos). Valores acima de 300 segundos são recusados com HTTP 400.
3. Ao cadastrar, `totalVotos` começa em `0` e `status` começa em `EM_VOTACAO`, independentemente do que o cliente envie: esses campos não fazem parte do corpo de cadastro.
4. Cada chamada ao endpoint de votação soma exatamente um voto.
5. Ao atingir 15 votos, o status muda automaticamente para `APROVADA_TOCAR`.
6. Músicas aprovadas não podem receber novos votos nem ser editadas.
7. O endpoint `DELETE` permite remover uma sugestão inadequada.

Status previstos no modelo: `EM_VOTACAO`, `APROVADA_TOCAR` e `REJEITADA`. O roteiro oficial não define uma rota de rejeição; por isso, esta versão não inventa um endpoint adicional.

## Estrutura do projeto

```text
radio-recreio/
├── database/
│   └── criar-banco.sql
├── postman/
│   └── Radio-Recreio.postman_collection.json
├── src/
│   ├── main/
│   │   ├── java/com/etec/radiorecreio/
│   │   │   ├── controller/
│   │   │   ├── domain/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── RadioRecreioApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── schema.sql
│   └── test/java/com/etec/radiorecreio/service/
├── .env.example
├── .gitignore
├── compose.yaml
└── pom.xml
```

## Como executar

### 1. Pré-requisitos

- JDK 17 ou superior.
- Apache Maven 3.6.3 ou superior.
- SQL Server 2022 (local ou via Docker).
- Postman ou Insomnia para testar as requisições.

### 2. Configurar o banco de dados

Na pasta do projeto, faça uma cópia de `.env.example` com o nome `.env` e edite a senha. O `.env` é local e está no `.gitignore`; não envie sua senha ao GitHub.

No PowerShell:

```powershell
Copy-Item .env.example .env
```

Para iniciar o SQL Server em Docker:

```powershell
docker compose up -d sqlserver
```

Depois, conecte ao servidor `localhost,1433` pelo SQL Server Management Studio usando o usuário `sa` e a senha definida em `.env`. Execute uma vez o script `database/criar-banco.sql` para criar o banco `RadioRecreioDB`.

Se você já possui uma instância local do SQL Server, pode ignorar o Docker, criar o banco `RadioRecreioDB` pelo SSMS e ajustar `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no arquivo `.env`.

Na primeira inicialização, o Spring executa `src/main/resources/schema.sql` para criar a tabela. O Hibernate usa `ddl-auto=validate`: ele confere o mapeamento e não cria nem altera a estrutura da tabela automaticamente.

### 3. Iniciar a API

Na pasta que contém `pom.xml`:

```powershell
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

Para executar os testes:

```powershell
mvn test
```

Para gerar o pacote executável:

```powershell
mvn clean package
```

## Endpoints

Base URL: `http://localhost:8080/api/musicas-recreio`

| Método | Rota | Descrição | Resposta esperada |
|---|---|---|---|
| GET | `/api/musicas-recreio` | Lista todas as músicas | 200 OK |
| GET | `/api/musicas-recreio/{id}` | Busca uma música | 200 OK ou 404 Not Found |
| POST | `/api/musicas-recreio` | Cadastra uma sugestão | 201 Created ou 400 Bad Request |
| PUT | `/api/musicas-recreio/{id}` | Atualiza título e/ou link antes da aprovação | 200 OK, 404 ou 409 Conflict |
| DELETE | `/api/musicas-recreio/{id}` | Remove uma sugestão | 204 No Content ou 404 Not Found |
| POST | `/api/musicas-recreio/{id}/votar` | Registra um voto | 200 OK, 404 ou 409 Conflict |

### Exemplo — cadastrar música

`POST /api/musicas-recreio`

```json
{
  "titulo": "O Sol",
  "artista": "Vitor Kley",
  "linkPlataforma": "https://open.spotify.com/",
  "duracaoSegundos": 210
}
```

O retorno conterá `id`, `totalVotos: 0` e `status: "EM_VOTACAO"`.

### Exemplo — atualizar somente o título

`PUT /api/musicas-recreio/1`

```json
{
  "titulo": "O Sol - título corrigido"
}
```

Também é possível enviar somente `linkPlataforma` ou os dois campos. A música precisa continuar em votação.

### Exemplo — votar

`POST /api/musicas-recreio/1/votar`

Não é necessário enviar corpo JSON. Cada chamada válida registra um voto. No 15º voto, a resposta passa a apresentar `status: "APROVADA_TOCAR"`.

## Códigos de erro

Os erros da API são retornados em JSON com data/hora, código HTTP, mensagem, rota e detalhes de validação quando existirem.

- `400 Bad Request`: campos obrigatórios ausentes, link inválido, duração fora do limite ou JSON incorreto.
- `404 Not Found`: ID de música inexistente.
- `409 Conflict`: tentativa de votar ou editar uma música que já não está em votação, ou violação de uma restrição do banco.

## Testes no Postman

A matriz completa de homologação (cenários positivos e negativos) está em `docs/cenarios-de-teste.md`.

Importe `postman/Radio-Recreio.postman_collection.json` no Postman. A coleção contém exemplos de listagem, cadastro, consulta, atualização, voto, remoção e validação de uma música com 301 segundos. O ID retornado pelo cadastro é guardado automaticamente na variável `musicaId` da coleção.

Para verificar a regra de aprovação, cadastre uma música e envie 15 vezes a requisição **Votar na música**. Depois da 15ª chamada, consulte o registro e confira o status `APROVADA_TOCAR`. Uma música aprovada não deve aceitar o 16º voto.

## Organização da entrega no GitHub

O repositório oficial é `Eliane-Marion/pw2-8-radio-recreio`. Depois de fazer o fork para a conta de um integrante e clonar esse fork, entre na pasta clonada e crie primeiro a branch exigida pela professora. Depois, extraia os arquivos deste pacote diretamente nessa raiz (a mesma pasta que contém `.git`):

```bash
git checkout -b enzo-gabriel
git branch
```

Confirme que aparece `* enzo-gabriel`. Depois, registre o projeto em commits. Uma divisão possível para manter o histórico organizado:

```bash
git add pom.xml .gitignore .env.example compose.yaml database src/main/resources src/main/java/com/etec/radiorecreio/RadioRecreioApplication.java
git commit -m "chore: configurar projeto Spring Boot e SQL Server"

git add src/main/java/com/etec/radiorecreio/domain src/main/java/com/etec/radiorecreio/repository
git commit -m "feat: criar entidade e repositório de músicas"

git add src/main/java/com/etec/radiorecreio/service src/main/java/com/etec/radiorecreio/controller src/main/java/com/etec/radiorecreio/dto
git commit -m "feat: implementar endpoints e votação da rádio"

git add src/main/java/com/etec/radiorecreio/exception src/test postman README.md
git commit -m "test: adicionar validações, tratamento de erros e testes"

git push -u origin enzo-gabriel
```

No último dia, abra um Pull Request da branch `enzo-gabriel` do fork para a branch principal do repositório oficial. Não envie o arquivo `.env`.

---

## Referência do enunciado

Projeto 8 — Playlist e Votação da Rádio do Recreio. Entidade `MusicaRecreio`; limite de cinco minutos; votação pública; aprovação automática ao atingir 15 votos. Implementação baseada no README do repositório oficial.
