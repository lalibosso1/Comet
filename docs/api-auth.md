# API e autenticação

Base `/api`; Swagger em `/swagger` no ambiente Development.

| Método | Rota | Acesso | Função |
|---|---|---|---|
| POST | `/auth/register` | Público | Cria conta com nome, e-mail e senha; devolve JWT e perfil |
| POST | `/auth/login` | Público | Valida e-mail e senha; devolve JWT e perfil |
| GET | `/auth/me` | JWT | Perfil do usuário autenticado |
| PUT | `/auth/preferences` | JWT | Atualiza preferências |
| GET/POST | `/trips` | JWT | Lista somente viagens próprias / cria viagem |
| GET/PUT/DELETE | `/trips/{id}` | JWT | Consulta, atualiza ou remove viagem própria |
| POST | `/trips/{id}/plan` | JWT | Gera e persiste sugestões e roteiro |

## Cadastro

`POST /api/auth/register` recebe:

```json
{
  "name": "Pessoa Exemplo",
  "email": "pessoa@example.com",
  "password": "senha-com-pelo-menos-8"
}
```

O nome precisa ter entre 2 e 100 caracteres; o e-mail deve ser válido e único; a senha deve ter entre 8 e 128 caracteres. O servidor normaliza o e-mail para minúsculas. A senha é processada pelo `PasswordHasher<User>` do ASP.NET Core, que gera hash com salt. O valor original nunca é salvo.

## Login e uso do token

`POST /api/auth/login` recebe `{ "email": "pessoa@example.com", "password": "..." }`. Cadastro e login devolvem `accessToken` e `user`. O app salva o token de forma criptografada com Android Keystore e o envia nas rotas protegidas:

```http
Authorization: Bearer <accessToken>
```

O JWT é assinado com `JWT__SigningKey`, tem emissor/audiência configuráveis e expira conforme `JWT__LifetimeMinutes` (60 minutos por padrão). A chave precisa ter pelo menos 32 bytes.

E-mail ou senha incorretos retornam `401`; tentativa de cadastrar um e-mail já utilizado retorna `409`; dados inválidos retornam `400`. Erros inesperados incluem `traceId`. Viagens são sempre filtradas pelo usuário identificado no JWT.

## Observação sobre contas existentes

A migration remove os identificadores Google antigos e adiciona `PasswordHash` como nulo para preservar os registros e viagens existentes. Essas contas antigas não possuem senha e não conseguem entrar pelo novo fluxo; é necessário usar um e-mail ainda não cadastrado ou fazer uma recuperação administrativa da conta antes da avaliação.