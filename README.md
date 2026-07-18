# EVgo - Android Developer Take-Home Test

## 🚀 Project Overview
This project is a Rick and Morty character explorer built as a technical demonstration for EVgo. It showcases modern Android development practices, including Jetpack Compose, XML interoperability, GraphQL networking, and clean architecture.

### 🧩 Key Features
- **Character List**: A paginated list of characters fetched from the Rick and Morty GraphQL API using Jetpack Compose.
- **Filtering**: Real-time search by character name, implemented server-side for efficiency.
- **Detail Screen**: A comprehensive view of character details built using traditional XML layouts and ViewBinding to demonstrate interoperability.
- **State Management**: Robust UI state handling using `StateFlow` and Paging 3.

---

## 📦 Submission Requirements

### 1. Source Code
The project is organized into a clean multi-layer architecture:
- `datasource`: Apollo GraphQL implementation.
- `repository`: Data abstraction layer using Paging 3.
- `mappers`: Layer to transform network models into domain models.
- `model`: UI-agnostic domain models.
- `screens`: UI components separated into `search` (Compose) and `detail` (XML).

### 2. README
#### How to Run
1. Clone the repository.
2. Open the project in **Android Studio Ladybug (or newer)**.
3. Sync the project with Gradle files.
4. Run the `./gradlew generateApolloSources` task (optional, usually runs with build).
5. Build and run the `app` module on an emulator or physical device (API 26+).

#### Assumptions
- The Rick and Morty API is stable and accessible.
- Users want a seamless searching experience that doesn't reload the entire list manually.
- The detail screen should be visually distinct but consistent with the brand.

#### Limitations
- **Offline Support**: Currently, there is no local caching (Room). The app requires an active internet connection.
- **Complex Filtering**: Only name-based filtering is implemented to stay within the 2-hour timeframe.

#### Future Improvements
- Implement **Offline Caching** using Room and RemoteMediator.
- Add **Unit Tests** for the mapping layer.
- Enhance **Error Handling** with user-friendly retry mechanisms and empty states.
- Improve **Navigation** by using a typed Navigation library instead of manual Intents for the XML activity.

### 3. Decision Log
- **Architecture**: I chose **MVVM (Model-View-ViewModel)** with Hilt for Dependency Injection. This ensures a clear separation of concerns, makes the code testable, and aligns with Google's recommended architecture.
- **UI State Management**: State is managed in the `SearchViewModel` using `StateFlow`. This provides a reactive way to update the UI and ensures state survives configuration changes.
- **Compose vs XML**: The list screen uses **Jetpack Compose** for its declarative nature and excellent integration with Paging 3. The detail screen uses **XML** to demonstrate the ability to maintain and integrate with legacy or specific layout requirements, as requested by the prompt.
- **Networking Layer**: I used **Apollo GraphQL Client**. It provides type-safe queries and handles the complexities of GraphQL networking (like schema generation and fragment support) better than manual REST calls.
- **Filtering**: Implemented **server-side**.
    - *Why*: The Rick and Morty API supports name-based filtering. Doing this server-side reduces data usage and leverages the backend's indexing for faster results on large datasets.
    - *State Location*: The filter query lives in the `SearchViewModel`. This makes it the single source of truth for the screen and allows the Paging source to react to changes automatically.
- **Tradeoffs**: Given the 2-hour limit, I prioritized a robust networking and mapping layer over extensive UI polish or local persistence. I also used `Parcelable` for navigation to save time compared to setting up a complex repository-backed navigation flow.

### 4. Walkthrough Notes
- **Best Engineering Approach**: The `CharacterMapper.kt` and `ApolloCharactersDataSource.kt` files. They demonstrate a strict separation between external API models and internal domain models, ensuring the UI is never coupled to the network implementation.
- **First Refactor**: I would refactor the navigation logic. Currently, it uses traditional Intents. Moving to a unified navigation framework (like Navigation Component or Navigation 3) would make the app more scalable.
- **Most Fragile Part**: Passing the full `Character` object via `Parcelable`. In a larger app, this can lead to `TransactionTooLargeException`. The better approach would be passing only the ID and fetching details from a local cache or repository in the detail screen.

### 5. Unit Testing Notes
- **What I Tested**: `SearchViewModelTest.kt` and `CharacterPagingSourceTest.kt`.
- **Why**: I prioritized the ViewModel because it contains the core business logic (filtering) and manages the UI state transitions. I also tested the `PagingSource` to ensure the integration with the Apollo data source and the pagination logic (loading, errors, and query handling) works correctly.
- **Future Tests**: I would add tests for snapshot tests for composables.

### 6. AI Usage Note
- **Where it helped**: 
    - Writing and structuring this **README**.
    - Figuring out the **Compose-to-XML interoperability** (specifically launching the Detail Activity and passing data).
    - Acting as a **refresher for XML development** and ViewBinding, as it had been a few years since I last used those APIs extensively.
    - Generating boilerplate for the Apollo configuration and initial project scaffold.
- **Changes made**: I manually refined the Paging 3 implementation to ensure smooth scrolling, designed the XML layout for the detail screen, and adjusted the `CharacterMapper` to handle specific Rick and Morty API quirks (like null origins).
- **Verification**: I verified the implementation by running the app, performing various searches, ensuring smooth navigation between Compose and XML layers, and confirming that all unit tests pass.
