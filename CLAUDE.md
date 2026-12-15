# Rick & Morty Explorer

Desafio técnico para vaga de Desenvolvedor Android Sênior. Enunciado: lista, detalhe e favoritos de
personagens usando https://rickandmortyapi.com (REST, sem autenticação). Plano completo em `PLAN.md`.

## Stack
Kotlin, Jetpack Compose (Material 3), MVVM com UDF (`UiState` em `StateFlow`), Hilt, Retrofit + OkHttp +
kotlinx.serialization, Coroutines + Flow, Coil, Room, Navigation Compose.
`applicationId` com.renderson.rickmorty, minSdk 26, compileSdk/targetSdk 35, JDK 17.
Versões em `gradle/libs.versions.toml`.

## Arquitetura (um módulo `:app`, separado por pacotes)
```
com.renderson.rickmorty
├── core/          network, database, di, ui/theme, common (Result, erros)
├── data/          remote (api, dto), local (dao, entity), mapper, repository impl
├── domain/        model, repository (interfaces), usecase
└── presentation/  navigation, list/, detail/, favorites/
```
Regra de dependência: presentation → domain ← data. `domain` é Kotlin puro (sem Android).
ViewModels expõem `StateFlow<UiState>`; telas Compose são stateless e recebem estado e callbacks.

## Convenções
- Commits pequenos, um por etapa do `PLAN.md`, em Conventional Commits (feat, fix, refactor, test, build, docs, chore).
- **NÃO adicionar `Co-Authored-By` nem qualquer atribuição ao Claude nos commits.**
- Autor local: Renderson Cerqueira <renderson-k19@hotmail.com>.
- Cada commit deve compilar e passar nos testes (`./gradlew testDebugUnitTest`).
- Testes unitários onde há lógica (mappers, repositório, ViewModels). Libs: JUnit, MockK, Turbine, MockWebServer.
- Tratar sempre os estados carregando, vazio e erro.
- Registrar no README decisões, limitações e o que faria com mais tempo.
- Não dar push sem o usuário pedir. Remote: https://github.com/Renderson/rick-morty-explorer
