# Complete Data Flow Documentation - Lessons Feature

## Overview
This document describes the complete data flow from JSON API response to UI display in the Lessons feature, following MVVM + Clean Architecture principles.

---

## Architecture Layers

```
┌─────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                        │
│  (UI Components, ViewModels, Adapters, State Management)        │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                          DOMAIN LAYER                            │
│     (Business Logic, UseCases, Repository Interfaces,           │
│                    Domain Entities)                              │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                           DATA LAYER                             │
│  (Repository Implementation, Data Sources, DTOs, Mappers)       │
└─────────────────────────────────────────────────────────────────┘
                              ↕
┌─────────────────────────────────────────────────────────────────┐
│                         NETWORK LAYER                            │
│         (Retrofit, OkHttp, API Services, Interceptors)          │
└─────────────────────────────────────────────────────────────────┘
```

---

## Complete Data Flow (Step-by-Step)

### Phase 1: Network Configuration & Dependency Injection

#### 1.1 Network Module Setup (`NetworkModule.kt`)
**Location:** `core/di/NetworkModule.kt`

**Purpose:** Provides singleton instances of networking components

**Components Provided:**
- **HttpLoggingInterceptor:** Logs HTTP request/response (BODY level)
- **OkHttpClient:** Configured with:
  - Logging interceptor
  - Timeouts: 30s (connect, read, write)
- **Retrofit:** Configured with:
  - Base URL: `https://v2.heyjapan.net/`
  - OkHttpClient
  - Gson converter for JSON serialization
- **LessonsApiService:** Retrofit service interface

```kotlin
BASE_URL = "https://v2.heyjapan.net/"
Endpoint = "lessons/listLessons"
Full URL = "https://v2.heyjapan.net/lessons/listLessons"
```

#### 1.2 Repository Binding (`RepositoryModule.kt`)
**Location:** `core/di/RepositoryModule.kt`

**Purpose:** Binds repository interface to implementation

```kotlin
LessonsRepository (interface) ← LessonsRepositoryImpl (implementation)
```

#### 1.3 Dispatcher Module (`DispatcherModule.kt`)
**Purpose:** Provides coroutine dispatchers for background work
- `@IoDispatcher` → `Dispatchers.IO` for network/database operations

---

### Phase 2: UI Initialization & User Action

#### 2.1 Fragment Creation (`LessonsFragment.kt`)
**Location:** `feature/lessons/presentation/ui/LessonsFragment.kt`

**Lifecycle Flow:**
1. **onCreate/onCreateView:**
   - ViewBinding inflated (`FragmentLessonsBinding`)
   - ViewModel injected via Hilt (`@AndroidEntryPoint`)
   
2. **onViewCreated:**
   ```kotlin
   setupRecyclerView()        // Configure RecyclerView with adapter
   observeUiState()           // Start observing ViewModel state
   observeNavigationEvents()  // Listen for navigation events
   viewModel.loadLessons()    // Trigger data loading
   ```

**RecyclerView Setup:**
```kotlin
RecyclerView (Vertical)
  └── LessonRowsAdapter (Displays rows)
        └── For each row: RecyclerView (Horizontal)
              └── LessonIconAdapter (Displays individual lessons)
```

---

### Phase 3: ViewModel & Business Logic Orchestration

#### 3.1 ViewModel Triggers UseCase (`LessonsViewModel.kt`)
**Location:** `feature/lessons/presentation/viewmodel/LessonsViewModel.kt`

**Flow:**
```kotlin
loadLessons(language = "en")
  ↓
  _uiState.value = LessonsUiState.Loading  // Emit loading state
  ↓
  viewModelScope.launch {  // Launch coroutine in viewModelScope
    getLessonsUseCase(language)  // Call UseCase
      .onSuccess { rows →
        _uiState.value = LessonsUiState.Success(rows)
      }
      .onFailure { exception →
        _uiState.value = LessonsUiState.Error(message)
      }
  }
```

**State Management:**
- Uses `StateFlow<LessonsUiState>` for reactive state
- Three states defined in `LessonsUiState.kt`:
  - `Loading`: Initial/loading state
  - `Success(rows: List<LessonRow>)`: Contains data
  - `Error(message: String)`: Error information

---

### Phase 4: Domain Layer Processing

#### 4.1 UseCase Execution (`GetLessonsUseCase.kt`)
**Location:** `feature/lessons/domain/usecases/GetLessonsUseCase.kt`

