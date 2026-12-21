# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

"Spend & Do": a single-module, pure Jetpack Compose Android app (`:app`, package `com.spenddo`) built with Kotlin, Material 3, Hilt, Room and type-safe Compose Navigation. The app is local-only: all data is in Room, with no backend or API, and none should be added. It has three bottom-nav screens: **Home** (expense tracker by date plus a 6-month summary), **Todo** (date-scoped todo CRUD) and **Stats** (spending by category, todo productivity per month).

## Code standards — mandatory

**`code-standards.md` is the source of truth for how code must be written here. Read it before writing or reviewing code.** Every rule is mandatory for new and modified code. If a rule seems wrong for a specific case, flag the conflict and ask instead of silently skipping it.

The rules that matter most:
- **Clean Architecture:** `presentation → domain ← data`. Domain is pure Kotlin. Presentation never imports `data/`. ViewModels depend on use cases only. Entity ↔ domain mapping stays in the data layer.
- **MVI/UDF:** one `StateFlow<UiState>` per screen, updated with `_state.update {}`. User actions arrive through `onEvent(XEvent)`. One-shot effects use a `SharedFlow<XEffect>` collected in the stateful screen entry.
- **Screen split:** a stateful `XScreen` (ViewModel, `collectAsStateWithLifecycle`, effects, nav callbacks) and a stateless, previewable `XScreenContent`. Only `AppNavHost` touches `NavController`.
- No hardcoded user-facing strings, no magic numbers, no `!!`, stable keys in lazy lists, and Room schema changes always come with a migration.

## Commands

```bash
./gradlew assembleOriginalDebug  # build debug APK of the main app
./gradlew installOriginalDebug   # install on connected device/emulator
./gradlew assembleSecondRelease  # "Second Spend & Do" experiment app (com.spenddo.second)
./gradlew assembleRelease        # both flavors; R8 minify + resource shrinking; signed only if keystore.properties exists
./gradlew bundleOriginalRelease  # AAB for Play Store
./gradlew lint                   # Android lint
./gradlew test                   # JVM unit tests
./gradlew connectedAndroidTest   # instrumented tests (needs a device)
./gradlew test --tests "com.spenddo.ExampleUnitTest"   # single test class
```

**Flavors:** the `app` dimension has `original` (`com.spenddo`, "Spend & Do") and `second` (`com.spenddo.second`, "Second Spend & Do", label in `app/src/second/res/values/strings.xml`). They install side by side with separate data. Experiments are done on a git branch and installed as the `second` flavor.

Toolchain: JDK 17, compileSdk/targetSdk 35, minSdk 30. Dependency versions live in `gradle/libs.versions.toml`, so reference them through `libs.*` aliases. Annotation processing (Hilt, Room) uses **KSP**, not kapt. `hilt { enableAggregatingTask = false }` is set in `app/build.gradle.kts`.

**Release:** `isMinifyEnabled` + `isShrinkResources` are on. Signing reads the git-ignored `keystore.properties` (see `keystore.properties.example`). The R8 mapping is written to `app/build/outputs/mapping/release/mapping.txt`; keep it for each shipped version to de-obfuscate crashes. Hilt, Room, Compose, coroutines and kotlinx.serialization ship their own R8 rules. `app/proguard-rules.pro` adds only line numbers for stack traces and keeps the `Route` classes, so navigation routes and saved back stacks stay stable. When adding code that is used by reflection or looked up by name, add a keep rule and test the release build on a device.

Only the template example tests exist. Don't add test suites unless asked.

## Architecture

Code lives under `app/src/main/java/com/spenddo/`:

- **domain/**: pure Kotlin. Models (`Expense`, `Todo`) use `java.time` types. Repository interfaces. One use case per operation (`usecase/expense`, `usecase/todo`, `usecase/stats`), each with `@Inject constructor` and `operator fun invoke`. Aggregation lives in use cases and returns domain models (`DailyExpenses`, `MonthlyTotal`, `ExpenseStats`, `TodoStats`, where "missed" means a past date that isn't completed).
- **data/**: Room `AppDatabase` (DB name `spend_do_db`), entities, DAOs, `*RepositoryImpl`, and entity ↔ domain mappers in `data/mapper/`. Entities store dates as `epochDay: Long` (`LocalDate.toEpochDay()`) and todo times as minutes since midnight. DAOs return `Flow`, so reads are reactive.
- **Categories:** saved in the `categories` table, which has a unique `nameKey` (`CategoryName.key`: trimmed, whitespace collapsed, lowercased in Kotlin, because SQLite `NOCASE` only folds ASCII). Expenses still store the category name as text. `AddExpenseUseCase` calls `CategoryRepository.getOrCreate`, so typing a name that matches an existing category reuses its name, and a new name creates the category. The add-expense sheet uses `CategoryPickerComponent` (search, pick, or "Add …"), with its suggestion rules in `CategorySuggestions`. Each saved category in the dropdown has a delete button. `CategoryRepository.deleteWithExpenses` removes the category and every expense under it in one `withTransaction`, matching older spellings by key. The ViewModel deletes unused categories immediately and otherwise sets `ExpenseFormState.pendingCategoryDeletion`, which shows `DeleteCategoryDialogComponent`.
- **presentation/**: one package per screen (`XScreen.kt`, `XViewModel.kt`, `XState.kt`, `components/`). ViewModels keep private input flows (`selectedDate`, the open form) and build `state` with `flatMapLatest` + `combine` + `stateIn`. Add/edit forms live in the UiState (`expenseForm`/`todoForm`, where `null` means the sheet is closed). Shared composables, `FlowDefaults` and `showUndoSnackbar` are in `presentation/common/`.
- **ui/theme/**: `SpendDoTheme` (dark-only: forest green primary for fills and selection, dark gold secondary for "current"/highlights, graphite surfaces, white text; cards use `surfaceContainer`), `Spacing`/`Elevation` tokens, and `categoryColorsFor(category)` for stable per-category colors.
- **util/**: `DateFormatters` and `CurrencyFormatter` (amounts in KM). All user-facing date and money text goes through them.
- **di/**: `DatabaseModule` provides the DB and DAOs. `RepositoryModule` `@Binds` the repository interfaces to their impls (singletons).
- **navigation/**: `Route` is a sealed interface of `@Serializable` objects. `AppNavHost` maps routes to screens. The `BottomNavItem` enum drives the `NavigationBar` in `SpendDoApp.kt`, the root composable that `MainActivity` sets. To add a screen, add a `Route`, a `composable<Route.X>` entry and, if needed, a `BottomNavItem`.

### Database changes

`AppDatabase` is at version 3 with `exportSchema = false`. Migrations live in `AppDatabase.kt` and are registered in `DatabaseModule`: `MIGRATION_1_2` adds the todo time column, and `MIGRATION_2_3` creates `categories` and backfills it from existing expenses. Its SQL must match what Room generates for the entity exactly, or Room fails validation at startup. When you change an entity, bump the version, add a `Migration` and register it. `fallbackToDestructiveMigration()` is also enabled, so a missing migration silently wipes user data instead of crashing.

## Known gaps vs. `code-standards.md`

- Expense amounts are `Double` (storage and domain). Moving to `Long` cents or `BigDecimal` needs a Room migration.
- Expenses reference categories by name (text), not by foreign key, and there is no UI to rename a category.
- `SpendDoTheme` is dark-only, so a separate dark-mode preview would be identical and is skipped.
- Deprecation warning: `fallbackToDestructiveMigration()` in `DatabaseModule`.
