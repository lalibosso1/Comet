# Concierge de Viagens

Aplicativo Android em Kotlin/Jetpack Compose, API ASP.NET Core e banco PostgreSQL para planejar viagens com compromissos e sugestões de roteiro.

O usuário cria uma conta com nome, e-mail e senha. A API guarda a senha somente como hash com salt, emite um JWT e exige esse token nas operações autenticadas. O app protege o token local com Android Keystore.

As sugestões de transporte, terminal, hospedagem, distâncias e custos são demonstrativas; o app não compra passagens, reserva hotéis nem consulta disponibilidade.

## Estrutura

- `frontend/`: app Android, telas Compose, navegação e cliente Retrofit.
- `backend/Concierge.API`: API REST, cadastro/login e emissão/validação de JWT.
- `backend/Concierge.Application` e `Concierge.Domain`: contratos e regras de negócio.
- `backend/Concierge.Infrastructure`: Entity Framework Core e PostgreSQL.
- `backend/Concierge.Tests`: testes automatizados do backend.
- `infrastructure/`: Dockerfile e Docker Compose da API e do PostgreSQL.
- `docs/`: documentação de arquitetura e API.

## Requisitos

- Docker Desktop com o Docker Engine iniciado.
- Android Studio com Android SDK 35 e JDK 17 para executar o app.
- .NET SDK 7 apenas para compilar ou executar a API fora do Docker.

## Iniciar API e banco com Docker

1. Abra o Docker Desktop e aguarde o Docker Engine ficar ativo.
2. Abra o PowerShell na raiz do repositório e crie o `.env` local:

   ```powershell
   Copy-Item .env.example .env
   ```

3. Edite o `.env`: defina uma senha para `POSTGRES_PASSWORD` e replique-a em `ConnectionStrings__Default`, no trecho `Password=`. Troque também `JWT__SigningKey` por uma chave aleatória com pelo menos 32 bytes. Não é necessário configurar OAuth.
4. Inicie os serviços:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml up --build -d
   ```

   Na primeira execução, o Docker baixa as imagens e compila a API. Com `AUTO_MIGRATE=true`, as migrations são aplicadas quando a API inicia.

5. Confira os containers e abra o Swagger:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml ps
   ```

   A API fica em <http://localhost:8080/swagger>. Para acompanhar os logs: `docker compose --env-file .env -f infrastructure/docker-compose.yml logs -f api`.

6. Para parar os containers sem apagar os dados:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml down
   ```

O banco usa um volume persistente. `down` preserva os dados; `down -v` os apaga.

## Executar o app Android

Abra `frontend/` no Android Studio e configure `frontend/local.properties` com os caminhos locais:

```properties
sdk.dir=C:/Users/<seu-usuario>/AppData/Local/Android/Sdk
apiBaseUrl=http://10.0.2.2:8080/
```

`10.0.2.2` permite ao emulador acessar a máquina host; em um celular físico, use o IPv4 local do computador, por exemplo `http://192.168.1.20:8080/`. O computador e o celular precisam estar na mesma rede.

Com a API ativa, selecione um emulador e execute a configuração `app` no Android Studio. Pelo PowerShell também é possível compilar e instalar:

```powershell
cd frontend
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

O APK de debug fica em `frontend/app/build/outputs/apk/debug/app-debug.apk`.

## Fluxo para avaliar

1. Na tela de login, toque em **Criar nova conta** e informe nome, e-mail e senha. A senha precisa ter pelo menos 8 caracteres.
2. O cadastro entra no app e guarda o JWT no Android Keystore. Em acessos seguintes, use o mesmo e-mail e senha.
3. Toque em **Planejar viagem** e informe percurso, compromisso, duração e preferências.
4. Gere o roteiro e confira os compromissos, sugestões de terminal/transporte/hospedagem e atividades por dia.
5. Edite, reorganize ou exclua a viagem. As chamadas autenticadas enviam o token como `Authorization: Bearer <token>`.

## Compilar e testes

```powershell
cd frontend
.\gradlew.bat assembleDebug
```

Com o .NET SDK 7 instalado:

```powershell
dotnet test backend/Concierge.Tests
```

## Notas sobre contas existentes

A migration remove os identificadores Google antigos e preserva os registros e viagens. Contas antigas ficam sem senha e não podem usar o novo login; o cadastro não permite reivindicar automaticamente um e-mail já associado a esses registros. Use outro e-mail para criar uma conta de avaliação. A recuperação dessas contas exige um fluxo administrativo que ainda não está implementado.

## Segurança

- Não compartilhe nem faça commit do `.env` ou `local.properties`.
- A senha original não é persistida; o servidor usa `PasswordHasher` do ASP.NET Core.
- O JWT tem validade configurável em `JWT__LifetimeMinutes` (60 minutos por padrão) e é assinado com `JWT__SigningKey`.
- O Android armazena o token cifrado com AES/GCM usando Android Keystore.
- HTTP é permitido apenas na variante Android `debug`; use HTTPS em produção.
- As sugestões de transporte, terminal, hospedagem, preço e distância são demonstrativas.

Consulte [docs/api-auth.md](docs/api-auth.md) e [docs/architecture.md](docs/architecture.md).