**Purpose:** Business logic orchestration (though simple in this case)

```kotlin
suspend operator fun invoke(language: String = "en"): Result<List<LessonRow>> {
    return repository.getLessons(language)
}
```

**Domain Entities Used:**
- `LessonRow`: Groups lessons by row index
  ```kotlin
  data class LessonRow(
      val rowIndex: Int,
      val lessons: List<Lesson>
  )
  ```
  
- `Lesson`: Individual lesson entity
  ```kotlin
  data class Lesson(
      val id: String,
      val name: String,
      val iconUrl: String?,
      val rowIndex: Int,
      val displayType: LessonDisplayType
  )
  ```
  
- `LessonDisplayType`: Enum for lesson types
  ```kotlin
  enum class LessonDisplayType {
      LESSON,  // Regular lesson
      TEST     // Review/test
  }
  ```

---

### Phase 5: Data Layer - Repository & Data Fetching

#### 5.1 Repository Implementation (`LessonsRepositoryImpl.kt`)
**Location:** `feature/lessons/data/repositories/LessonsRepositoryImpl.kt`

**Responsibilities:**
1. Coordinate data fetching
2. Switch to IO thread
3. Transform DTOs to domain entities
4. Group lessons by row
5. Handle errors

**Detailed Flow:**
```kotlin
getLessons(language: String): Result<List<LessonRow>>
  ↓
  withContext(ioDispatcher) {  // Switch to IO thread
    try {
      // Step 1: Fetch from network
      val response = remoteDataSource.fetchLessons(language)
      
      // Step 2: Map DTOs to Entities (with filtering)
      val lessons = response.lessons
        ?.mapNotNull { it.toEntity() }  // Null items filtered out
        ?: emptyList()
      
      // Step 3: Group by rowIndex
      val groupedLessons = lessons
        .groupBy { it.rowIndex }
        .map { (rowIndex, lessonsInRow) →
          LessonRow(rowIndex = rowIndex, lessons = lessonsInRow)
        }
        .sortedBy { it.rowIndex }  // Sort rows by index
      
      Result.success(groupedLessons)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
```

---

### Phase 6: Remote Data Source & Network Request

#### 6.1 Remote Data Source (`LessonsRemoteDataSource.kt`)
**Location:** `feature/lessons/data/datasources/remote/LessonsRemoteDataSource.kt`

**Purpose:** Execute API calls (CRUD operations only)

```kotlin
suspend fun fetchLessons(language: String): LessonsResponse {
    val request = LessonsRequest(
        language = language,
        type = listOf("lesson", "test")  // Fetch both types
    )
    return apiService.listLessons(request)
}
```

#### 6.2 API Service Interface (`LessonsApiService.kt`)
**Location:** `feature/lessons/data/datasources/remote/LessonsApiService.kt`

**Retrofit Interface:**
```kotlin
@POST("lessons/listLessons")
suspend fun listLessons(@Body request: LessonsRequest): LessonsResponse

data class LessonsRequest(
    val language: String,
    val type: List<String> = listOf("lesson")
)
```

**HTTP Request Details:**
- **Method:** POST
- **Endpoint:** `lessons/listLessons`
- **Full URL:** `https://v2.heyjapan.net/lessons/listLessons`
- **Request Body (JSON):**
  ```json
  {
    "language": "en",
    "type": ["lesson", "test"]
  }
  ```

---

### Phase 7: JSON Response & Deserialization

#### 7.1 JSON Response Structure
**Actual API Response (Example):**
```json
{
  "Lessons": [
    {
      "id": "lesson_001",
      "id_count_lesson": 1,
      "lesson_name": "Introduction",
      "type": "lesson",
      "icon_show": "https://example.com/icon1.png",
      "index_map": 0
    },
    {
      "id": "lesson_002",
      "id_count_lesson": 2,
      "lesson_name": "Basics",
      "type": "lesson",
      "icon_show": "https://example.com/icon2.png",
      "index_map": 0
    },
    {
      "id": "",
      "id_count_lesson": null,
      "lesson_name": null,
      "type": "test",
      "icon_show": null,
      "index_map": 0
    },
    {
      "id": "lesson_003",
      "id_count_lesson": 3,
      "lesson_name": "Advanced",
      "type": "lesson",
      "icon_show": "https://example.com/icon3.png",
      "index_map": 1
    }
  ]
}
```

