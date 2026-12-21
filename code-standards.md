# Spend & Do — Code Standards

This document is the single source of truth for coding standards in Spend & Do. **Every rule is mandatory** for new and modified code.

If a rule seems wrong or harmful in a specific case, do not skip it silently. Point out the conflict, explain why the rule looks problematic there, and ask for a decision before going ahead. The default is always to follow the rule.

The app is a single-module, **pure Jetpack Compose** app (no Fragments, no XML layouts) using Material 3, Hilt, Room, Kotlin Coroutines/Flow and type-safe Compose Navigation. The app is **local-only**: all data lives in Room on the device. There is no backend, API or remote data source, so don't add one, and don't add abstractions (result wrappers, DTOs, remote/local data-source splits) that only make sense for remote data.

### Terminology used in this project

| Term | Meaning | Location |
|---|---|---|
| **Domain model** | Pure Kotlin data class used by use cases, ViewModels and UI (`Expense`, `Todo`) | `domain/model/` |
| **Room entity** | `@Entity` class that mirrors a DB table (`ExpenseEntity`) | `data/local/entity/` |
| **UiState** | Immutable screen state exposed by a ViewModel | `presentation/<screen>/` |
| **Event** | UI → ViewModel user action (`HomeEvent.AddExpense`) | `presentation/<screen>/` |
| **Effect** | ViewModel → UI one-shot (snackbar, VM-driven navigation) | `presentation/<screen>/` |

---

## 1. Clean Architecture & MVI (UDF)

- **Layer dependencies point inward only:** `presentation → domain ← data`. The domain layer is pure Kotlin. It has no Android, Room, Hilt-module or Compose imports (`javax.inject.Inject` is allowed).
- **Strict layer boundaries:** Presentation (screens, ViewModels) never imports anything from `data/` (Room entities, DAOs, `AppDatabase`, repository impls). Use cases and repository interfaces reference only domain models.
- **Mapping happens in the data layer:** Room entities are mapped to domain models before they leave the data layer. Storage details (for example dates stored as `epochDay: Long`, or times as minutes since midnight) never leak past the repository. Domain models use proper types (`LocalDate`, `LocalTime`, enums).
- **ViewModels depend on use cases only.** They never inject repositories or DAOs directly.
- **Single-action use cases:** Each use case does one thing and exposes a single `operator fun invoke(...)`: `suspend` for one-shot writes, or returning `Flow` for observed reads. Screens share use cases instead of duplicating logic. Aggregation and business rules (totals, stats, "missed" todo logic) live in use cases, not in ViewModels or composables.
- **Separation of concerns:** Composables contain zero business logic. ViewModels have no Android framework dependencies (`Context`, `Resources`, `Bitmap`, string resources). They expose data, and the UI decides how to render text.
- **Unidirectional data flow:** The UI observes an immutable `StateFlow<XUiState>` and sends user actions via `viewModel.onEvent(XEvent)`. ViewModels never expose mutable state.
- **Single source of truth per screen:** Each screen exposes **one** `data class` state through **one** `StateFlow`, not several fragmented flows.
- **StateFlow updates:** Always use `_state.update { it.copy(...) }`, never `_state.value = ...`. This keeps updates atomic and preserves defaults in the state class.
- **Derived state via `combine` + `stateIn`:** When state is built from several upstream flows, prefer `combine(...).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), XUiState())` over many manual `launch { collect { _state.update } }` blocks.
- **Content state is a sealed interface, not booleans:** When a screen has 3+ mutually exclusive visual states (loading, empty, content, error), model them as a `sealed interface XContentState` inside the UiState. Booleans allow invalid combinations. Simple screens with a list and one loading flag may keep a boolean. Overlay states that coexist with content stay separate booleans.
- **Content-state variant order:** Every sealed content state includes a variant named exactly `Loading`, declared **first**. `Content` (or a feature-specific equivalent) is declared **last**. Any intermediate states (`Empty`, `Error`, `Idle`) go in between.
- **Repository shape:** Reads return `Flow<T>` (reactive Room queries) and writes are `suspend` functions. Local Room operations are expected to succeed, so don't wrap them in result types. Validate input in the use case or ViewModel **before** writing, so invalid data never reaches the database.
- **Constructor injection only:** All dependencies use `@Inject constructor`. No field injection, no service locators, no manual singletons. Hilt bindings go in the existing modules (`DatabaseModule` for DB/DAOs, `RepositoryModule` for `@Binds`) unless a genuinely new scope is needed.

