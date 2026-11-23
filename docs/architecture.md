# Arquitetura

```mermaid
flowchart LR
  App[Android Compose MVVM] -->|Google ID token / JWT HTTPS| API[ASP.NET Core REST]
  API --> AppLayer[Application: casos de uso e IPlanner]
  AppLayer --> Domain[Domain: entidades e regras]
  AppLayer --> Infra[Infrastructure: EF Core e adapters]
  Infra --> PG[(PostgreSQL)]
  Infra --> Google[Google token verification]
  App --> Maps[Google Maps app: intent de navegação]
```

O domínio e o algoritmo permanecem independentes dos fornecedores externos. A API usa o identificador subject do Google como identidade estável e emite JWT próprio. Todos os acessos a viagens filtram simultaneamente por `UserId` e identificador da viagem.

```mermaid
erDiagram
 USER ||--o| USER_PREFERENCE : has
 USER ||--o{ TRIP : owns
 TRIP ||--o{ COMMITMENT : contains
 TRIP ||--o{ TRANSPORTATION_OPTION : suggests
 TRIP ||--o{ TERMINAL : references
 TRIP ||--o{ ACCOMMODATION : suggests
 TRIP ||--o| ITINERARY : has
 ITINERARY ||--o{ ITINERARY_DAY : groups
 ITINERARY_DAY ||--o{ ITINERARY_ACTIVITY : schedules
```

## Planejamento

O serviço de regras valida datas e compromissos, ordena compromissos por data e horário, reserva margens de 45 minutos antes e 30 minutos após cada evento e sugere blocos livres entre 09h e 20h. Gera candidatos demonstrativos de terminal, hospedagem e ônibus com valores derivados do orçamento quando informado. O resultado sempre sinaliza que são estimativas, não disponibilidade ou reserva. `IPlanner` pode ser substituído/adaptado para provedores de mapas, Places, hospedagem, transporte e IA sem acoplar controladores.

## Limitações conhecidas

Não há APIs oficiais de ClickBus nem credenciais de Maps/Places/hotéis. Distâncias, custos e locais mockados precisam ser substituídos por adapters reais antes de orientar viagens em produção. O OAuth Android exige configurar o OAuth client correto. Em produção, atualizar o target do .NET para LTS atual, TLS, gestão de segredo e observabilidade.