#### 7.2 DTO Models (`LessonsResponse.kt`, `LessonDto.kt`)
**Location:** `feature/lessons/data/models/`

**LessonsResponse (Wrapper DTO):**
```kotlin
data class LessonsResponse(
    @SerializedName("Lessons")
    val lessons: List<LessonDto>?
)
```

**LessonDto (Individual Item DTO):**
```kotlin
data class LessonDto(
    @SerializedName("id") val id: String?,
    @SerializedName("id_count_lesson") val idCountLesson: Int?,
    @SerializedName("lesson_name") val lessonName: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("icon_show") val iconShow: String?,
    @SerializedName("index_map") val indexMap: Int?
)
```

**Gson Deserialization:**
- `@SerializedName` maps JSON keys to Kotlin properties
- Nullable types handle missing/null values
- Retrofit + Gson automatically deserializes JSON → DTOs

---

### Phase 8: Data Transformation (DTO → Entity)

#### 8.1 Mapper Function (`LessonMapper.kt`)
**Location:** `feature/lessons/data/models/LessonMapper.kt`

**Purpose:** Transform data layer DTOs to domain entities

```kotlin
fun LessonDto.toEntity(): Lesson? {
    // Validation: indexMap is required
    if (indexMap == null) return null
    
    return when (type) {
        "lesson" -> {
            // Lesson type: id and name required
            if (id == null || lessonName == null) return null
            
            Lesson(
                id = id,
                name = lessonName,
                iconUrl = iconShow,
                rowIndex = indexMap,
                displayType = LessonDisplayType.LESSON
            )
        }
        
        "test" -> {
            // Test type: generate ID if missing
            val testId = id?.takeIf { it.isNotBlank() } ?: "test_$indexMap"
            
            Lesson(
                id = testId,
                name = "Review",
                iconUrl = null,
                rowIndex = indexMap,
                displayType = LessonDisplayType.TEST
            )
        }
        
        else -> null  // Unknown types filtered out
    }
}
```

**Transformation Rules:**
1. **Validation:** Filter out incomplete data
2. **Type Handling:** Different logic for "lesson" vs "test"
3. **Default Values:** Generate missing data (e.g., test IDs)
4. **Mapping:** DTO fields → Entity fields

**Example Transformation:**

**Input DTO:**
```kotlin
LessonDto(
    id = "lesson_001",
    idCountLesson = 1,
    lessonName = "Introduction",
    type = "lesson",
    iconShow = "https://example.com/icon1.png",
    indexMap = 0
)
```

**Output Entity:**
```kotlin
Lesson(
    id = "lesson_001",
    name = "Introduction",
    iconUrl = "https://example.com/icon1.png",
    rowIndex = 0,
    displayType = LessonDisplayType.LESSON
)
```

---

### Phase 9: Data Grouping & Sorting

#### 9.1 Grouping by Row Index (in Repository)

**Before Grouping (Flat List):**
```kotlin
List<Lesson> = [
    Lesson(id="l1", rowIndex=0, ...),
    Lesson(id="l2", rowIndex=0, ...),
    Lesson(id="test_0", rowIndex=0, ...),
    Lesson(id="l3", rowIndex=1, ...),
    Lesson(id="l4", rowIndex=1, ...)
]
```

**After Grouping (Nested Structure):**
```kotlin
List<LessonRow> = [
    LessonRow(rowIndex=0, lessons=[
        Lesson(id="l1", ...),
        Lesson(id="l2", ...),
        Lesson(id="test_0", ...)
    ]),
    LessonRow(rowIndex=1, lessons=[
        Lesson(id="l3", ...),
        Lesson(id="l4", ...)
    ])
]
```

**Grouping Code:**
```kotlin
val groupedLessons = lessons
    .groupBy { it.rowIndex }          // Group by row
    .map { (rowIndex, lessonsInRow) →
        LessonRow(rowIndex = rowIndex, lessons = lessonsInRow)
    }
    .sortedBy { it.rowIndex }         // Sort rows ascending
```

---

### Phase 10: State Emission & UI Observation

#### 10.1 ViewModel Emits Success State

```kotlin
// In ViewModel
_uiState.value = LessonsUiState.Success(rows = groupedLessons)

// StateFlow emits to all collectors
```

#### 10.2 Fragment Observes State (`LessonsFragment.kt`)

