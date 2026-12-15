# Rick & Morty Explorer

Aplicativo Android nativo para explorar os personagens de *Rick and Morty* usando a
[Rick and Morty API](https://rickandmortyapi.com/documentation) (REST, sem autenticação).
Desafio técnico para Desenvolvedor Android Sênior.

| Lista | Filtro por status | Detalhe | Favoritos | Sem internet |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/list.png" width="160"> | <img src="docs/screenshots/filter.png" width="160"> | <img src="docs/screenshots/detail.png" width="160"> | <img src="docs/screenshots/favorites.png" width="160"> | <img src="docs/screenshots/offline.png" width="160"> |

<img src="docs/screenshots/detail_landscape.png" width="480" alt="Detalhe em paisagem, em dois painéis">

## Funcionalidades

**Pedidas no enunciado**
- [x] Lista de personagens com imagem, nome, status e espécie, com paginação infinita
- [x] Busca por nome com debounce
- [x] Detalhe: status, espécie, tipo, gênero, origem, localização atual e episódios
- [x] Favoritos persistidos entre sessões, com uma aba própria
- [x] Estados de carregando, vazio e erro em todas as telas, com "Tentar novamente"

**Extras**
- [x] Filtro por status (vivo, morto, desconhecido), combinável com a busca
- [x] Cache offline das últimas listas e do detalhe, com aviso de "dados salvos"
- [x] Favoritos funcionam sem internet (cópia completa do personagem no banco)
- [x] Telas largas: grade adaptativa na lista e detalhe em dois painéis em paisagem/tablet
- [x] Busca e filtro sobrevivem à rotação e à morte do processo; a posição da lista, à rotação
- [x] Acessibilidade: TalkBack (rótulos, estados, ações, anúncios) e fontes ampliadas até 2x
- [x] Tema claro e escuro; ícone adaptativo (com suporte a ícone temático)
- [x] CI no GitHub Actions: lint, testes unitários, build de release e testes instrumentados

## Como rodar

Requisitos: Android Studio recente (Ladybug ou mais novo), JDK 17 e Android SDK 35.
Não há chave de API nem configuração extra.

1. Abrir a pasta do projeto no Android Studio e aguardar o Gradle Sync.
2. Rodar a configuração `app` em um emulador ou dispositivo com Android 8.0+ (minSdk 26).

Pela linha de comando:

```bash
./gradlew installDebug                # instala no dispositivo conectado
./gradlew testDebugUnitTest           # testes unitários (JVM)
./gradlew connectedDebugAndroidTest   # testes instrumentados (precisa de emulador/dispositivo)
./gradlew lintDebug                   # Android Lint
./gradlew assembleRelease             # APK de release com R8 (não assinado)
```

## Stack

| Área | Escolha |
|---|---|
| Linguagem / UI | Kotlin 2.0, Jetpack Compose, Material 3 |
| Arquitetura | MVVM com fluxo unidirecional (`UiState` em `StateFlow`) |
| Injeção de dependência | Hilt |
| Rede | Retrofit + OkHttp + kotlinx.serialization |
| Assincronia | Coroutines + Flow |
| Imagens | Coil |
| Persistência | Room (favoritos e cache) com schema exportado e migração testada |
| Navegação | Navigation Compose com rotas tipadas (`@Serializable`) |
| Testes | JUnit 4, MockK, Turbine, MockWebServer, Room testing, Compose UI test |

Versões em [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Arquitetura

Um módulo `:app`, organizado em pacotes por camada:

```
com.renderson.rickmorty
├── core/          network (erros → AppError), database (Room), di (Hilt), ui/theme, common (AppResult, Clock)
├── data/          remote (API, DTOs), local (DAOs, entidades), mapper, repository (implementações)
├── domain/        model, repository (interfaces) — Kotlin puro, sem Android
└── presentation/  navigation, list, detail, favorites, common/components (componentes reutilizáveis)
```

Regra de dependência: `presentation → domain ← data`. O domínio não conhece Retrofit, Room nem Android.

```mermaid
flowchart LR
    UI["Tela Compose<br/>(stateless)"] -- eventos --> VM[ViewModel]
    VM -- "StateFlow&lt;UiState&gt;" --> UI
    VM --> CR[CharacterRepository]
    VM --> FR[FavoritesRepository]
    CR --> API[(Rick and Morty API)]
    CR --> CACHE[(Room: cache)]
    FR --> FAV[(Room: favoritos)]
```

- **Telas stateless:** cada tela tem um composable com estado, que só coleta o ViewModel,
  e um composable `...Content(state, callbacks)` sem estado, usado pelos previews e pelos testes de UI.
- **Estados explícitos:** `Loading`, `Content`, `Empty` e `Error`, por tela, como `sealed interface`.
  O rodapé de paginação tem seus próprios estados de carregando e erro, dentro do `Content`.
- **Erros tipados:** `safeCall` converte exceções em `AppError` (`Network`, `Http(code)`, `Unknown`)
  e repassa o cancelamento de corrotinas. A UI traduz cada erro para uma mensagem,
  incluindo o caso de limite de requisições (HTTP 429).

### Fluxo da lista

```
query → debounce (0 ms se vazia, 400 ms digitando) → trim → distinct ┐
status (sem debounce) ───────────────────────────────────────────────┼→ flatMapLatest { páginas } → + ids favoritos → UiState
retry ───────────────────────────────────────────────────────────────┘
```

O `flatMapLatest` cancela a requisição e a paginação da busca anterior assim que a busca ou o filtro mudam.
Os pedidos de próxima página passam por um `Channel` com `CONFLATED`, que junta vários pedidos seguidos em um só.
A UI pede a próxima página quando faltam 4 itens para o fim da lista.

## Decisões e trade-offs

| Decisão | Por quê | Alternativa considerada |
|---|---|---|
| **Paginação manual** via `info.next` | A API é simples (página + filtros) e o controle manual deixa explícitos os estados do rodapé, o cancelamento e o retry, todos testados no ViewModel. | **Paging 3** com `RemoteMediator`: mais robusto para listas enormes e para cache como fonte única, porém mais código e menos transparente para este escopo. |
| **Um módulo, pacotes por camada** | Para um app deste tamanho, multi-módulo adiciona configuração sem ganho real. A regra de dependência é respeitada por convenção. | **Multi-módulo** (`:core`, `:data`, `:feature:*`): builds incrementais e fronteiras garantidas pelo compilador; é a evolução natural. |
| **Room para favoritos com cópia completa** | A aba de favoritos e o detalhe funcionam sem rede; não há uma chamada à API por favorito. | Guardar só os ids e buscar na API: dados sempre atuais, mas não funciona offline. |
| **Cache network-first** com fallback | A rede é a fonte principal; o cache entra só quando a primeira página falha e vem marcado como desatualizado (`staleBecause`). Guarda as 5 combinações de busca e filtro usadas mais recentemente. | Cache como fonte única (offline-first com Paging 3 + `RemoteMediator`). |
| **Sem casos de uso** | Os ViewModels chamariam casos de uso que só repassam a chamada ao repositório. | Criar casos de uso quando surgir regra de negócio que combine repositórios. |
| **Hilt** | Padrão do Android, integração com `ViewModel`/`SavedStateHandle` e Navigation. | Koin (mais simples, sem checagem em tempo de compilação). |
| **kotlinx.serialization** | Kotlin-first, sem reflexão, funciona com R8 sem regras extras e também serve para as rotas tipadas. | Moshi ou Gson. |
| **`SavedStateHandle`** para busca, filtro e id do detalhe | Sobrevivem à rotação e à morte do processo (testado). | — |
| **`SharingStarted.Eagerly`** na lista e no detalhe | Os dados continuam em memória enquanto a tela está em segundo plano. Com `WhileSubscribed`, voltar do detalhe recarregaria a paginação desde a página 1. Os favoritos usam `WhileSubscribed(5s)`, porque vêm do banco local. | `WhileSubscribed` com o estado reconstruído do cache. |
| **Toggle de favorito em transação** | Consultar e gravar numa única `@Transaction` do Room; toques rápidos não deixam o estado inconsistente (teste com 10 toques concorrentes). | — |
| **Busca sem resultado (HTTP 404) vira lista vazia** | A API responde 404 com `"There is nothing here"` quando nada é encontrado; isso é um estado vazio, não um erro. | — |
| **Componentes reutilizáveis** em `presentation/common/components` | Card, grade, imagem, top bar, estados e aviso são compartilhados entre as telas. | — |

## Testes

- **87 testes unitários (JVM).** Cobrem:
  - mappers, conversores e mapeamento de erros;
  - API e data source com MockWebServer e respostas reais da API em `src/test/resources`;
  - repositórios, incluindo cache e fallback offline;
  - ViewModels: paginação, debounce, cancelamento, filtro, retry, favoritos e `SavedStateHandle`.
- **22 testes instrumentados.** Cobrem:
  - DAOs do Room;
  - migração 1 → 2 validada contra os schemas exportados em `app/schemas`;
  - testes de UI em Compose: semântica de acessibilidade, chips de filtro, estados vazio e desatualizado, área de toque com fonte em 2x.
- Os ViewModels são testados com repositórios falsos (`testutil/`), que registram as chamadas e os cancelamentos.
- Os testes de corrotinas usam `StandardTestDispatcher` e Turbine.

## Limitações e simplificações

- **Paginação sem rede.** Com a lista vinda do cache, a paginação fica pausada até a rede voltar;
  o cache guarda só as páginas que já foram carregadas.
- **Detalhe vindo do cache sem aviso.** Quando o detalhe usa a cópia salva (cache ou favorito),
  a tela não mostra o aviso de dados salvos, porque os dados de um personagem quase não mudam.
- **Cópia do favorito não é atualizada.** O personagem é guardado no momento em que é favoritado;
  abrir o detalhe online não atualiza essa cópia.
- **Episódios.** Aparecem como números; os nomes exigiriam chamadas extras ao endpoint `/episode`.
- **Limite de requisições (HTTP 429).** Tem mensagem própria, mas não há retry automático com backoff.
- **Erro 404 em listagens.** Vira lista vazia em qualquer listagem, porque a API usa o mesmo código para
  "nenhum resultado".
- **Tabelas parecidas.** Cache e favoritos guardam as mesmas colunas em tabelas separadas;
  juntá-las exigiria migrar a tabela de favoritos, que já existia antes do cache.
- **Remover favorito sem "desfazer".**
- **Filtros.** Só há filtro por status; a API também aceita espécie, tipo e gênero.
- **Idioma.** Os textos estão só em português.
- **Avisos do lint.** O lint não aponta erros; os avisos restantes são de versões mais novas das dependências.
- **CI ainda não executada.** O workflow foi validado localmente com os mesmos comandos, mas ainda não
  rodou no GitHub.

## O que faria com mais tempo

- **Paging 3 com `RemoteMediator`**, com o Room como fonte única: paginação offline completa e
  menos código de estado no ViewModel.
- **Modularização** em `:core:*`, `:data` e `:feature:*`, com convention plugins.
- **Nomes dos episódios**, com uma única chamada `/episode/1,2,3` e cache.
- **Snackbar com "desfazer"** ao remover favorito, e atualizar a cópia do favorito quando o detalhe carrega online.
- **Retry com backoff** para 429 e erros 5xx, e um monitor de conectividade para recarregar sozinho quando a rede voltar.
- **Mais testes:** screenshot (Roborazzi ou Paparazzi), de navegação de ponta a ponta com `hilt-android-testing`,
  e detekt/ktlint na CI.
- **Desempenho:** Baseline Profile e Macrobenchmark para a rolagem da lista.
- **Mais filtros** (espécie, gênero) e tradução para inglês.

## Processo

O desenvolvimento seguiu o [`PLAN.md`](PLAN.md): uma etapa por commit, em Conventional Commits.
O histórico (`git log`) mostra a evolução etapa a etapa.
