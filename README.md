# Music Stream API

API REST de streaming de música desenvolvida com **Java 17** e **Spring Boot 3**. Cobre catálogo (artistas, álbuns e faixas), playlists, planos de assinatura (FREE e PREMIUM), histórico de reprodução e busca, com autenticação **JWT** e controle de acesso por perfil.

## Tecnologias

- Java 17, Spring Boot 3.3, Maven
- Spring Web, Spring Data JPA (Hibernate), Bean Validation
- Spring Security com JWT (jjwt) e BCrypt
- MySQL 8
- Swagger / OpenAPI (springdoc)
- JUnit 5, Mockito e AssertJ
- Docker e Docker Compose

## Como executar

### Com Docker (recomendado)

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080` e o MySQL em `localhost:3306`.

### Localmente

Requisitos: JDK 17, Maven e um MySQL em execução (usuário `root`, senha `root`, ou ajuste as variáveis abaixo).

```bash
mvn spring-boot:run
```

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/musicstream?...` | URL do banco |
| `DB_USER` / `DB_PASSWORD` | `root` / `root` | Credenciais do banco |
| `JWT_SECRET` | chave de desenvolvimento | Segredo do JWT (mínimo 32 bytes). **Troque em produção** |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@musicstream.com` / `Admin@12345` | Administrador criado na primeira execução |

Na primeira execução também é criado um catálogo de exemplo (1 artista, 1 álbum, 2 faixas, uma delas exclusiva para PREMIUM).

## Documentação interativa

Swagger UI: `http://localhost:8080/swagger-ui.html`. Use o botão **Authorize** com o token obtido no login.

## Regras de negócio

- Novos usuários começam no plano **FREE** com perfil **USER**.
- Plano **FREE**: até **3 playlists** e sem acesso a faixas marcadas como exclusivas (`premiumOnly`).
- Plano **PREMIUM**: playlists ilimitadas e acesso a todas as faixas.
- Cada reprodução bem-sucedida é registrada no histórico do usuário.
- Cada usuário só acessa e altera as próprias playlists.
- Criação de artistas, álbuns e faixas é restrita ao perfil **ADMIN**.
- A troca de plano (`PATCH /api/me/plan`) é simulada, sem cobrança real.

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/register` | Público | Cadastro de usuário |
| POST | `/api/auth/login` | Público | Login, retorna o JWT |
| GET | `/api/artists`, `/api/artists/{id}` | Público | Listar e consultar artistas |
| POST | `/api/artists` | ADMIN | Criar artista |
| GET | `/api/albums?artistId=` | Público | Listar álbuns (filtro opcional) |
| POST | `/api/albums` | ADMIN | Criar álbum |
| GET | `/api/tracks?q=&page=&size=` | Público | Buscar faixas por título, álbum ou artista |
| GET | `/api/tracks/{id}` | Público | Consultar faixa |
| POST | `/api/tracks` | ADMIN | Criar faixa |
| POST | `/api/tracks/{id}/play` | Autenticado | Reproduzir faixa e registrar histórico |
| GET | `/api/playlists` | Autenticado | Minhas playlists |
| POST | `/api/playlists` | Autenticado | Criar playlist |
| POST | `/api/playlists/{id}/tracks/{trackId}` | Autenticado | Adicionar faixa |
| DELETE | `/api/playlists/{id}/tracks/{trackId}` | Autenticado | Remover faixa |
| DELETE | `/api/playlists/{id}` | Autenticado | Excluir playlist |
| GET | `/api/me` | Autenticado | Meu perfil |
| PATCH | `/api/me/plan` | Autenticado | Alterar plano (simulado) |
| GET | `/api/me/history` | Autenticado | Meu histórico de reprodução |

## Exemplos

```bash
# cadastro e login
curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Ana","email":"ana@teste.com","password":"senha1234"}'

TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ana@teste.com","password":"senha1234"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

# buscar e reproduzir
curl "localhost:8080/api/tracks?q=faixa"
curl -X POST localhost:8080/api/tracks/1/play -H "Authorization: Bearer $TOKEN"

# faixa exclusiva (retorna 403 no plano FREE)
curl -X POST localhost:8080/api/tracks/2/play -H "Authorization: Bearer $TOKEN"

# upgrade simulado para PREMIUM
curl -X PATCH localhost:8080/api/me/plan -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d '{"plan":"PREMIUM"}'
```

## Testes

```bash
mvn test
```

Os testes unitários cobrem as regras de plano (reprodução de faixas exclusivas e limite de playlists).

## Estrutura

```
src/main/java/com/gabriel/musicstream
├── config       # OpenAPI e carga inicial de dados
├── controller   # Endpoints REST
├── domain       # Entidades JPA e enums
├── dto          # Records de entrada/saída e mapeamento
├── exception    # Exceções e tratamento global de erros
├── repository   # Spring Data JPA
├── security     # JWT, filtro e configuração do Spring Security
└── service      # Regras de negócio
```

## Próximos passos

- Testes de integração com Testcontainers
- Migrations com Flyway no lugar de `ddl-auto: update`
- Refresh token e paginação nas demais listagens
