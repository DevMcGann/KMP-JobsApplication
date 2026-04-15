# Job Applications Tracker — Arquitectura KMP

## 1. Explicación de la Arquitectura

### Visión General

La aplicación sigue **Clean Architecture + MVVM** distribuida en tres módulos Gradle:

| Módulo | Tipo | Responsabilidad |
|--------|------|-----------------|
| `:shared` | KMP Library | Domain + Data + Presentation (ViewModels compartidos) |
| `:composeApp` | Android App | Jetpack Compose UI + Navegación Android |
| `iosApp` | Xcode Project | SwiftUI UI + Navegación iOS |

### Decisión: ViewModels Compartidos

Los ViewModels viven en el módulo `:shared` usando `androidx.lifecycle:lifecycle-viewmodel` (disponible en KMP via JetBrains). Justificación:

1. **Evita duplicar lógica de presentación** entre Android e iOS
2. **StateFlow** es observable tanto desde Compose (`collectAsState()`) como desde SwiftUI (via wrapper `FlowCollector`)
3. Es el enfoque moderno recomendado para KMP en 2026

### Capas dentro de `:shared`

```
shared/src/commonMain/kotlin/com/gsoft/jobapplications/
├── data/
│   ├── local/          → SQLDelight DB, DatabaseDriverFactory (expect)
│   ├── mapper/         → Entity ↔ Domain mappers
│   └── repository/     → JobApplicationRepositoryImpl
├── domain/
│   ├── model/          → JobApplication (data class)
│   ├── repository/     → JobApplicationRepository (interface)
│   └── usecase/        → GetAll, GetById, Save, Delete
├── presentation/
│   ├── viewmodel/      → JobListViewModel, JobFormViewModel
│   └── state/          → JobListUiState, JobFormUiState
└── di/                 → Koin modules
```

---

## 2. Estructura de Archivos/Carpetas Completa

```
JobApplications/
├── build.gradle.kts                    (root - ya existe)
├── settings.gradle.kts                 (ya existe, sin cambios)
├── gradle/
│   └── libs.versions.toml             (MODIFICAR: agregar dependencias)
│
├── shared/
│   ├── build.gradle.kts               (MODIFICAR: agregar SQLDelight plugin + deps)
│   └── src/
│       ├── commonMain/
│       │   ├── kotlin/com/gsoft/jobapplications/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   └── DatabaseDriverFactory.kt      (expect class)
│       │   │   │   ├── mapper/
│       │   │   │   │   └── JobApplicationMapper.kt
│       │   │   │   └── repository/
│       │   │   │       └── JobApplicationRepositoryImpl.kt
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   │   └── JobApplication.kt
│       │   │   │   ├── repository/
│       │   │   │   │   └── JobApplicationRepository.kt
│       │   │   │   └── usecase/
│       │   │   │       ├── GetAllApplicationsUseCase.kt
│       │   │   │       ├── GetApplicationByIdUseCase.kt
│       │   │   │       ├── SaveApplicationUseCase.kt
│       │   │   │       └── DeleteApplicationUseCase.kt
│       │   │   ├── presentation/
│       │   │   │   ├── viewmodel/
│       │   │   │   │   ├── JobListViewModel.kt
│       │   │   │   │   └── JobFormViewModel.kt
│       │   │   │   └── state/
│       │   │   │       ├── JobListUiState.kt
│       │   │   │       └── JobFormUiState.kt
│       │   │   └── di/
│       │   │       └── SharedModule.kt
│       │   └── sqldelight/
│       │       └── com/gsoft/jobapplications/
│       │           └── JobApplication.sq
│       ├── androidMain/
│       │   └── kotlin/com/gsoft/jobapplications/
│       │       └── data/local/
│       │           └── DatabaseDriverFactory.android.kt   (actual class)
│       └── iosMain/
│           └── kotlin/com/gsoft/jobapplications/
│               ├── data/local/
│               │   └── DatabaseDriverFactory.ios.kt       (actual class)
│               └── util/
│                   └── FlowWrapper.kt                     (helper para SwiftUI)
│
├── composeApp/
│   ├── build.gradle.kts               (MODIFICAR: agregar navigation + koin)
│   └── src/
│       └── androidMain/
│           └── kotlin/com/gsoft/jobapplications/
│               ├── MainActivity.kt                        (MODIFICAR: init Koin)
│               ├── App.kt                                 (REESCRIBIR: NavHost)
│               ├── ui/
│               │   ├── screen/
│               │   │   ├── JobListScreen.kt
│               │   │   └── JobFormScreen.kt
│               │   ├── component/
│               │   │   ├── JobApplicationCard.kt
│               │   │   └── JobFormFields.kt
│               │   └── theme/
│               │       └── Theme.kt
│               └── di/
│                   └── AndroidModule.kt
│
└── iosApp/
    └── iosApp/
        ├── iOSApp.swift                                   (MODIFICAR: init Koin)
        ├── ContentView.swift                              (REESCRIBIR: NavigationStack)
        ├── View/
        │   ├── JobListView.swift
        │   └── JobFormView.swift
        ├── Component/
        │   └── JobApplicationRow.swift
        └── Util/
            └── FlowObserver.swift                         (wrapper Kotlin Flow → @Published)
```

