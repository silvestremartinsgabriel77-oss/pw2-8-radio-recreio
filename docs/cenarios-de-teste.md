# Cenários de homologação da API

Execute com a API ligada e o banco `RadioRecreioDB` criado.

| ID | Cenário | Requisição / preparação | Resultado esperado |
|---|---|---|---|
| CT01 | Listagem inicial | `GET /api/musicas-recreio` | `200 OK`; lista vazia se não houver registros |
| CT02 | Cadastro válido | `POST` com título, artista, URL e duração `210` | `201 Created`; `totalVotos = 0`; `status = EM_VOTACAO` |
| CT03 | Duração no limite | `POST` com `duracaoSegundos = 300` | `201 Created` |
| CT04 | Duração acima do limite | `POST` com `duracaoSegundos = 301` | `400 Bad Request`; registro não criado |
| CT05 | Campo obrigatório ausente | `POST` sem `artista` | `400 Bad Request` com detalhe de validação |
| CT06 | Busca existente | `GET /api/musicas-recreio/{id}` de um cadastro válido | `200 OK` com os dados da música |
| CT07 | Busca inexistente | `GET /api/musicas-recreio/999999` | `404 Not Found` |
| CT08 | Edição durante votação | `PUT` enviando somente `titulo` | `200 OK`; título atualizado |
| CT09 | Voto abaixo da meta | Votar até totalizar 14 votos | `200 OK`; status continua `EM_VOTACAO` |
| CT10 | Aprovação automática | Enviar o 15º voto | `200 OK`; total `15`; status `APROVADA_TOCAR` |
| CT11 | Voto após aprovação | Enviar mais um voto na faixa aprovada | `409 Conflict`; contagem permanece `15` |
| CT12 | Edição após aprovação | `PUT` na faixa aprovada | `409 Conflict` |
| CT13 | Remoção | `DELETE` de um ID existente | `204 No Content` |
| CT14 | Remoção inexistente | `DELETE /api/musicas-recreio/999999` | `404 Not Found` |

## Observação sobre CT09 e CT10

Uma música recém-cadastrada começa com zero votos. Para validar a transição, registre 14 votos: o status deve continuar `EM_VOTACAO`. O voto seguinte é o 15º e deve alterar o status para `APROVADA_TOCAR` na mesma resposta.
