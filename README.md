<div align="center">

# ✈️ Concierge de Viagens

**Planeje viagens com compromissos e receba um roteiro pronto, dia a dia.**

O usuário informa o percurso e os compromissos; o app organiza os horários livres, sugere terminal, transporte e hospedagem e monta as atividades de cada dia.

![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2026-3DDC84?logo=android&logoColor=white)
![.NET](https://img.shields.io/badge/ASP.NET%20Core-.NET%207-512BD4?logo=dotnet&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)

---

## 📌 Sobre o projeto

Quem viaja a trabalho ou para eventos costuma ter horários fixos (reuniões, provas, consultas) e precisa encaixar transporte, hospedagem e tempo livre ao redor deles. O **Concierge de Viagens** resolve isso em um só lugar:

- 🗓️ **Compromissos protegidos:** o planejador reserva uma margem de **45 minutos antes** e **30 minutos depois** de cada compromisso.
- 🧭 **Roteiro por dia:** as atividades são sugeridas nos blocos livres entre **09h e 20h**.
- 🚌 **Sugestões de terminal, transporte e hospedagem** conforme o orçamento e as preferências do usuário.
- 🔐 **Conta segura:** senha com hash e salt, login com JWT e token guardado de forma cifrada no celular.
- 👤 **Isolamento de dados:** cada usuário só enxerga as próprias viagens.

> ℹ️ **Importante:** as sugestões de transporte, terminal, hospedagem, preço e distância são **demonstrativas**. O app não compra passagens, não reserva hotéis e não consulta disponibilidade.

### O que existe nesta entrega

| Parte | O que é | Tecnologias |
|---|---|---|
| 📱 **App Android** | Login/cadastro, lista de viagens, criação e edição, detalhe do roteiro e perfil | Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit |
| ☕ **API REST** | Autenticação, CRUD de viagens e geração do roteiro | C#, ASP.NET Core (.NET 7), Entity Framework Core, JWT |
| 🗄️ **Banco de dados** | Persistência com migrations automáticas | PostgreSQL 16 |
| 🐳 **Infraestrutura** | API e banco sobem juntos com um comando | Docker, Docker Compose |

---

## 📱 App Android

### Telas

| Rota | Tela | O que faz |
|---|---|---|
| *(login)* | Login e cadastro | Entrar ou criar conta com nome, e-mail e senha |
| `home` | Início | Lista das viagens do usuário |
| `new` | Nova viagem | Origem, destino, datas, orçamento, preferências e compromissos |
| `edit` | Editar viagem | Altera os dados e reorganiza os compromissos |
| `detail` | Detalhe da viagem | Compromissos, terminais, transporte, hospedagem e atividades por dia |
| `profile` | Perfil | Dados do usuário e preferências (orçamento, hospedagem, transporte, atividades) |

### Destaques

- Arquitetura **MVVM**, com `ConciergeViewModel`, repositório Retrofit e navegação centralizada.
- Token **JWT** guardado com **AES/GCM** no **Android Keystore** (`SessionStore`).
- Abre o aplicativo de mapas para navegação até o destino (*intent* de rota).
- Tráfego **HTTP permitido apenas na variante `debug`**; em produção, use HTTPS.

### Como executar

Pré-requisitos: Android Studio com Android SDK 35 e JDK 17, e a API em execução.

1. Abra a pasta `frontend/` no Android Studio.
2. Crie o `frontend/local.properties` com os caminhos da sua máquina:

   ```properties
   sdk.dir=C:/Users/<seu-usuario>/AppData/Local/Android/Sdk
   apiBaseUrl=http://10.0.2.2:8080/
   ```

   `10.0.2.2` é o endereço da sua máquina visto pelo emulador. Em celular físico, use o IPv4 do computador (ex.: `http://192.168.1.20:8080/`), na mesma rede.
3. Execute a configuração `app` em um emulador, ou compile pelo terminal:

   ```powershell
   cd frontend
   .\gradlew.bat assembleDebug
   .\gradlew.bat installDebug
   ```

O APK de debug fica em `frontend/app/build/outputs/apk/debug/app-debug.apk`.

---

## ☕ API REST

API em **ASP.NET Core** com arquitetura em camadas e domínio independente de fornecedores externos:

```mermaid
flowchart LR
    A["App Android<br/>Compose + MVVM"] -- "JSON + JWT" --> API["Concierge.API<br/>controllers"]
    API --> APP["Concierge.Application<br/>casos de uso • IPlanner"]
    APP --> DOM["Concierge.Domain<br/>entidades"]
    APP --> INF["Concierge.Infrastructure<br/>EF Core"]
    INF --> PG[("PostgreSQL")]
    A -. "intent de navegação" .-> M["App de mapas"]
```

| Projeto | Função |
|---|---|
| `Concierge.API` | Controllers, autenticação JWT e Swagger |
| `Concierge.Application` | Contratos e o planejador (`Planner`, atrás da interface `IPlanner`) |
| `Concierge.Domain` | Entidades e regras de negócio |
| `Concierge.Infrastructure` | Entity Framework Core, PostgreSQL e migrations |
| `Concierge.Tests` | Testes automatizados |

### Endpoints

Base: `http://localhost:8080/api`

| Método | Rota | Acesso | Função |
|---|---|---|---|
| `POST` | `/auth/register` | Público | Cria a conta e devolve o JWT e o perfil |
| `POST` | `/auth/login` | Público | Valida e-mail e senha e devolve o JWT e o perfil |
| `GET` | `/auth/me` | JWT | Perfil do usuário autenticado |
| `PUT` | `/auth/preferences` | JWT | Atualiza as preferências |
| `GET` | `/trips` | JWT | Lista as viagens do próprio usuário |
| `POST` | `/trips` | JWT | Cria uma viagem |
| `GET` | `/trips/{id}` | JWT | Consulta uma viagem própria |
| `PUT` | `/trips/{id}` | JWT | Atualiza uma viagem própria |
| `DELETE` | `/trips/{id}` | JWT | Remove uma viagem própria |
| `POST` | `/trips/{id}/plan` | JWT | Gera e salva sugestões e roteiro |

Exemplo de `POST /api/auth/register`:

```json
{
  "name": "Pessoa Exemplo",
  "email": "pessoa@example.com",
  "password": "senha-com-pelo-menos-8"
}
```

As rotas protegidas recebem o token no cabeçalho:

```http
Authorization: Bearer <accessToken>
```

| Código | Quando |
|---|---|
| `400 Bad Request` | Dados inválidos |
| `401 Unauthorized` | E-mail ou senha incorretos, ou token ausente/expirado |
| `409 Conflict` | E-mail já cadastrado |

Regras de validação do cadastro: nome de 2 a 100 caracteres, e-mail válido e único (normalizado para minúsculas) e senha de 8 a 128 caracteres.

### Como o roteiro é gerado

1. Valida as datas e os compromissos (rejeita compromisso fora do período da viagem e compromissos sobrepostos).
2. Ordena os compromissos por data e horário e reserva as margens de 45 min antes e 30 min depois.
3. Sugere atividades nos blocos livres entre 09h e 20h, de acordo com as preferências.
4. Gera candidatos de terminal, hospedagem e ônibus, com valores derivados do orçamento quando informado.

Para usar dados reais (mapas, hospedagem, transporte ou IA), basta implementar outro adaptador para `IPlanner`, sem mexer nos controllers.

---

## 🗄️ Banco de dados

O PostgreSQL é criado pelo Docker e as tabelas são geradas pelas **migrations** do EF Core, aplicadas na inicialização da API quando `AUTO_MIGRATE=true`.

### Modelo relacional

```mermaid
erDiagram
    USER ||--o| USER_PREFERENCE : possui
    USER ||--o{ TRIP : "é dono de"
    TRIP ||--o{ COMMITMENT : contém
    TRIP ||--o{ TRANSPORTATION_OPTION : sugere
    TRIP ||--o{ TERMINAL : referencia
    TRIP ||--o{ ACCOMMODATION : sugere
    TRIP ||--o| ITINERARY : possui
    ITINERARY ||--o{ ITINERARY_DAY : agrupa
    ITINERARY_DAY ||--o{ ITINERARY_ACTIVITY : agenda

    USER {
        guid id PK
        string email UK
        string name
        string password_hash
        datetime created_at
    }
    TRIP {
        guid id PK
        guid user_id FK
        string origin_city
        string destination
        date arrival_date
        date return_date
        int stay_days
        decimal budget
        string accommodation_preference
        string transport_preference
        string activity_preferences
    }
    COMMITMENT {
        guid id PK
        guid trip_id FK
        string title
        string address
        datetimeoffset starts_at
        int duration_minutes
    }
```

---

## 🐳 Como executar a API e o banco

Pré-requisito: Docker Desktop com o Docker Engine iniciado.

1. Na raiz do repositório, crie o `.env` a partir do exemplo:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edite o `.env`:
   - defina `POSTGRES_PASSWORD` e repita a mesma senha em `ConnectionStrings__Default` (trecho `Password=`);
   - troque `JWT__SigningKey` por uma chave aleatória de **pelo menos 32 bytes**.
3. Suba os serviços:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml up --build -d
   ```

4. Acesse o Swagger em <http://localhost:8080/swagger>.

| Comando | Descrição |
|---|---|
| `docker compose --env-file .env -f infrastructure/docker-compose.yml ps` | Lista os containers |
| `docker compose --env-file .env -f infrastructure/docker-compose.yml logs -f api` | Acompanha os logs da API |
| `docker compose --env-file .env -f infrastructure/docker-compose.yml down` | Para os containers e **preserva** os dados |
| `docker compose --env-file .env -f infrastructure/docker-compose.yml down -v` | Para os containers e **apaga** os dados |

### Variáveis de ambiente

| Variável | Para que serve |
|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Banco de dados do PostgreSQL |
| `ConnectionStrings__Default` | String de conexão usada pela API |
| `JWT__Issuer`, `JWT__Audience` | Emissor e audiência do token |
| `JWT__SigningKey` | Chave de assinatura do JWT (mínimo 32 bytes) |
| `JWT__LifetimeMinutes` | Validade do token (60 minutos por padrão) |
| `CORS_ORIGINS` | Origens permitidas |
| `ASPNETCORE_ENVIRONMENT` | Ambiente (o Swagger aparece em `Development`) |
| `AUTO_MIGRATE` | Aplica as migrations ao iniciar a API |

---

## ✅ Testes

Com o .NET SDK 7 instalado:

```powershell
dotnet test backend/Concierge.Tests
```

| Suíte | O que verifica |
|---|---|
| `PlannerTests` | O roteiro mantém os compromissos e cria o plano diário; rejeita compromisso fora da viagem e compromissos sobrepostos |
| `TripIsolationTests` | O repositório nunca devolve a viagem de outro usuário |
| `ConciergeViewModelTest` (app) | Fluxo de criar a viagem, gerar o plano e publicar a viagem salva |

---

## 🔐 Segurança

- A senha original **nunca é salva**: o servidor usa o `PasswordHasher` do ASP.NET Core (hash com salt).
- JWT assinado com `JWT__SigningKey` e validade configurável.
- No Android, o token é cifrado com **AES/GCM** usando o **Android Keystore**.
- Todo acesso a viagens filtra pelo usuário do token **e** pelo identificador da viagem.
- Não faça commit do `.env` nem do `local.properties`.

---

## 📁 Estrutura da entrega

```text
comet/
├── backend/
│   ├── Concierge.API/                 # controllers, JWT, Program.cs
│   ├── Concierge.Application/         # contratos e Planner
│   ├── Concierge.Domain/              # entidades
│   ├── Concierge.Infrastructure/      # EF Core, migrations
│   ├── Concierge.Tests/               # testes do backend
│   └── Concierge.sln
├── frontend/                          # app Android (Gradle)
│   └── app/src/main/java/br/com/concierge/viagens/
│       ├── activities/                # MainActivity
│       ├── authentication/            # SessionStore (Keystore)
│       ├── components/                # componentes de UI
│       ├── models/                    # modelos da API
│       ├── navigation/                # rotas
│       ├── repositories/              # cliente Retrofit
│       ├── screens/                   # telas Compose
│       ├── services/                  # interface da API
│       ├── theme/                     # tema visual
│       ├── utils/                     # rota de mapas
│       └── viewmodels/                # ConciergeViewModel
├── infrastructure/
│   ├── Dockerfile                     # build e imagem da API
│   └── docker-compose.yml             # API + PostgreSQL
├── docs/
│   ├── api-auth.md                    # API e autenticação
│   └── architecture.md                # arquitetura
├── .env.example                       # modelo das variáveis de ambiente
└── README.md
```

---

## 🛠️ Tecnologias

| Área | Tecnologias |
|---|---|
| App Android | Kotlin, Jetpack Compose, Material 3, Navigation Compose 2.8, Retrofit 2.11 (Gson), Coroutines, Android Keystore (compileSdk 35, minSdk 26) |
| API | C#, ASP.NET Core (.NET 7), JWT Bearer, Swagger (Swashbuckle) |
| Persistência | Entity Framework Core 7, Npgsql, PostgreSQL 16 |
| Infraestrutura | Docker, Docker Compose |
| Testes | Testes de unidade do backend e do ViewModel |

---

## ⚠️ Limitações conhecidas

- Não há integração com APIs oficiais de transporte, mapas, Places ou hospedagem, então distâncias, custos e locais são simulados.
- Contas antigas (criadas antes do login por senha) ficam sem senha e não conseguem entrar; a recuperação administrativa ainda não existe. Use outro e-mail para criar uma conta nova.

## 🔮 Próximos passos

- Integrar provedores reais de mapas, hospedagem e transporte por meio de novos adaptadores de `IPlanner`.
- Atualizar o .NET para a versão LTS atual.
- Usar HTTPS em produção, gestão de segredos e observabilidade.
- Criar um fluxo administrativo de recuperação de contas.