---

## 3. Explicación del Flujo de Datos

### Lectura (Lista de aplicaciones)

```
SQLDelight (JobApplication.sq)
  → selectAll query retorna Query<JobApplicationEntity>
    → .asFlow().mapToList() convierte a Flow<List<JobApplicationEntity>>
      → RepositoryImpl mapea cada Entity → JobApplication (domain)
        → GetAllApplicationsUseCase pasa el Flow (SRP, punto de extensión)
          → JobListViewModel colecta el Flow y emite a MutableStateFlow<JobListUiState>
            → Android: Compose observa con collectAsState()
            → iOS: SwiftUI observa via FlowObserver wrapper (@Published)
```

### Escritura (Guardar aplicación)

```
UI captura datos del formulario
  → ViewModel llama saveApplication() con el modelo domain
    → SaveApplicationUseCase decide: insert o update
      → RepositoryImpl mapea Domain → Entity y ejecuta INSERT/UPDATE
        → SQLDelight notifica automáticamente a los queries reactivos
          → El Flow de la lista se actualiza solo (reactivo)
```

### Eliminación

```
UI toca botón Delete
  → ViewModel llama deleteApplication(id)
    → DeleteApplicationUseCase ejecuta
      → RepositoryImpl ejecuta DELETE por id
        → El Flow reactivo actualiza la lista automáticamente
```

---

## 4. SQLDelight Schema

### Archivo: `shared/src/commonMain/sqldelight/com/gsoft/jobapplications/JobApplication.sq`

```sql
CREATE TABLE JobApplicationEntity (
    id TEXT NOT NULL PRIMARY KEY,
    company TEXT NOT NULL,
    is_staff_augmentation INTEGER AS Boolean NOT NULL DEFAULT 0,
    payment TEXT NOT NULL DEFAULT '',
    contract_type TEXT NOT NULL DEFAULT '',
    duration TEXT NOT NULL DEFAULT '',
    recruiter TEXT NOT NULL DEFAULT '',
    was_screening_done INTEGER AS Boolean NOT NULL DEFAULT 0,
    was_technical_done INTEGER AS Boolean NOT NULL DEFAULT 0,
    was_fit_done INTEGER AS Boolean NOT NULL DEFAULT 0,
    is_offer_made INTEGER AS Boolean NOT NULL DEFAULT 0,
    last_contact_date TEXT NOT NULL DEFAULT '',
    initial_contact_date TEXT NOT NULL DEFAULT '',
    pto TEXT NOT NULL DEFAULT '',
    holidays TEXT NOT NULL DEFAULT '',
    is_priority INTEGER AS Boolean NOT NULL DEFAULT 0,
    is_active INTEGER AS Boolean NOT NULL DEFAULT 1
);

selectAll:
SELECT * FROM JobApplicationEntity ORDER BY is_priority DESC, company ASC;

selectById:
SELECT * FROM JobApplicationEntity WHERE id = ?;

insertApplication:
INSERT OR REPLACE INTO JobApplicationEntity(
    id, company, is_staff_augmentation, payment, contract_type,
    duration, recruiter, was_screening_done, was_technical_done,
    was_fit_done, is_offer_made, last_contact_date, initial_contact_date,
    pto, holidays, is_priority, is_active
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

deleteById:
DELETE FROM JobApplicationEntity WHERE id = ?;
```

### Estrategia de Mapeo (DB ↔ Domain)

- **Booleanos**: SQLDelight maneja `INTEGER AS Boolean` automáticamente
- **Fechas**: Almacenadas como `TEXT` en formato ISO 8601 (`"2026-04-15"`)
- **IDs**: Generados con `UUID.randomUUID().toString()` en el ViewModel al crear

---

## 5. Contratos (Interfaces, Modelos, Use Cases)

### Domain Model

```kotlin
// shared/.../domain/model/JobApplication.kt
data class JobApplication(
    val id: String,
    val company: String,
    val isStaffAugmentation: Boolean = false,
    val payment: String = "",
    val contractType: String = "",
    val duration: String = "",
    val recruiter: String = "",
    val wasScreeningDone: Boolean = false,
    val wasTechnicalDone: Boolean = false,
    val wasFitDone: Boolean = false,
    val isOfferMade: Boolean = false,
    val lastContactDate: String = "",
    val initialContactDate: String = "",
    val pto: String = "",
    val holidays: String = "",
    val isPriority: Boolean = false,
    val isActive: Boolean = true
)
```

