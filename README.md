# Concierge de Viagens

Aplicativo Android nativo para organizar uma viagem entre origem, destino, compromissos e sugestões de roteiro. O projeto inclui um app em Kotlin/Jetpack Compose, uma API ASP.NET Core e um banco PostgreSQL.

Este guia foi escrito para configurar e executar o projeto do zero em Windows, inclusive em um emulador Android Studio.

## O que o aplicativo faz

- Autentica com Google Credential Manager. A API valida o ID token do Google e cria a sessão própria do aplicativo.
- Permite criar ou editar viagens em quatro etapas: percurso, compromisso, duração e preferências.
- Gera e salva um roteiro diário, com sugestões demonstrativas de transporte, terminal e hospedagem.
- Exibe as viagens retornadas pela API, permite reorganizar o roteiro, editar ou excluir uma viagem e abrir o trajeto no Google Maps.
- Permite salvar preferências de orçamento, hospedagem, transporte e atividades.
- Usa a identidade visual Ocean Deep em Jetpack Compose. As fotos `hero_rio` e `thumb_city` são recursos de apresentação; os nomes, datas, dias e compromissos exibidos vêm dos dados reais da API.

O planejador não compra passagens, reserva hotéis nem consulta disponibilidade. As sugestões, distâncias e custos são demonstrativos.

## Estrutura do projeto

- `mobile/concierge-android`: aplicativo Android, telas Compose, navegação, armazenamento seguro da sessão e cliente Retrofit.
- `backend/Concierge.API`: API REST ASP.NET Core.
- `backend/Concierge.Application`: contratos e regras de geração do roteiro.
- `backend/Concierge.Domain`: entidades do domínio.
- `backend/Concierge.Infrastructure`: Entity Framework Core, PostgreSQL e validação do token Google.
- `backend/Concierge.Tests`: testes automatizados do backend.
- `infrastructure/`: Dockerfile da API e Docker Compose com PostgreSQL.
- `docs/`: documentação de arquitetura, API, autenticação e algoritmo.

## Requisitos

Instale antes de começar:

1. **Docker Desktop**, com o Docker Engine iniciado. O Compose compila e executa a API e o PostgreSQL.
2. **Android Studio** com Android SDK 35 e JDK 17. O Gradle Wrapper do projeto é usado para compilar o app.
3. Um emulador criado no Device Manager com uma imagem **Google Play**. O Google Play Services é necessário para o login com Credential Manager.
4. Uma conta e um projeto no **Google Cloud Console** para configurar OAuth. O app não oferece login de demonstração.

O Dockerfile usa .NET 7 SDK/runtime para compilar e executar a API dentro do container. Para executar os testes ou a API fora do Docker, instale também o .NET SDK 7.

## Inicialização rápida com Docker

1. Instale e abra o **Docker Desktop**. Aguarde até o Docker Engine indicar que está em execução.
2. No PowerShell, entre na pasta raiz deste repositório (`comet`) e crie o arquivo local de configuração:

   ```powershell
   Copy-Item .env.example .env
   ```

