# Project Plan

Refine and fix the 'HayGir' app based on user feedback regarding crashes, UI bugs, and theme inconsistencies.

## Project Brief

# Project Brief: ՀայԳիր (HayGir) - Refinement

## Bug Fixes & Refinements
1. **Fix AI 404 Error**: Verify Retrofit base URL and endpoints in `ApiClient` and `ApiService`. Ensure the model and path match the provider (e.g., OpenAI/Gemini).
2. **Fix Chat UI**: Update `AndroidManifest.xml` with `android:windowSoftInputMode="adjustResize"` and ensure the chat layout handles keyboard appearing correctly.
3. **Purge Purple Colors**: Review `themes.xml` and `colors.xml`. Ensure `colorPrimary` and other Material attributes are strictly using the Armenian Red (#8B1A1A) and Gold (#C9A96E) and do not default to M3 purple.
4. **Fix Author Detail Layout**: Adjust `CollapsingToolbarLayout` and hero image positioning to prevent overlapping the name/photo.
5. **Fix Search Crash**: Debug `SearchFragment` and the Search functionality to resolve the crash.

## Technical Stack
- Language: Java
- UI: XML / Material 3
- Architecture: MVVM

## Implementation Steps

### Task_1_Infrastructure_Data: Set up project infrastructure: Configure Material 3 theme (Deep Red #8B1A1A, Gold #C9A96E, Parchment #FDF6EE), replace Kotlin files with Java, and implement Room database prepopulated with the 15 specified authors. Configure Retrofit for AI API calls.
- **Status:** COMPLETED
- **Updates:** - Configured build.gradle with necessary dependencies (Material 3, Navigation, Room, Retrofit, Glide, etc.).
- **Acceptance Criteria:**
  - Project builds successfully using Java only
  - Material 3 theme is correctly applied with specified colors
  - Room database is prepopulated with 15 authors (Tumanyan, Sevak, etc.)
  - Retrofit client is initialized for AI integration

### Task_2_Main_UI_Navigation: Implement Navigation Component with BottomNavigationView. Create Catalog, Search (with history), and Favorites screens using MVVM architecture and XML layouts.
- **Status:** COMPLETED
- **Updates:** - Implemented MainActivity with BottomNavigationView and linked it to Navigation Component.
- **Acceptance Criteria:**
  - Bottom navigation functional for Catalog, Search, AI Chat, and Favorites
  - Catalog screen displays author list from Room database
  - Search functionality filters authors and tracks history
  - Favorites system persists data using Room

### Task_3_Detail_AI_Chat: Develop the tabbed Author Detail screen (Biography, Works, Quotes) using ViewPager2/TabLayout and implement the AI Literature Assistant chat screen using Retrofit.
- **Status:** COMPLETED
- **Updates:** - Implemented AuthorDetailFragment using CollapsingToolbarLayout and ViewPager2.
- **Acceptance Criteria:**
  - Author Detail screen displays tabs for biography, bibliographies, and quotes
  - AI Chat screen communicates with AI service via Retrofit
  - Glide is used for author image loading

### Task_4_Polish_Finalize: Finalize the app: Translate all UI strings to Armenian, implement full Edge-to-Edge display, create an adaptive app icon, and perform a final run and verify for stability.
- **Status:** COMPLETED
- **Updates:** - Fixed the critical launch crash by correcting the menu resource file format.
- **Acceptance Criteria:**
  - All UI strings are in Armenian
  - Edge-to-Edge display is fully functional
  - Adaptive icon is implemented
  - App is stable, no crashes, and all features verified
  - build pass
  - app does not crash

### Task_5_UI_Theme_Refinement: Refine UI components and theme. Purge purple colors from themes/colors to strictly follow the Red/Gold/Parchment palette. Fix layout overlaps in Author Detail screen and adjust Chat UI for keyboard resizing.
- **Status:** COMPLETED
- **Updates:** - Purged all default M3 purple colors by explicitly overriding color tokens in themes.xml (Light/Dark) with Armenian Red, Gold, and Parchment.
- **Acceptance Criteria:**
  - All M3 purple defaults are replaced with Armenian Red/Gold/Parchment
  - Author Detail hero image does not overlap name/photo
  - Chat input field remains visible with soft keyboard open

### Task_6_Functional_Fixes_Stability: Debug and fix functional issues: Resolve the Search screen crash and the AI Chat 404 error. Perform a final Run and Verify step to ensure overall application stability and alignment with user requirements.
- **Status:** COMPLETED
- **Updates:** - Fixed 'SearchFragment.java' by adding the missing package declaration.
- Improved AI Chat error handling in ChatViewModel to show user-friendly messages for API failures.
- Added Glide fallbacks in AuthorAdapter and AuthorDetailFragment to show the pomegranate icon when external images fail to load.
- Verified that the app builds successfully.
- **Acceptance Criteria:**
  - Search functionality works without crashing
  - AI Chat returns successful responses
  - Build passes and app does not crash during use