### Repository Interface

```kotlin
// shared/.../domain/repository/JobApplicationRepository.kt
interface JobApplicationRepository {
    fun getAllApplications(): Flow<List<JobApplication>>
    fun getApplicationById(id: String): Flow<JobApplication?>
    suspend fun insertApplication(application: JobApplication)
    suspend fun updateApplication(application: JobApplication)
    suspend fun deleteApplication(id: String)
}
```

### Use Cases

```kotlin
// Cada use case es una clase con un solo método invoke()
class GetAllApplicationsUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(): Flow<List<JobApplication>> = repository.getAllApplications()
}

class GetApplicationByIdUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(id: String): Flow<JobApplication?> = repository.getApplicationById(id)
}

class SaveApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(application: JobApplication) {
        repository.insertApplication(application) // INSERT OR REPLACE handles both
    }
}

class DeleteApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(id: String) = repository.deleteApplication(id)
}
```

### UI States

```kotlin
// JobListUiState.kt
sealed class JobListUiState {
    data object Loading : JobListUiState()
    data class Success(val applications: List<JobApplication>) : JobListUiState()
    data class Error(val message: String) : JobListUiState()
}

// JobFormUiState.kt
data class JobFormUiState(
    val id: String = "",
    val company: String = "",
    val isStaffAugmentation: Boolean = false,
    val payment: String = "",
    val contractType: String = "",
    val duration: String = "",
    val recruiter: String = "",
    val wasScreeningDone: Boolean = false,
    val wasTechnicalDone: Boolean = false,
    val wasFitDone: Boolean = false,
    val isOfferMade: Boolean = false,
    val lastContactDate: String = "",
    val initialContactDate: String = "",
    val pto: String = "",
    val holidays: String = "",
    val isPriority: Boolean = false,
    val isActive: Boolean = true,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
```

### ViewModels

```kotlin
// JobListViewModel
class JobListViewModel(
    private val getAllApplications: GetAllApplicationsUseCase,
    private val deleteApplication: DeleteApplicationUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<JobListUiState>(JobListUiState.Loading)
    val uiState: StateFlow<JobListUiState> = _uiState.asStateFlow()

    init { loadApplications() }

    fun loadApplications() { /* collect getAllApplications() → emit Success/Error */ }
    fun deleteApplication(id: String) { /* viewModelScope.launch { deleteApplication(id) } */ }
}

// JobFormViewModel
class JobFormViewModel(
    private val getApplicationById: GetApplicationByIdUseCase,
    private val saveApplication: SaveApplicationUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(JobFormUiState())
    val uiState: StateFlow<JobFormUiState> = _uiState.asStateFlow()

    fun loadApplication(id: String?) { /* if id != null, load and populate state */ }
    fun updateField(updater: (JobFormUiState) -> JobFormUiState) { /* _uiState.update(updater) */ }
    fun saveApplication() { /* validate, map UiState → Domain, call SaveUseCase */ }
}
```

### DatabaseDriverFactory (expect/actual)

```kotlin
// commonMain - expect
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

// androidMain - actual
actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(JobApplicationsDatabase.Schema, context, "jobapplications.db")
}

// iosMain - actual
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(JobApplicationsDatabase.Schema, "jobapplications.db")
}
```

### iOS Flow Wrapper

```kotlin
// shared/iosMain/.../util/FlowWrapper.kt
class FlowWrapper<T>(private val flow: Flow<T>) {
    fun collect(onEach: (T) -> Unit, onComplete: () -> Unit, onError: (Throwable) -> Unit): Cancellable {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope.launch {
            try {
                flow.collect { onEach(it) }
                onComplete()
            } catch (e: Throwable) {
                onError(e)
            }
        }
        return object : Cancellable {
            override fun cancel() { scope.cancel() }
        }
    }
}

interface Cancellable {
    fun cancel()
}
```

### Koin Modules

```kotlin
// shared/.../di/SharedModule.kt
val sharedModule = module {
    // Data
    single { get<DatabaseDriverFactory>().createDriver() }
    single { JobApplicationsDatabase(get()) }
    single<JobApplicationRepository> { JobApplicationRepositoryImpl(get()) }

    // Use Cases
    factory { GetAllApplicationsUseCase(get()) }
    factory { GetApplicationByIdUseCase(get()) }
    factory { SaveApplicationUseCase(get()) }
    factory { DeleteApplicationUseCase(get()) }

    // ViewModels
    viewModel { JobListViewModel(get(), get()) }
    viewModel { JobFormViewModel(get(), get()) }
}

// Android: AndroidModule.kt
val androidModule = module {
    single { DatabaseDriverFactory(get()) }
}
```

---

## 6. Prompt para Agent 2 (Developer)

Ver archivo separado: `AGENT2_PROMPT.md`
