# Plano de execução

Marque cada etapa ao concluir. Cada etapa = 1 commit (ou o indicado).

- [x] **0. Bootstrap** `chore: initialize repository with gitignore and README skeleton`
- [x] **1. Build e dependências** `build: configure gradle version catalog and base dependencies`
  (pendente do usuário: gerar o Gradle wrapper e validar o Gradle Sync no Android Studio)
- [x] **2. Tema e navegação** Tema Material 3, `NavHost` com lista/detalhe/favoritos e bottom bar.
  `feat(ui): add theme and navigation skeleton`
- [x] **3. Camada remota** `RickAndMortyApi` (`GET /character?page&name&status`, `GET /character/{id}`),
  DTOs serializáveis, módulo Hilt de rede. 404 em busca sem resultado = lista vazia. Testes com MockWebServer.
  `feat(data): add Retrofit API, DTOs and network module`
- [x] **4. Domínio e repositório** Modelos (`Character`, `Origin`, `CharacterStatus`, `CharacterPage`),
  `CharacterRepository`, mappers, wrapper de resultado e mapeamento de erros (sem rede, HTTP, desconhecido). Testes.
  `feat(domain): add models, repository contract and error mapping`
- [x] **5. Tela de lista** `CharacterListViewModel` (UiState: Loading/Content/Empty/Error), paginação manual via
  `info.next`, busca com debounce + `flatMapLatest`, retry, rodapé de carregando/erro de paginação. Testes do ViewModel.
  `feat(list): character list with pagination, search and ui states`
- [x] **6. Tela de detalhe** ViewModel via `SavedStateHandle`; status, espécie, gênero, origem, localização, episódios.
  `feat(detail): character detail screen with ui states`
- [x] **7. Favoritos (Room)** Entity/DAO com snapshot do personagem, `FavoritesRepository`, coração na lista e no detalhe, tela de favoritos.
  `feat(data): persist favorites with Room` + `feat(favorites): toggle favorite and favorites screen`
- [x] **8. Robustez** Rotação/ciclo de vida, cancelamento de busca, previews, `contentDescription`.
  `refactor: harden state handling and lifecycle behavior`
- [ ] **9. Opcionais (se sobrar tempo, um commit cada)** filtro por status; cache offline da última lista;
  acessibilidade (TalkBack, fontes ampliadas).
- [ ] **10. Entrega** README final (como rodar, decisões e trade-offs, limitações, próximos passos); opcional CI.
  `docs: finalize README with decisions and limitations`

## Decisões a justificar no README
Paginação manual (Paging 3 como alternativa); um módulo com pacotes por camada (multi-módulo como evolução);
Room para favoritos (e cache); Hilt; kotlinx.serialization; MVVM com UDF.
