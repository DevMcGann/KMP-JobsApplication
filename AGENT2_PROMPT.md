# PROMPT PARA AGENT 2 — Developer

Eres Agent 2 (Developer). Tu trabajo es implementar una aplicación **Job Applications Tracker** usando Kotlin Multiplatform (KMP) siguiendo EXACTAMENTE la arquitectura definida abajo. NO tomes decisiones arquitectónicas — todo está definido. Solo implementa.

---

## CONTEXTO DEL PROYECTO EXISTENTE

El proyecto ya existe en el workspace con la estructura del wizard KMP:
- Package base: `com.gsoft.jobapplications`
- Módulos: `:shared`, `:composeApp`, `iosApp` (Xcode)
- Kotlin: 2.3.20
- Compose Multiplatform: 1.10.3
- AGP: 8.11.2
- compileSdk: 36, minSdk: 24, targetSdk: 36

Hay archivos de template que deberás **reemplazar**: `Greeting.kt`, `Platform.kt`, `Platform.ios.kt`, `Platform.android.kt`, `App.kt`, `ContentView.swift`.

---

## FASE 1: CONFIGURACIÓN DE GRADLE (HAZ ESTO PRIMERO)

### 1.1 — Modificar `gradle/libs.versions.toml`

Agregar estas versiones y librerías al catálogo existente:

```toml
# En [versions] agregar:
sqldelight = "2.0.2"
koin = "3.5.6"
koinCompose = "1.1.5"
navigationCompose = "2.8.9"
kotlinxDatetime = "0.6.2"
coroutines = "1.9.0"

# En [libraries] agregar:
sqldelight-coroutines = { module = "app.cash.sqldelight:coroutines-extensions", version.ref = "sqldelight" }
sqldelight-android-driver = { module = "app.cash.sqldelight:android-driver", version.ref = "sqldelight" }
sqldelight-native-driver = { module = "app.cash.sqldelight:native-driver", version.ref = "sqldelight" }
koin-core = { module = "io.insert-koin:koin-core", version.ref = "koin" }
koin-android = { module = "io.insert-koin:koin-android", version.ref = "koin" }
koin-compose = { module = "io.insert-koin:koin-compose", version.ref = "koinCompose" }
navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
kotlinx-datetime = { module = "org.jetbrains.kotlinx:kotlinx-datetime", version.ref = "kotlinxDatetime" }
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "coroutines" }

# En [plugins] agregar:
sqldelight = { id = "app.cash.sqldelight", version.ref = "sqldelight" }
```

### 1.2 — Modificar `build.gradle.kts` (root)

Agregar el plugin de SQLDelight:

```kotlin
alias(libs.plugins.sqldelight) apply false
```

### 1.3 — Modificar `shared/build.gradle.kts`

Reescribir completamente:

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.sqldelight)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.sqldelight.coroutines)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            api(libs.androidx.lifecycle.viewmodelCompose)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

sqldelight {
    databases {
        create("JobApplicationsDatabase") {
            packageName.set("com.gsoft.jobapplications.data.local")
        }
    }
}

android {
    namespace = "com.gsoft.jobapplications.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
```

### 1.4 — Modificar `composeApp/build.gradle.kts`

Agregar a las dependencias de `androidMain`:

```kotlin
androidMain.dependencies {
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.navigation.compose)
}
```

IMPORTANTE: Remover las dependencias duplicadas de `commonMain` que ahora están en `shared` (lifecycle).

---

## FASE 2: SQLDELIGHT SCHEMA

### 2.1 — Crear archivo SQLDelight

Ruta EXACTA: `shared/src/commonMain/sqldelight/com/gsoft/jobapplications/data/local/JobApplication.sq`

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

---

## FASE 3: DOMAIN LAYER (shared/commonMain)

### 3.1 — Crear Domain Model

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/domain/model/JobApplication.kt`

```kotlin
package com.gsoft.jobapplications.domain.model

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

### 3.2 — Crear Repository Interface

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/domain/repository/JobApplicationRepository.kt`

```kotlin
package com.gsoft.jobapplications.domain.repository

import com.gsoft.jobapplications.domain.model.JobApplication
import kotlinx.coroutines.flow.Flow

interface JobApplicationRepository {
    fun getAllApplications(): Flow<List<JobApplication>>
    fun getApplicationById(id: String): Flow<JobApplication?>
    suspend fun insertApplication(application: JobApplication)
    suspend fun updateApplication(application: JobApplication)
    suspend fun deleteApplication(id: String)
}
```

### 3.3 — Crear Use Cases (4 archivos)

Ruta base: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/domain/usecase/`

**GetAllApplicationsUseCase.kt:**
```kotlin
package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow

class GetAllApplicationsUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(): Flow<List<JobApplication>> = repository.getAllApplications()
}
```

**GetApplicationByIdUseCase.kt:**
```kotlin
package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow

class GetApplicationByIdUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(id: String): Flow<JobApplication?> = repository.getApplicationById(id)
}
```

**SaveApplicationUseCase.kt:**
```kotlin
package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository

class SaveApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(application: JobApplication) {
        repository.insertApplication(application)
    }
}
```

**DeleteApplicationUseCase.kt:**
```kotlin
package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.repository.JobApplicationRepository

class DeleteApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(id: String) = repository.deleteApplication(id)
}
```

---

## FASE 4: DATA LAYER (shared/commonMain + platform)

### 4.1 — DatabaseDriverFactory (expect)

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/data/local/DatabaseDriverFactory.kt`

```kotlin
package com.gsoft.jobapplications.data.local

import app.cash.sqldelight.db.SqlDriver

expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
```

### 4.2 — DatabaseDriverFactory (Android actual)

Ruta: `shared/src/androidMain/kotlin/com/gsoft/jobapplications/data/local/DatabaseDriverFactory.android.kt`

```kotlin
package com.gsoft.jobapplications.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = JobApplicationsDatabase.Schema,
            context = context,
            name = "jobapplications.db"
        )
    }
}
```

### 4.3 — DatabaseDriverFactory (iOS actual)

Ruta: `shared/src/iosMain/kotlin/com/gsoft/jobapplications/data/local/DatabaseDriverFactory.ios.kt`

```kotlin
package com.gsoft.jobapplications.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = JobApplicationsDatabase.Schema,
            name = "jobapplications.db"
        )
    }
}
```

### 4.4 — Mapper

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/data/mapper/JobApplicationMapper.kt`

Implementar dos funciones de extensión:
- `JobApplicationEntity.toDomain(): JobApplication` — mapea la entidad generada por SQLDelight al modelo de dominio
- `JobApplication.toEntity(): JobApplicationEntity` — NO necesario ya que usamos INSERT con parámetros individuales

El mapper es simple porque SQLDelight ya maneja `INTEGER AS Boolean` automáticamente. Solo necesitas mapear los nombres de columna (snake_case) a las propiedades del domain model (camelCase):
- `is_staff_augmentation` → `isStaffAugmentation`
- `contract_type` → `contractType`
- etc.

### 4.5 — Repository Implementation

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/data/repository/JobApplicationRepositoryImpl.kt`

```kotlin
package com.gsoft.jobapplications.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.gsoft.jobapplications.data.local.JobApplicationsDatabase
import com.gsoft.jobapplications.data.mapper.toDomain
import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class JobApplicationRepositoryImpl(
    database: JobApplicationsDatabase
) : JobApplicationRepository {

    private val queries = database.jobApplicationQueries

    override fun getAllApplications(): Flow<List<JobApplication>> {
        return queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getApplicationById(id: String): Flow<JobApplication?> {
        return queries.selectById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }
    }

    override suspend fun insertApplication(application: JobApplication) {
        queries.insertApplication(
            id = application.id,
            company = application.company,
            is_staff_augmentation = application.isStaffAugmentation,
            payment = application.payment,
            contract_type = application.contractType,
            duration = application.duration,
            recruiter = application.recruiter,
            was_screening_done = application.wasScreeningDone,
            was_technical_done = application.wasTechnicalDone,
            was_fit_done = application.wasFitDone,
            is_offer_made = application.isOfferMade,
            last_contact_date = application.lastContactDate,
            initial_contact_date = application.initialContactDate,
            pto = application.pto,
            holidays = application.holidays,
            is_priority = application.isPriority,
            is_active = application.isActive
        )
    }

    override suspend fun updateApplication(application: JobApplication) {
        insertApplication(application) // INSERT OR REPLACE
    }

    override suspend fun deleteApplication(id: String) {
        queries.deleteById(id)
    }
}
```

---

## FASE 5: PRESENTATION LAYER (shared/commonMain)

### 5.1 — UI States

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/presentation/state/JobListUiState.kt`

```kotlin
package com.gsoft.jobapplications.presentation.state

import com.gsoft.jobapplications.domain.model.JobApplication

sealed class JobListUiState {
    data object Loading : JobListUiState()
    data class Success(val applications: List<JobApplication>) : JobListUiState()
    data class Error(val message: String) : JobListUiState()
}
```

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/presentation/state/JobFormUiState.kt`

```kotlin
package com.gsoft.jobapplications.presentation.state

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

### 5.2 — ViewModels

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/presentation/viewmodel/JobListViewModel.kt`