## 2. Jetpack Compose

### Screen structure: stateful entry + stateless content

Each screen has two composables:

- **`XScreen`** (stateful entry) is the **only** composable that touches the ViewModel. It gets the ViewModel through `hiltViewModel()`, collects `state` with `collectAsStateWithLifecycle()`, owns transient UI holders (`SnackbarHostState`), collects the ViewModel's one-shot `effects` in a `LaunchedEffect`, and receives navigation callbacks from `AppNavHost`.
- **`XScreenContent`** (stateless) takes `state` and callbacks only (`onEvent: (XEvent) -> Unit` and/or specific lambdas). It is the unit you preview.

```kotlin
@Composable
fun HomeScreen(
    onOpenStats: () -> Unit,                         // navigation callback from AppNavHost
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMsg = stringResource(R.string.expense_deleted)

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                HomeEffect.ExpenseDeleted -> snackbarHostState.showSnackbar(deletedMsg)
            }
        }
    }

    HomeScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onOpenStats = onOpenStats,
        modifier = modifier
    )
}
```

### Navigation (Compose Navigation, type-safe)

- **Routes** are `@Serializable` objects/data classes in the sealed `Route` interface. Pass arguments as typed route properties and read them in the ViewModel with `savedStateHandle.toRoute<Route.X>()`. Never use string routes or manual argument bundles.
- **Only `AppNavHost` touches `NavController`.** Screens never receive a `NavController`. They expose navigation as callback lambdas (`onOpenDetails: (Long) -> Unit`), and `AppNavHost` wires them to `navController.navigate(Route.Details(id))`.
- **Two navigation triggers, two mechanisms:**
  - *Direct tap* navigation (no async work, no ViewModel-held data): a plain callback lambda straight from the content composable.
  - *ViewModel-driven* navigation (navigate **after** a save succeeds, or with data only the VM holds): a one-shot `Effect` (`HomeEffect.OpenDetails(id)`). The stateful `XScreen` collects it and calls the navigation callback.
- **Guard against double navigation:** Wrap navigation callbacks for taps in `dropUnlessResumed { ... }` (lifecycle-runtime-compose) so a double tap or a tap during a transition doesn't push the destination twice.
- **Bottom-nav switching** keeps `popUpTo(startDestination) { saveState = true }`, `launchSingleTop = true` and `restoreState = true`, so each tab keeps its state.

### One-shot effects

- Snackbars, toasts and VM-driven navigation are emitted through a `SharedFlow` built with `MutableSharedFlow<XEffect>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)` and collected in `LaunchedEffect(Unit) { effects.collectLatest { ... } }` in the stateful `XScreen`, at the screen root. Never collect inside a conditional branch, tab or sheet, where an emission can be missed.
- Use **one** `sealed interface XEffect` per ViewModel (UI and navigation variants together), with one collector that fans out with `when`.
- Effects are **never** modeled as UiState fields (they need a manual reset and re-fire on recomposition).

### State placement

Follow Google's split between [screen state and UI element state](https://developer.android.com/develop/ui/compose/state):

- **Screen state lives in the ViewModel:** selected date, loaded lists, form values with validation, loading/error states, and anything with business meaning.
- **UI element state lives in the composable**, hoisted only as far as needed: dropdown expanded, sheet/picker visible, scroll, focus, animation. Use `rememberSaveable` when it should survive configuration changes and `remember` when it shouldn't.
- When in doubt, state that is a step in a flow with business meaning (for example "awaiting delete confirmation") goes in the ViewModel. A pure show/hide toggle with no data goes in the composable.
- **Smell:** several ViewModel events that only flip a boolean. That state belongs in the composable.

