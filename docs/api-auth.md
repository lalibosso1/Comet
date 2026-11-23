# API e autenticação

Base `/api`; Swagger em `/swagger` durante Development.

| Método | Rota | Acesso | Função |
|---|---|---|---|
| POST | `/auth/google` | Público | Recebe `{ "idToken": "..." }`, valida token Google e devolve JWT próprio e perfil |
| GET | `/auth/me` | JWT | Perfil do usuário autenticado |
| PUT | `/auth/preferences` | JWT | Atualiza preferências |
| GET/POST | `/trips` | JWT | Lista somente viagens próprias / cria viagem |
| GET/PUT/DELETE | `/trips/{id}` | JWT | Consulta, atualiza ou remove viagem própria |
| POST | `/trips/{id}/plan` | JWT | Gera e persiste sugestões e roteiro |

Erros têm `error` em JSON e um `traceId` nos erros inesperados. `400` valida entrada, `401` autenticação inválida, `404` recurso inexistente ou não pertencente ao usuário. EF Core parametriza consultas.

## Google OAuth

No Google Cloud Console, configure OAuth consent screen e crie clientes Android com package name/SHA-1 para cada assinatura, além de um cliente Web. Use o **Web Client ID** no `GOOGLE_CLIENT_ID` da API e no `googleClientId` do Credential Manager; ele corresponde à audiência do ID token. O app nunca recebe client secret. A API valida assinatura/issuer/audiência/expiração do ID token via biblioteca Google oficial e exige email verificado. O JWT da API contém somente subject interno, email e nome; é assinado com chave configurada por ambiente e validado em cada endpoint protegido. Não existe autenticação de demonstração.
