# RecipeApp

## Overview
RecipeApp is a small Kotlin/Android application that fetches a static recipe list from a backend JSON endpoint and displays it in a simple list UI. The code follows a clean separation of concerns across `data`, `domain`, and `ui` layers to keep networking, business logic, and presentation decoupled.

## Application scope (what it does)
- Fetches recipes from the API defined by `ApiService` (`GET recipes.json`) and maps network models (`GetRecipeResponse`) to domain models (`Recipe`).
- Presents a list of recipes with images and basic metadata using `RecipeAdapter` and `RecipeFragment`.
- Handles and surfaces API errors using a centralized `sendRequest` utility and `ApiException`.
- Minimal UI: list, loading indicator, and a retry flow.

## Out of scope / constraints (what it intentionally does not do)
- No user authentication or write operations.
- No persistent offline cache or database synchronization.
- Not optimized for very large data sets (pagination not implemented).
- Targeted as a focused demo app to exercise networking, error handling, and architecture.

## Architectural decisions
- Layered design:
    - `data` layer handles Retrofit calls and maps DTOs to domain models (`RecipeRepositoryImpl`).
    - `domain` layer exposes use cases (`GetRecipeUsecase`) and pure domain models.
    - `ui` layer (`RecipeViewModel`, `RecipeFragment`, `RecipeAdapter`) observes domain results and updates the UI.
- Centralized error handling via `sendRequest` to convert networking exceptions into `ApiException`.
- DI-ready (Hilt annotations present) to make unit testing and swapping implementations easier.

## Testing strategy
Goals:
- Verify business logic, error mapping, and ViewModel UI state changes deterministically.
- Keep UI tests minimal; focus on unit tests for domain and data layers.

Test types implemented:
- Unit tests for repository behavior:
    - `RecipeRepositoryImplTest` verifies successful mapping, empty responses, `HttpException` parsing (backend message & empty body), and network errors (IO/timeout).
- Unit tests for the error wrapper:
    - `SendRequestTest` validates mapping of `HttpException`, `SocketTimeoutException`, `IOException`, and generic exceptions into `ApiException` with correct messages and status codes.
- Unit tests for use case:
    - `GetRecipeUseCaseTest` ensures the use case forwards repository results.
- Unit tests for ViewModel:
    - `RecipeViewModelTest` asserts loading sequence and LiveData updates for both success and failure cases (uses `InstantTaskExecutorRule` and test dispatchers).

Tools & techniques:
- Mocking: `MockK` for coroutine-aware stubbing (`coEvery`).
- Coroutines testing: `kotlinx.coroutines.test` with `runTest` and `StandardTestDispatcher` / `advanceUntilIdle`.
- LiveData testing: `InstantTaskExecutorRule`, observeForever with relaxed mocked `Observer`s to assert emissions.
- Focus on small, deterministic tests that assert logic and state transitions rather than UI rendering.

## How to run tests
- From command line: `./gradlew test`
- In Android Studio: Run unit tests from the `app/src/test` scope or the individual test files.

## Coverage expectations
- Aim to fully cover data and domain layers (error mapping, DTO→domain mapping).
- Target ~80% for critical logic. UI layer should be covered enough to assert state transitions; UI rendering covered via manual checks or UI tests added later if needed.

## Maintenance notes
- When modifying `sendRequest` or `ApiException` semantics, update `SendRequestTest` and `RecipeRepositoryImplTest`.
- When changing mapping logic, update repository tests to assert field-level mapping.
- Keep tests small and fast; prefer unit tests over integration tests for CI speed.

Files referenced by this README:
- `app/src/main/java/.../data/api/ApiService.kt`
- `app/src/main/java/.../data/recipe/RecipeRepositoryImpl.kt`
- `app/src/main/java/.../data/common/sendRequest` (utility)
- `app/src/main/java/.../data/common/ApiException.kt`
- `app/src/test/java/.../SendRequestTest.kt`
- `app/src/test/java/.../RecipeRepositoryImplTest.kt`
- `app/src/test/java/.../RecipeViewModelTest.kt`