3. Edite o `.env` e configure `POSTGRES_PASSWORD`, a mesma senha em `ConnectionStrings__Default`, uma `JWT__SigningKey` aleatória com pelo menos 32 bytes e o `GOOGLE_CLIENT_ID` Web do OAuth. Use o mesmo Client ID Web no `local.properties` do Android. Os detalhes de OAuth estão na próxima seção.
4. Inicie o PostgreSQL e a API. O Compose compila a imagem da API e aplica as migrations automaticamente:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml up --build -d
   ```

5. Confira se os serviços estão ativos e abra o Swagger:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml ps
   ```

   A API fica em <http://localhost:8080/swagger>. Para acompanhar a inicialização:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml logs -f api
   ```

6. Para desligar os containers sem remover os dados do banco:

   ```powershell
   docker compose --env-file .env -f infrastructure/docker-compose.yml down
   ```

O volume do PostgreSQL é persistente; `down` mantém os dados. Não use `down -v` se quiser preservá-los. Para iniciar o app Android depois, siga [Configurar o Android para o emulador](#3-configurar-o-android-para-o-emulador).

## 1. Configurar as credenciais OAuth do Google

Configure a tela de consentimento OAuth no Google Cloud Console. Se ela estiver no modo de testes, adicione o endereço Google que será usado no emulador à lista de usuários de teste.

Crie estes dois clientes OAuth no mesmo projeto Google Cloud:

### Cliente Android

- Nome do pacote: `br.com.concierge.viagens`
- Certificado SHA-1: obtenha a impressão digital de debug executando o comando abaixo no diretório Android:

```powershell
cd frontend
.\gradlew.bat signingReport
```

Copie o valor `SHA1` da variante `debug` para o cliente Android no Google Cloud Console. Se futuramente usar outra chave de assinatura, cadastre também a SHA-1 correspondente.

### Cliente Web

Crie um cliente OAuth do tipo **Web application** e copie o seu **Client ID**. Esse é o identificador usado como audiência do ID token. O app não precisa de Client Secret.

Use o Client ID Web nos dois locais abaixo:

- No `.env`, como `GOOGLE_CLIENT_ID`, para que a API aceite tokens emitidos para esse cliente.
- No `local.properties` do Android, como `googleClientId`, para que o Credential Manager solicite o token para a mesma audiência.

Os dois valores precisam ser idênticos. Não coloque o Client Secret no aplicativo ou neste repositório.

## 2. Configurar ambiente e iniciar API e banco

Abra o PowerShell na pasta raiz do repositório (`concierge-viagens`) e crie o arquivo local de ambiente:

```powershell
Copy-Item .env.example .env
```

Edite o `.env` e substitua os valores de exemplo:

- `POSTGRES_PASSWORD`: defina uma senha local forte.
- `ConnectionStrings__Default`: use a mesma senha no parâmetro `Password=`. Mantenha `Host=postgres` quando a API estiver no Compose.
- `JWT__SigningKey`: substitua por uma chave aleatória com pelo menos 32 bytes. O backend encerra a inicialização se a chave continuar com o valor de exemplo ou for curta demais.
- `GOOGLE_CLIENT_ID`: cole o Client ID Web criado na etapa anterior.

Exemplo de formato, com valores ilustrativos que devem ser substituídos:

```dotenv
POSTGRES_DB=concierge
POSTGRES_USER=concierge
POSTGRES_PASSWORD=<senha-local-do-postgres>
ConnectionStrings__Default=Host=postgres;Port=5432;Database=concierge;Username=concierge;Password=<a-mesma-senha-local>
JWT__Issuer=Concierge.API
JWT__Audience=Concierge.Mobile
JWT__SigningKey=<chave-aleatoria-com-pelo-menos-32-bytes>
JWT__LifetimeMinutes=60
GOOGLE_CLIENT_ID=<client-id-web>.apps.googleusercontent.com
CORS_ORIGINS=http://localhost:3000
ASPNETCORE_ENVIRONMENT=Development
AUTO_MIGRATE=true
```

Não compartilhe nem faça commit do `.env`. O repositório já o exclui do Git.

Inicie os serviços a partir da raiz do repositório:

```powershell
docker compose --env-file .env -f infrastructure/docker-compose.yml up --build -d
```

Na primeira execução, o Docker baixa as imagens base e compila a API. O Compose inicia o PostgreSQL, espera o banco ficar saudável e então inicia a API. Com `AUTO_MIGRATE=true`, as migrations são aplicadas automaticamente.

Confirme que os dois containers estão ativos:

```powershell
docker compose --env-file .env -f infrastructure/docker-compose.yml ps
```

A API deve estar publicada na porta `8080`. Abra `http://localhost:8080/swagger` no navegador do computador para conferir o Swagger. Para acompanhar a inicialização da API:

```powershell
docker compose --env-file .env -f infrastructure/docker-compose.yml logs -f api
```

Para parar os containers sem apagar os dados do banco:

```powershell
docker compose --env-file .env -f infrastructure/docker-compose.yml down
```

O banco usa um volume Docker persistente; parar os containers não apaga as viagens. Evite `docker compose down -v` durante a avaliação, pois `-v` remove o volume e os dados salvos.

## 3. Configurar o Android para o emulador

Abra `mobile/concierge-android` no Android Studio e aguarde a sincronização inicial do Gradle. O arquivo `local.properties` fica nesse diretório, ao lado de `settings.gradle.kts`. Ele é local e não deve ser enviado ao Git.

Configure estes valores em `local.properties`:

```properties
sdk.dir=C:/Users/<seu-usuario>/AppData/Local/Android/Sdk
googleClientId=<client-id-web>.apps.googleusercontent.com
apiBaseUrl=http://10.0.2.2:8080/
```

Troque `<seu-usuario>` pelo usuário do Windows e use o mesmo Client ID Web definido em `.env`. Se o Android SDK estiver em outro local, ajuste `sdk.dir` para o caminho instalado na máquina.

`10.0.2.2` é o endereço especial que o **emulador** usa para acessar a máquina host. Não troque por `localhost`: dentro do emulador, `localhost` aponta para o próprio emulador. Para testar em um celular físico, configure `apiBaseUrl` com o endereço IPv4 local do computador, por exemplo `http://192.168.1.20:8080/`; celular e computador precisam estar na mesma rede e o firewall deve permitir a conexão.

Antes de abrir o app, confirme que:

- A API está ativa em `http://localhost:8080/swagger` no computador.
- O emulador está iniciado com uma imagem Google Play e possui conexão com a internet.
- A conta usada está autorizada na tela de consentimento OAuth, caso o aplicativo Google esteja em modo de testes.

Para testar a conexão pelo próprio emulador, abra o navegador dele e visite `http://10.0.2.2:8080/swagger`. A página deve responder antes de testar o login.

No Android Studio, selecione a configuração `app`, escolha o emulador e pressione **Run**. Também é possível compilar e instalar pelo PowerShell:

```powershell
cd mobile/concierge-android
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

O APK de debug é gerado em `mobile/concierge-android/app/build/outputs/apk/debug/app-debug.apk`.

O tráfego HTTP está habilitado somente na variante `debug`, para facilitar o desenvolvimento local. A variante `release` exige uma URL HTTPS configurada e não deve apontar para `10.0.2.2` em uma distribuição.

## 4. Roteiro de avaliação manual

Depois de iniciar o backend e o app:

1. Toque em **Continuar com Google** e selecione uma conta autorizada no OAuth. Após o login, o app busca o perfil e as viagens dessa conta.
2. Toque em **Planejar viagem**. Preencha as quatro etapas: cidade de origem e destino; nome, endereço, data e horário do compromisso; dias de permanência; orçamento, hospedagem, transporte e atividades.
3. Toque em **Gerar roteiro**. O app envia a viagem à API, solicita a geração do planejamento e abre o detalhe com os dados retornados pelo backend.
4. Volte à tela inicial. A viagem aparece no card principal; viagens adicionais aparecem em **Outras viagens**. O destino e as datas mostrados vêm da API, enquanto as fotos são apenas fundos visuais do design.
5. Abra a viagem para conferir compromissos, transporte, terminal, hospedagem e o roteiro dia a dia. Os dias podem ser selecionados nos chips horizontais.
6. Use **Editar** para alterar os dados, **Reorganizar** para solicitar nova geração do roteiro ou **Excluir** para confirmar a remoção.
7. Toque em **Ver trajeto no mapa** para abrir o app compatível com a intent de mapas.
8. Na tela inicial, abra **Perfil e preferências**, altere as preferências e salve. Os valores são persistidos pela API.

## 5. Compilação e testes

Para confirmar que o aplicativo Android compila:

```powershell
cd mobile/concierge-android
.\gradlew.bat assembleDebug
```

Para executar os testes automatizados do backend, com .NET SDK 7 instalado, volte à raiz do repositório:

```powershell
cd ..\..
dotnet test backend/Concierge.Tests
```

Para reconstruir e reiniciar a imagem da API após alterações no backend:

```powershell
docker compose --env-file .env -f infrastructure/docker-compose.yml up --build -d api
```

## Solução de problemas

### Login Google não conclui

- Confirme que `GOOGLE_CLIENT_ID` no `.env` e `googleClientId` no `local.properties` são o mesmo **Client ID Web**.
- Confira o nome de pacote `br.com.concierge.viagens` e a SHA-1 da variante `debug` no cliente Android OAuth.
- Se a tela de consentimento estiver em modo de testes, adicione a conta Google como usuário de teste.
- Confira os logs da API. Sem `GOOGLE_CLIENT_ID`, a autenticação fica desabilitada e a API rejeita o token.

### App informa que não consegue acessar a API

- No computador, verifique `http://localhost:8080/swagger`.
- No emulador, verifique `http://10.0.2.2:8080/swagger` e confirme `apiBaseUrl=http://10.0.2.2:8080/` no `local.properties`.
- Confira `docker compose ... ps` e os logs da API. Se a porta `8080` já estiver ocupada, libere-a antes de iniciar o Compose.
- Após editar `local.properties`, faça Gradle Sync e execute o app novamente.

### API não inicia

- Substitua os valores de exemplo no `.env`, especialmente `POSTGRES_PASSWORD`, a senha correspondente em `ConnectionStrings__Default` e `JWT__SigningKey`.
- O `Password=` da connection string precisa ser igual a `POSTGRES_PASSWORD`.
- Verifique os logs com `docker compose --env-file .env -f infrastructure/docker-compose.yml logs -f api`.

### Google Credential Manager não mostra contas

Use uma imagem de emulador **Google Play**, aguarde a inicialização completa do Play Services, conecte uma conta Google nas configurações do emulador e confira o acesso à internet.

## API e autenticação

A base da API é `http://localhost:8080/api` no computador. O app Android usa o endereço equivalente `http://10.0.2.2:8080/api` dentro do emulador. O Swagger fica em `/swagger` durante o ambiente Development.

O endpoint público `POST /api/auth/google` recebe o ID token do Credential Manager. A API valida assinatura, emissor, audiência e validade usando a biblioteca oficial Google.Apis.Auth, exige e-mail verificado e emite um JWT próprio. Os demais endpoints de perfil e viagens exigem esse JWT. Não existe autenticação de demonstração ou bypass.

Veja [docs/api-auth.md](docs/api-auth.md) para a tabela de rotas e os detalhes da validação.

## Observações de segurança e produção

- `.env` e `local.properties` são configurações locais e não devem ser commitados. Nunca armazene Client Secret ou chaves privadas no app Android.
- A sessão do app é persistida com criptografia AES/GCM usando Android Keystore; as preferências locais usam DataStore.
- HTTP é permitido apenas na variante Android `debug`. Em produção, use HTTPS, uma URL pública real, segredos gerenciados com segurança e política OAuth adequada.
- O backend está em .NET 7 por compatibilidade com o projeto atual. Antes de produção, atualize para uma versão LTS suportada e revise TLS, logs, gestão de segredos e monitoramento.
- As sugestões de transporte, terminal, hospedagem, preço e distância são demonstrativas. O aplicativo não realiza reservas nem confirma disponibilidade.