### Compose rules

- **`collectAsStateWithLifecycle()`** (from `androidx.lifecycle:lifecycle-runtime-compose`) is always used to collect flows in Compose. Never use plain `collectAsState()`.
- **Modifier:** `modifier: Modifier = Modifier` is the **first optional parameter** of every UI composable and is applied to the root element only. Modifier chain order is intentional (padding vs background vs clickable).
- **Theme tokens:** Colors come from `MaterialTheme.colorScheme.*`, text from `MaterialTheme.typography.*` and shapes from `MaterialTheme.shapes.*`. Do not hardcode `Color(0x...)` in screens. Spacing and sizes come from a `Spacing` object in `ui/theme/Spacing.kt` (create it when first needed, e.g. `Spacing.medium`) instead of repeating raw `dp` literals. Only `SpendDoTheme` sets up the theme.
- **Scaffold slots:** Top app bars go in `Scaffold(topBar = { ... })`, never in the content body. This avoids double status-bar insets under edge-to-edge. Always consume the `innerPadding` that `Scaffold` provides. Nested Scaffolds (the screen Scaffold inside `MainActivity`'s Scaffold) must not apply the same insets twice. Set `contentWindowInsets` deliberately.
- **No hardcoded user-facing text:** Every user-visible string (titles, labels, buttons, hints, empty states, content descriptions, snackbar copy, bottom-nav labels) lives in `res/values/strings.xml` and is read with `stringResource()` / `pluralStringResource()`. Never use `LocalContext.current.getString()` inside composables. Reuse existing generic strings (`save`, `cancel`, `delete`) before adding new ones.
- **Stable keys in lazy lists:** Every `items()` in `LazyColumn`/`LazyRow`/grids passes a stable `key` (the domain model `id`). Use `contentType` when a list mixes item types.
- **`derivedStateOf`** wraps values computed from other Compose state that change less often than their inputs (`remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }`).
- **Pre-compute derived data:** Do list mapping, grouping, sorting and formatting in the ViewModel/use case or in `remember(key) { ... }`, never inline in the composable body.
- **No class declarations inside composables:** Data classes and helper types are declared at file level.
- **Clickable text** uses `buildAnnotatedString { withLink(LinkAnnotation.Clickable(...)) { ... } }`, never the deprecated `ClickableText`.
- **Images with a known aspect ratio:** Constrain one dimension and derive the other from the painter: `Modifier.height(x).aspectRatio(painter.intrinsicSize.width / painter.intrinsicSize.height)`. Hardcode both dimensions only for uniform slots (avatars, tiles), together with `ContentScale.Crop`/`FillBounds`. If a vector's declared `width:height` doesn't match its viewport ratio, fix the XML.
- **Custom drawing** (charts on the Stats screen) uses `Canvas`/`drawBehind` with theme colors passed in as parameters. Values and labels are pre-computed outside the draw lambda.

### Previews

- Every `XScreenContent` and every reusable component has at least one `@Preview`, wrapped in `SpendDoTheme { ... }`. Previews never target the stateful `XScreen`.
- Screen previews cover each content state (Loading, Empty, Content) and key variants. Add a dark-mode preview (`uiMode = Configuration.UI_MODE_NIGHT_YES`) for screens. Preview data comes from file-level sample objects, not inline literals repeated across previews.

### Naming

- Screens: `XScreen` (stateful) and `XScreenContent` (stateless).
- Section-level composables that group several components for one area of a screen: `XSection` (e.g. `MonthlySummarySection`).
- Reusable components: `XComponent` (e.g. `ExpenseItemComponent`, `DateSelectorComponent`).
- Screen-specific composables live in `presentation/<screen>/components/`. Composables reused by 2+ screens move to a shared `presentation/common/components/` package (create it when first needed).

### KDoc

Keep KDoc proportional to complexity: 1–2 sentences for simple things, 3–5 for complex components or algorithms. No history or origin stories, and don't restate the code. For screens and reusable components, use this order: summary, non-obvious behavior, `@param` for non-obvious parameters (skip `modifier`).

## 3. Coroutines & Flow

- **Room threading:** Room `suspend` DAO functions and `Flow` queries already run off the main thread. Do not wrap them in `withContext(Dispatchers.IO)`. CPU-heavy work on large data (aggregating or sorting many rows for stats) runs on `Dispatchers.Default` via `flowOn(Dispatchers.Default)` or `withContext`, never on `Main`.
- **`stateIn` sharing:** StateFlows built with `stateIn()` use `SharingStarted.WhileSubscribed(5_000)`. This keeps the upstream alive through configuration changes without leaking.
- **Switching streams:** Use `flatMapLatest` when an input (such as the selected date) changes which query to observe. Never start a new `collect` for every change.
- **Don't swallow cancellation:** If a `suspend` function ever needs a broad `catch (e: Exception)`, catch and rethrow `CancellationException` first. Don't use `runCatching` in suspend code, because it swallows cancellation.

## 4. Code Quality (SOLID, DRY, KISS)

- **Single responsibility:** Each class, ViewModel and composable has one clear job. Screen files stay under **500 lines**. Split larger ones into `Section`/`Component` composables.
- **Reuse before you create:** Before adding a component, extension, mapper, use case, string or DI binding, grep the project for an existing one. Extend or parameterize what's close instead of duplicating it. Generic helpers (date, currency, collection extensions) go in a shared `util/` package, not as `private fun` inside a feature file.
- **Parallel lists become enums:** Paired lists (labels + keys, categories + icons + colors) become one enum that carries all the values.
- **No magic numbers or literals** in ViewModels, repositories, use cases or composables (delays, limits, month counts, keys). Constants used by one class go in its `private companion object`. Shared constants go in a dedicated `object` (e.g. `DateConstants`). Don't use unnamed `0`, `0L` or `false` when the value has domain meaning.
- **KISS:** Prefer readable code over clever code. Flatten deep nesting with early returns.
- **Dead code:** Remove unused constants, types, routes, dependencies, state fields and unobserved flows when refactoring.

## 5. Modern Kotlin Idioms

- **Scope functions:** `let` for nullable transforms (no more than two chained), `run` when you need receiver plus result, `apply` to configure and return, `also` for side effects, and `with` on non-null receivers. Never nest scope functions more than one level. Use early returns or named variables instead.
- **`when` over `if-else`** for 3+ branches, sealed types and enums. `when` on sealed types and enums is **exhaustive with no `else` branch**.
- **Collection operators over loops:** Use `map`, `filter`, `mapNotNull`, `groupBy`, `associate`, `partition`, `sumOf`, `any`, `none` and `all` instead of mutable accumulators. Use `buildList`/`buildMap` for conditional building.
- **`takeIf`/`takeUnless`** for simple inline conditions.
- **Elvis** for defaults and guard clauses (`val id = x ?: return`).
- **Null safety:** never use `!!`. Prefer `orEmpty()` over `?: ""` / `?: emptyList()`. `requireNotNull`/`checkNotNull` are only for true contract violations.
- **String templates** instead of `+` concatenation. Use `trimIndent()` for multi-line strings.
- **Destructuring** only when the names add meaning.
- **Extension functions** for repeated transformations, kept in relevant util/mapper files.
- **`typealias`** for callback or generic types repeated more than twice.
- **`sealed interface` over `sealed class`** unless subtypes share constructor state.
- **No Java patterns:** no `StringBuilder` for simple strings, no `Optional`, no `static` utils (use top-level functions or `object`), no getter/setter methods, `is` instead of `instanceof`.

## 6. File Structure & Organization

- **Package layout:** `domain/{model, repository, usecase/<feature>}`, `data/{local/{dao, entity}, repository}`, `presentation/<screen>/{components}`, `di/`, `navigation/`, `ui/theme/`. These packages **don't exist yet** and are created when first needed: `domain/enums/`, `domain/params/`, `data/mapper/`, `presentation/common/components/`, `util/`.
- **Cohesive grouping is allowed:** A screen's `XUiState`, `XEvent` and `XEffect` may share one `XState.kt` file.
- **One model per file** in `domain/model/` and `data/local/entity/`. No bundling of unrelated data classes, and no domain models defined in ViewModel or Screen files.
- **Dedicated mapper files:** Entity ↔ domain mapping lives in `data/mapper/XMapper.kt` as extension functions (`ExpenseEntity.toDomain()`, `Expense.toEntity()`). Repositories call the mappers and contain no inline field-by-field mapping.
- **Domain enums** (categories, statuses) live in `domain/enums/`, separate from models. Room stores them through a `TypeConverter` or a stable string key. Never use ordinals, because reordering would corrupt data.
- **Use case params:** When a use case takes 4+ parameters, or several of the same type, group them into a `data class` in `domain/params/` to prevent positional mix-ups.

## 7. Room & Persistence

- **Schema changes always come with a migration:** Bump the `AppDatabase` version, add a `Migration` next to the existing ones and register it in `DatabaseModule.addMigrations(...)`. `fallbackToDestructiveMigration()` is a safety net, not a strategy. A missing migration silently deletes user data.
- **Dates/times:** Store dates as `epochDay: Long` and times as minutes since midnight (or epoch millis for instants). Convert only in mappers.
- **Money:** Amounts must not accumulate floating-point error in totals. Prefer `BigDecimal` in the domain or minor units (`Long` cents) in storage when touching amount logic, and format only at the UI edge.
- **Queries do the filtering:** Filter by date range in SQL (indexed `epochDay` columns), not by loading everything and filtering in Kotlin.

## 8. Formatting (dates, money)

- All user-facing date and amount formatting goes through central formatters in `util/` (not created yet; add e.g. `DateFormatters`, `CurrencyFormatter` there when first needed). Do not scatter `DateTimeFormatter.ofPattern(...)` or `String.format("%.2f")` calls through composables.
- Formatters are locale-aware (`Locale.getDefault()`, `NumberFormat.getCurrencyInstance()`) and resolved outside hot recomposition paths (cached formatter instances, `remember`).
- No leading zeros on day, month or hour in display text (`Jan 1`, `8:43 PM`).

## 9. UX Behavior

- **Form validation (add/edit sheets):** Required-field errors appear **inline under the field only after the first submit attempt**. A `showValidationErrors` flag in the UiState flips on the first submit, and errors stay until each field is valid. The UiState is the single source of truth: per-field error properties come from one `fieldError(field)` mapping over a top-to-bottom ordered `XField` enum. The submit action is not silently disabled. Tapping it with invalid input shows what's wrong. Number inputs (amount) validate format and positivity in the ViewModel, not only via keyboard type.
- **Error copy:** If something does fail, users only see a generic, friendly string resource. Never show `exception.message` or raw database errors.
- **Feedback for user actions:** Destructive actions (deletes) show a snackbar, with **Undo** where practical. Show a loading state only until the first Room emission arrives; local writes don't need spinners.
- **Empty states:** Every list (expenses for a day, todos for a day, stats with no data) has a designed empty state, not a blank screen.

## 10. Accessibility

- Interactive icons and images have meaningful `contentDescription`s (from string resources). Purely decorative ones use `null`.
- Touch targets are at least **48dp**.
- Charts on the Stats screen expose their values to screen readers (`Modifier.semantics { contentDescription = ... }` summarizing the data).
- Color is never the only carrier of meaning (completed vs missed, category colors). Pair it with text or icons.