```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect { state →
            when (state) {
                is LessonsUiState.Loading → {
                    // Show progress bar, hide content & error
                    binding.progressBar.visibility = View.VISIBLE
                    binding.recyclerLessonRows.visibility = View.GONE
                    binding.layoutError.visibility = View.GONE
                }
                
                is LessonsUiState.Success → {
                    // Show content, hide progress & error
                    binding.progressBar.visibility = View.GONE
                    binding.recyclerLessonRows.visibility = View.VISIBLE
                    binding.layoutError.visibility = View.GONE
                    
                    // Submit data to adapter
                    rowsAdapter.submitList(state.rows)
                }
                
                is LessonsUiState.Error → {
                    // Show error, hide progress & content
                    binding.progressBar.visibility = View.GONE
                    binding.recyclerLessonRows.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.textError.text = state.message
                }
            }
        }
    }
}
```

**Lifecycle Safety:**
- `repeatOnLifecycle(STARTED)`: Collects only when fragment is visible
- `viewLifecycleOwner`: Tied to view lifecycle (prevents memory leaks)

---

### Phase 11: RecyclerView Rendering (Nested Adapters)

#### 11.1 Outer Adapter - Rows (`LessonRowsAdapter.kt`)
**Location:** `feature/lessons/presentation/adapter/LessonRowsAdapter.kt`

**Purpose:** Display vertical list of lesson rows

**Structure:**
```kotlin
ListAdapter<LessonRow, RowViewHolder>
  ↓
  RowViewHolder
    ↓ contains
    Horizontal RecyclerView (for lessons in that row)
      ↓ uses
      LessonIconAdapter
```

**Key Features:**
1. **DiffUtil:** Efficient list updates (only changed items re-rendered)
2. **ViewHolder Recycling:** Memory efficient
3. **Nested RecyclerView:** Each row has its own horizontal RecyclerView
4. **LinearSnapHelper:** Smooth snapping when scrolling
5. **CenteringItemDecoration:** Centers items with equal spacing

**Binding Flow:**
```kotlin
onBindViewHolder(holder, position) {
    val lessonRow = getItem(position)
    holder.bind(lessonRow)  // Pass row data
      ↓
    lessonIconAdapter.submitList(lessonRow.lessons) {
        // After layout, refresh decorations for centering
        recyclerView.post {
            recyclerView.invalidateItemDecorations()
        }
    }
}
```

#### 11.2 Inner Adapter - Lesson Icons (`LessonIconAdapter.kt`)
**Location:** `feature/lessons/presentation/adapter/LessonIconAdapter.kt`

**Purpose:** Display horizontal list of lesson icons in a row

**Multi-ViewType Adapter:**
- `VIEW_TYPE_LESSON` (1): Regular lesson with icon
- `VIEW_TYPE_TEST` (2): Test/review item

**ViewHolder Selection:**
```kotlin
getItemViewType(position) {
    return when (getItem(position).displayType) {
        LessonDisplayType.LESSON → VIEW_TYPE_LESSON
        LessonDisplayType.TEST → VIEW_TYPE_TEST
    }
}
```

**Dynamic Sizing:**
```kotlin
// Calculate item width (3 items per screen)
val screenWidthPx = displayMetrics.widthPixels
val totalPaddingPx = (24dp * density)
val totalSpacingPx = (8dp * 2 * density)  // 2 gaps for 3 items
val availableWidth = screenWidthPx - totalPaddingPx - totalSpacingPx
val itemWidth = availableWidth / 3
```

**LessonViewHolder (Regular Lesson):**
```kotlin
fun bind(lesson: Lesson) {
    binding.textLessonName.text = lesson.name
    
    // Load image with Coil library
    binding.imageLessonIcon.load(lesson.iconUrl) {
        crossfade(true)                          // Smooth transition
        placeholder(R.drawable.ic_placeholder)   // While loading
        error(R.drawable.ic_placeholder)         // On error
    }
    
    // Click listener
    binding.root.setOnClickListener {
        onLessonClick(lesson)  // Callback to fragment
    }
}
```

**TestViewHolder (Test/Review Item):**
```kotlin
fun bind(lesson: Lesson) {
    // Wider than lessons (1.2x width)
    // Different layout (no icon, special design)
    binding.root.setOnClickListener {
        onLessonClick(lesson)
    }
}
```

---

### Phase 12: User Interaction & Navigation

#### 12.1 Lesson Click Handling