Implementar:
- Hereda de `androidx.lifecycle.ViewModel`
- Inyecta `GetAllApplicationsUseCase` y `DeleteApplicationUseCase`
- En `init`, llama a `loadApplications()` que colecta el Flow del use case y emite a `_uiState`
- `fun deleteApplication(id: String)` lanza una coroutine en `viewModelScope` para eliminar
- Maneja errores con try/catch y emite `JobListUiState.Error`

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/presentation/viewmodel/JobFormViewModel.kt`

Implementar:
- Hereda de `androidx.lifecycle.ViewModel`
- Inyecta `GetApplicationByIdUseCase` y `SaveApplicationUseCase`
- `fun loadApplication(id: String?)` — si id no es null, colecta el Flow y llena el state. Si es null, genera un nuevo UUID y marca `isEditing = false`
- `fun updateField(updater: (JobFormUiState) -> JobFormUiState)` — actualiza el state con `_uiState.update(updater)`
- `fun saveApplication()` — valida que `company` no esté vacío, mapea UiState a domain model, llama al use case, marca `isSaved = true`
- Generar UUID: usa `kotlin.uuid.Uuid.random().toString()` (disponible en Kotlin 2.x) o bien `kotlinx.datetime.Clock.System.now().toEpochMilliseconds().toString()` como fallback simple

---

## FASE 6: DEPENDENCY INJECTION (Koin)

### 6.1 — Shared Koin Module

Ruta: `shared/src/commonMain/kotlin/com/gsoft/jobapplications/di/SharedModule.kt`

```kotlin
package com.gsoft.jobapplications.di

import com.gsoft.jobapplications.data.local.JobApplicationsDatabase
import com.gsoft.jobapplications.data.repository.JobApplicationRepositoryImpl
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import com.gsoft.jobapplications.domain.usecase.*
import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.dsl.bind

val sharedModule = module {
    single { JobApplicationsDatabase(get()) }
    singleOf(::JobApplicationRepositoryImpl) bind JobApplicationRepository::class

    factoryOf(::GetAllApplicationsUseCase)
    factoryOf(::GetApplicationByIdUseCase)
    factoryOf(::SaveApplicationUseCase)
    factoryOf(::DeleteApplicationUseCase)

    factory { JobListViewModel(get(), get()) }
    factory { JobFormViewModel(get(), get()) }
}
```

### 6.2 — Android Koin Setup

Ruta: `composeApp/src/androidMain/kotlin/com/gsoft/jobapplications/di/AndroidModule.kt`

```kotlin
package com.gsoft.jobapplications.di

import com.gsoft.jobapplications.data.local.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single { DatabaseDriverFactory(androidContext()).createDriver() }
}
```

Modificar `MainActivity.kt` para inicializar Koin:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}
```

Crear una `Application` class o inicializar Koin en `MainActivity` (preferir `Application` class):

```kotlin
// composeApp/src/androidMain/.../JobApplicationsApp.kt
package com.gsoft.jobapplications

import android.app.Application
import com.gsoft.jobapplications.di.androidModule
import com.gsoft.jobapplications.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JobApplicationsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JobApplicationsApp)
            modules(sharedModule, androidModule)
        }
    }
}
```

IMPORTANTE: Registrar `JobApplicationsApp` en `AndroidManifest.xml`:
```xml
<application android:name=".JobApplicationsApp" ...>
```

### 6.3 — iOS Koin Helper

Ruta: `shared/src/iosMain/kotlin/com/gsoft/jobapplications/di/KoinIOS.kt`

```kotlin
package com.gsoft.jobapplications.di

import com.gsoft.jobapplications.data.local.DatabaseDriverFactory
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun initKoinIOS() {
    startKoin {
        modules(
            sharedModule,
            module {
                single { DatabaseDriverFactory().createDriver() }
            }
        )
    }
}
```

Llamar desde `iOSApp.swift` en el `init()`:

```swift
import Shared

@main
struct iOSApp: App {
    init() {
        KoinIOSKt.doInitKoinIOS()
    }
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

---

## FASE 7: ANDROID UI (Jetpack Compose)

### 7.1 — App.kt (Reescribir completamente)

Ruta: `composeApp/src/androidMain/kotlin/com/gsoft/jobapplications/App.kt`

Implementar `NavHost` con dos rutas:
- `"list"` → `JobListScreen` (startDestination)
- `"form/{applicationId}"` → `JobFormScreen` (applicationId es argumento opcional, nullable)

Usar `NavType.StringType` con nullable para `applicationId`. Si es null = crear, si tiene valor = editar.

Envuelto en `MaterialTheme {}`.

### 7.2 — JobListScreen

Ruta: `composeApp/src/androidMain/kotlin/com/gsoft/jobapplications/ui/screen/JobListScreen.kt`

Implementar:
- Recibe `navController: NavController`
- Obtiene `JobListViewModel` de Koin: `val viewModel: JobListViewModel = koinViewModel()` (o bien usar `remember { get<JobListViewModel>() }` y colectar manualmente)
- Observa `viewModel.uiState.collectAsState()`
- `Scaffold` con:
  - `TopAppBar` con título "Job Applications"
  - `FloatingActionButton` que navega a `"form/new"` (o ruta sin id)
- Body:
  - Si `Loading` → `CircularProgressIndicator` centrado
  - Si `Success` → `LazyColumn` con items de `JobApplicationCard`
  - Si `Error` → `Text` con mensaje de error
- Cada item muestra: company, payment, contractType, isPriority (icono estrella), isActive (badge)
- Cada item tiene botón de eliminar (IconButton con icono Delete)
- Tap en item navega a `"form/{application.id}"`

### 7.3 — JobApplicationCard

Ruta: `composeApp/src/androidMain/kotlin/com/gsoft/jobapplications/ui/component/JobApplicationCard.kt`

Composable que recibe:
- `application: JobApplication`
- `onDelete: () -> Unit`
- `onClick: () -> Unit`

Implementar un `Card` de Material3 con:
- Row principal con company name (bold), spacer, priority icon
- Subtitle row con payment y contractType
- Row con chips/badges para el status de entrevistas (screening, technical, fit)
- Delete icon button

### 7.4 — JobFormScreen

Ruta: `composeApp/src/androidMain/kotlin/com/gsoft/jobapplications/ui/screen/JobFormScreen.kt`

Implementar:
- Recibe `navController: NavController` y `applicationId: String?`
- Obtiene `JobFormViewModel` de Koin
- En `LaunchedEffect`, llama `viewModel.loadApplication(applicationId)`
- Observa `viewModel.uiState.collectAsState()`
- Si `isSaved` → navega back con `navController.popBackStack()`
- `Scaffold` con:
  - `TopAppBar` con título dinámico ("Nueva Aplicación" / "Editar Aplicación")
  - Save button en top bar (o FAB)
- Body: `Column` con scroll dentro de un `LazyColumn` o `Column + verticalScroll`:
  - `OutlinedTextField` para: company, payment, contractType, duration, recruiter, pto, holidays
  - `Switch`/`Checkbox` para: isStaffAugmentation, wasScreeningDone, wasTechnicalDone, wasFitDone, isOfferMade, isPriority, isActive
  - Campos de fecha para lastContactDate e initialContactDate (usar `OutlinedTextField` con formato de fecha, o un simple text field con placeholder "YYYY-MM-DD")

Cada campo llama `viewModel.updateField { it.copy(company = newValue) }` etc.

---

## FASE 8: iOS UI (SwiftUI)

### 8.1 — FlowObserver (Swift helper)

Ruta: `iosApp/iosApp/Util/FlowObserver.swift`

```swift
import Shared
import Combine

class FlowObserver<T>: ObservableObject {
    @Published var value: T
    private var cancellable: Shared.Cancellable?

    init(flow: FlowWrapper<T>, initial: T) {
        self.value = initial
        self.cancellable = flow.collect(
            onEach: { [weak self] value in
                DispatchQueue.main.async {
                    self?.value = value as! T
                }
            },
            onComplete: {},
            onError: { error in
                print("Flow error: \(error)")
            }
        )
    }

    deinit {
        cancellable?.cancel()
    }
}
```

NOTA: Esto requiere el `FlowWrapper` en el módulo shared (iosMain). Implementar en:

`shared/src/iosMain/kotlin/com/gsoft/jobapplications/util/FlowWrapper.kt`

```kotlin
package com.gsoft.jobapplications.util

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow

interface Cancellable {
    fun cancel()
}

class FlowWrapper<T>(private val flow: Flow<T>) {
    fun collect(
        onEach: (T) -> Unit,
        onComplete: () -> Unit,
        onError: (Throwable) -> Unit
    ): Cancellable {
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
            override fun cancel() {
                scope.cancel()
            }
        }
    }
}
```

También necesitas exponer los ViewModels y sus StateFlows como FlowWrappers para iOS. Crear un helper:

`shared/src/iosMain/kotlin/com/gsoft/jobapplications/util/ViewModelHelper.kt`

```kotlin
package com.gsoft.jobapplications.util