**Click Flow:**
```kotlin
User Clicks Lesson Icon
  ↓
LessonIconAdapter.onLessonClick(lesson)
  ↓
LessonRowsAdapter.onLessonClick(lesson)
  ↓
LessonsFragment lambda callback
  ↓
sharedViewModel.selectLesson(
    LessonDisplayData(
        id = lesson.id,
        name = lesson.name,
        iconUrl = lesson.iconUrl
    )
)
  ↓
Navigation Event Triggered
```

**SharedNavigationViewModel:**
- Shares data between fragments
- Triggers navigation events
- Centralized navigation logic

---

## Complete Data Flow Summary

### Data Transformation Pipeline

```
JSON Response
    ↓ (Gson Deserialization)
LessonsResponse (DTO)
    ↓ (List of)
LessonDto (DTO)
    ↓ (Mapper: toEntity())
Lesson (Domain Entity)
    ↓ (Grouping by rowIndex)
List<LessonRow> (Domain Entity)
    ↓ (Wrapped in Result)
Result<List<LessonRow>>
    ↓ (UseCase returns)
Result to ViewModel
    ↓ (State Emission)
LessonsUiState.Success(rows)
    ↓ (StateFlow Collection)
Fragment Observes
    ↓ (Adapter Submission)
LessonRowsAdapter.submitList(rows)
    ↓ (ViewHolder Binding)
LessonIconAdapter displays items
    ↓ (Image Loading)
Coil loads images from URLs
    ↓
UI Rendered
```

---

## Threading & Coroutines

### Thread Switching Flow

```
Main Thread (UI)
    ↓
Fragment.viewModel.loadLessons()
    ↓
ViewModel.viewModelScope.launch (Main Thread)
    ↓
UseCase.invoke() (Main Thread)
    ↓
Repository.getLessons() (Main Thread)
    ↓
withContext(ioDispatcher) → SWITCHES TO IO THREAD
    ↓
Network Call (IO Thread)
    ↓
JSON Parsing (IO Thread)
    ↓
Mapping & Grouping (IO Thread)
    ↓
Result.success(data)
    ↓
Return to Main Thread (automatic)
    ↓
ViewModel emits state (Main Thread)
    ↓
Fragment collects state (Main Thread)
    ↓
UI Update (Main Thread)
```

**Key Points:**
- **viewModelScope:** Lifecycle-aware coroutine scope
- **@IoDispatcher:** Hilt-provided IO dispatcher
- **withContext:** Explicit thread switching
- **Automatic switching back:** Coroutines return to calling context

---

## Error Handling Flow

### Error Propagation

```
Network Error (e.g., timeout, no connection)
    ↓
apiService.listLessons() throws Exception
    ↓
Caught in Repository try-catch
    ↓
Result.failure(exception)
    ↓
Returned to UseCase
    ↓
Returned to ViewModel
    ↓
ViewModel.onFailure { exception →
    _uiState.value = LessonsUiState.Error(message)
}
    ↓
Fragment observes Error state
    ↓
Show error layout with message
Hide loading & content
Show retry button
```

**User Recovery:**
```
User clicks Retry Button
    ↓
binding.buttonRetry.setOnClickListener {
    viewModel.retry()
}
    ↓
Restarts entire flow from Phase 3
```

---

## Dependency Injection Graph

```
@HiltAndroidApp Application
    ↓
@AndroidEntryPoint LessonsFragment
    ↓
@Inject LessonsViewModel
    ├── @Inject GetLessonsUseCase
    │     └── @Inject LessonsRepository (interface)
    │           ↓ (bound via @Binds)
    │         @Inject LessonsRepositoryImpl
    │           ├── @Inject LessonsRemoteDataSource
    │           │     └── @Inject LessonsApiService
    │           │           └── @Provides Retrofit
    │           │                 └── @Provides OkHttpClient
    │           │                       └── @Provides HttpLoggingInterceptor
    │           └── @IoDispatcher CoroutineDispatcher
    │                 └── @Provides Dispatchers.IO
```

---

## File Structure Reference

```
feature/lessons/
├── data/
│   ├── datasources/
│   │   └── remote/
│   │       ├── LessonsApiService.kt        [API Interface]
│   │       └── LessonsRemoteDataSource.kt  [Data Source]
│   ├── models/
│   │   ├── LessonDto.kt                    [DTO]
│   │   ├── LessonsResponse.kt              [Response DTO]
│   │   └── LessonMapper.kt                 [DTO → Entity]
│   └── repositories/
│       └── LessonsRepositoryImpl.kt        [Repository Impl]
├── domain/
│   ├── entities/
│   │   ├── Lesson.kt                       [Domain Entity]
│   │   ├── LessonRow.kt                    [Domain Entity]
│   │   └── LessonDisplayType.kt            [Enum]
│   ├── repositories/
│   │   └── LessonsRepository.kt            [Repository Interface]
│   └── usecases/
│       └── GetLessonsUseCase.kt            [Business Logic]
└── presentation/
    ├── adapter/
    │   ├── LessonIconAdapter.kt            [Inner Adapter]
    │   └── LessonRowsAdapter.kt            [Outer Adapter]
    ├── ui/
    │   └── LessonsFragment.kt              [UI Component]
    └── viewmodel/
        ├── LessonsViewModel.kt             [State Manager]
        └── LessonsUiState.kt               [State Definition]

core/di/
├── NetworkModule.kt                         [Network DI]
├── RepositoryModule.kt                      [Repository DI]
└── DispatcherModule.kt                      [Coroutine DI]
```

---

## Key Design Patterns Used

### 1. **Clean Architecture**
- Separation of concerns across layers
- Dependency inversion (domain doesn't depend on data)
- Use of interfaces for abstraction

### 2. **MVVM (Model-View-ViewModel)**
- Fragment (View) observes ViewModel
- ViewModel doesn't know about View
- Unidirectional data flow

### 3. **Repository Pattern**
- Single source of truth for data
- Abstracts data sources from business logic
- Coordinates multiple data sources (if needed)

### 4. **UseCase Pattern**
- Encapsulates business logic
- Single responsibility per use case
- Reusable across ViewModels

### 5. **Adapter Pattern**
- RecyclerView adapters for data display
- ViewHolder pattern for view recycling
- DiffUtil for efficient updates

### 6. **Dependency Injection**
- Hilt for compile-time DI
- Constructor injection preferred
- Singleton/scoped instances

### 7. **Reactive Programming**
- StateFlow for reactive state
- Lifecycle-aware collection
- Coroutines for async operations

### 8. **DTO → Entity Mapping**
- Separation of data layer concerns
- Validation during transformation
- Clean domain models

---

## Performance Optimizations

### 1. **RecyclerView Optimization**
- ViewHolder recycling (built-in)
- DiffUtil for minimal updates
- Stable IDs for better tracking
- Nested RecyclerView sharing recycled view pool (potential)

### 2. **Image Loading (Coil)**
- Automatic caching (memory + disk)
- Crossfade animations
- Placeholder/error images
- Lifecycle-aware loading

### 3. **Coroutines**
- Lightweight threads
- Structured concurrency
- Automatic cancellation
- Lifecycle-aware scopes

### 4. **StateFlow**
- Conflated emissions (only latest state)
- Lifecycle-aware collection
- Thread-safe state updates

### 5. **Network**
- Connection pooling (OkHttp)
- Request/response logging (debug only)
- Timeouts configured
- Gson parsing efficiency

---

## Testing Considerations

### Unit Test Targets

**Domain Layer:**
- `GetLessonsUseCase`: Test with fake repository

**Data Layer:**
- `LessonsRepositoryImpl`: Test with fake data source
- `LessonMapper.toEntity()`: Test all mapping scenarios

**Presentation Layer:**
- `LessonsViewModel`: Test state emissions with fake use case

### Integration Test Targets
- `LessonsRemoteDataSource` + `LessonsApiService`: Mock server testing

### UI Test Targets
- `LessonsFragment`: RecyclerView rendering and state changes

---

## Conclusion

This architecture provides:
- ✅ **Separation of Concerns**: Each layer has clear responsibilities
- ✅ **Testability**: Easy to mock and test each component
- ✅ **Maintainability**: Changes isolated to specific layers
- ✅ **Scalability**: Easy to add new features following same pattern
- ✅ **Clean Code**: Readable and well-organized
- ✅ **Performance**: Optimized with modern Android practices
- ✅ **Type Safety**: Kotlin's type system prevents many runtime errors
- ✅ **Reactive UI**: StateFlow ensures UI is always in sync with data

---

**Document Created:** November 17, 2025  
**Project:** TestApp - Lessons Feature  
**Architecture:** MVVM + Clean Architecture + Hilt