import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class ViewModelHelper : KoinComponent {
    fun getJobListViewModel(): JobListViewModel = get()
    fun getJobFormViewModel(): JobFormViewModel = get()
}

fun <T> JobListViewModel.observeUiState(): FlowWrapper<T> {
    @Suppress("UNCHECKED_CAST")
    return FlowWrapper(this.uiState as kotlinx.coroutines.flow.Flow<T>)
}
```

### 8.2 — ContentView.swift (Reescribir)

```swift
import SwiftUI
import Shared

struct ContentView: View {
    var body: some View {
        NavigationStack {
            JobListView()
        }
    }
}
```

### 8.3 — JobListView.swift

Ruta: `iosApp/iosApp/View/JobListView.swift`

Implementar:
- Obtener el ViewModel via `ViewModelHelper().getJobListViewModel()`
- Observar el StateFlow usando `FlowObserver`
- `NavigationStack` con `List` de aplicaciones
- Cada row muestra: company, payment, status
- Swipe to delete
- Toolbar button "+" para crear nueva
- NavigationLink a `JobFormView(applicationId:)` para editar

### 8.4 — JobFormView.swift

Ruta: `iosApp/iosApp/View/JobFormView.swift`

Implementar:
- Recibe `applicationId: String?`
- Obtiene `JobFormViewModel`
- `Form` con secciones:
  - Sección "Información General": company, payment, contractType, duration, recruiter
  - Sección "Staff Augmentation": toggle isStaffAugmentation
  - Sección "Estado de Entrevistas": toggles para screening, technical, fit, offer
  - Sección "Beneficios": pto, holidays
  - Sección "Fechas": lastContactDate, initialContactDate
  - Sección "Estado": toggles isPriority, isActive
- Navigation bar button "Guardar"

### 8.5 — JobApplicationRow.swift

Ruta: `iosApp/iosApp/Component/JobApplicationRow.swift`

Componente SwiftUI para cada fila en la lista.

---

## FASE 9: LIMPIEZA

### 9.1 — Eliminar archivos del template

Eliminar estos archivos que ya no se necesitan:
- `shared/src/commonMain/kotlin/com/gsoft/jobapplications/Greeting.kt`
- `shared/src/commonMain/kotlin/com/gsoft/jobapplications/Platform.kt`
- `shared/src/androidMain/kotlin/com/gsoft/jobapplications/Platform.android.kt`
- `shared/src/iosMain/kotlin/com/gsoft/jobapplications/Platform.ios.kt`
- `shared/src/commonTest/kotlin/com/gsoft/jobapplications/SharedCommonTest.kt` (o actualizar)

### 9.2 — AndroidManifest.xml

Asegurarse de que el `AndroidManifest.xml` tenga:
```xml
<application android:name=".JobApplicationsApp">
```

---

## REGLAS CRÍTICAS PARA LA IMPLEMENTACIÓN

1. **Construir en orden de fases** — no saltar fases. Cada fase depende de la anterior.
2. **Hacer Gradle sync después de Fase 1** para verificar que compila.
3. **Hacer build después de Fase 2** para que SQLDelight genere las clases.
4. **No inventar dependencias** — usar SOLO las versiones del catálogo.
5. **Package name es `com.gsoft.jobapplications`** en todo momento.
6. **El SQLDelight database name es `JobApplicationsDatabase`** — usado en el gradle config y en el código.
7. **Los queries de SQLDelight generan una clase `JobApplicationQueries`** — referir a ella como `database.jobApplicationQueries`.
8. **No compartir UI** — Compose es SOLO para Android, SwiftUI es SOLO para iOS. Solo ViewModels y lógica de negocio se comparten.
9. **StateFlow, no LiveData** — usar `MutableStateFlow` y `StateFlow` en los ViewModels.
10. **Koin, no Hilt/Dagger** — inyección de dependencias con Koin exclusivamente.
11. **Mantener el código limpio y production-ready** — sin TODOs, sin código comentado, sin hardcoded strings en la UI (excepto los labels que son aceptables para un MVP).
12. **Manejar errores** — try/catch en los ViewModels, estados de Error en la UI.

---

## VERIFICACIÓN FINAL

Después de implementar todo, verifica que:

- [ ] `./gradlew :shared:build` compila sin errores
- [ ] `./gradlew :composeApp:assembleDebug` genera APK
- [ ] La app Android muestra lista vacía al inicio
- [ ] Se puede crear una nueva aplicación y aparece en la lista
- [ ] Se puede editar una aplicación existente
- [ ] Se puede eliminar una aplicación
- [ ] Los datos persisten al cerrar y abrir la app
- [ ] El iOS project compila en Xcode (requiere Mac con Xcode instalado)
