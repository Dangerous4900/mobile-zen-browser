# Zen Browser — Change History

Summary of recent updates and features implemented in this repository.

## 1. Backup Restore Overwrite & Factory Reset to Defaults
- **Overwrite on Restore (`ZenBrowserViewModel.restoreProfileBackupJson`)**: Restoring from a `.json` backup file now closes active GeckoView/WebView sessions, clears per-tab navigation stacks, unconditionally clears and overwrites all existing tabs and history entries with the backup's contents, and restores workspaces, shortcuts, custom search engines, saved passwords, site permissions, site preferences, and reading/auto-unload settings.
- **Factory Reset (`ZenRepository.resetAllDataToDefaults`, `ZenBrowserViewModel.resetEverythingToDefaults`)**: Added a **Reset Everything to Defaults** action under *Settings → Backup, Restore & Reset Defaults* (`btn_reset_everything_defaults`) with confirmation dialog. Clears all 12 Room database tables, DataStore settings, session state, download preferences, and scroll store, then re-seeds default workspace (`ws_default`), default tab (`tab_open_1`), default shortcuts, mods, extensions, and factory `SidebarConfig`/`PrivacyConfig`.

## 2. Setup Wizard — Normal vs. Zen Homescreen Selection
- Added `WizardHomeScreenStyleStep` as step 2 of the 7-step Setup Wizard (`ZenSetupWizardDialog.kt`), allowing first-run users to pick between **Normal Homescreen** (search box, shortcuts, local weather & news) and **Zen Homescreen** (minimal blank canvas with optional draggable custom text), persisted via `completeSetupWizard`.
- Improved wizard layout with flexible vertical sizing so navigation buttons stay accessible on smaller screens.

## 3. Bottom Toolbar Extensions Button Off by Default
- Set `SidebarConfig.showBottomExtensionsButton` to `false` by default (`ZenModels.kt` & `ZenRepository.kt`), keeping the bottom toolbar clean unless enabled by the user.
- Exposed toggle switches in *Settings → Side Panel Toolbar*, *Extensions*, and the *Toolbar Layout Editor*, while keeping `FirefoxToolbar` gated on `isTopBar || showBottomExtensionsButton`.

## 4. Quick Search — Perplexity Support
- Added `SearchEngine.PERPLEXITY` (`https://www.perplexity.ai/search?q=%s`) and vector icon `ic_search_engine_perplexity.xml`.
- Included Perplexity across default search selection, the Setup Wizard, the toolbar quick-search selector, the center-top search popup, and the Normal homescreen search box quick-search menu (`start_page_quick_search_button`).

## 5. Auto-Unload Inactive Tabs
- Added a `5m` auto-unload option alongside `Off`, `15m`, `30m`, and `60m` in Settings (`ZenCustomizationSheets.kt`).
- Updated `selectTab`, `createNewTab`, and `switchToPromptedNewTab` (`ZenBrowserViewModel.kt`) to stamp `lastAccessed` on the outgoing active tab when switching away so `runAutoUnloadSweepIfNeeded()` accurately tracks inactive duration while preserving pinned, essential, and active tabs.

## 6. Homescreen Weather, Local News & Location Permission Disclosure
- Added `ZenHomeFeedRepository.kt` to fetch live weather from Open-Meteo (`parseOpenMeteoJson`) and location-scoped Google News RSS headlines (`buildLocalNewsRssUrl`, `parseGoogleNewsRss`) using coarse device location (`ACCESS_COARSE_LOCATION`) and `Geocoder`.
- Added **Show Weather on Start Page** and **Show News on Start Page** toggles in *Settings → Homescreen & Start Page* and the *Homescreen Live Customizer* (`ZenModels.kt`, `ZenRepository.kt`, `ZenBrowserViewModel.kt`, `ZenCustomizationSheets.kt`).
- Added a prominent in-app location disclosure dialog (`home_location_disclosure_dialog`) and inline prompt card (`ZenHomeLocationPromptCard`) in `ZenWebViewport.kt` before requesting `ACCESS_COARSE_LOCATION`, explicitly stating: *"Your location is only used to show weather and news on your homescreen."*
- Added `ZenHomeWeatherCard` and `ZenHomeNewsCard` on the Normal homescreen to display current weather, location, refresh controls, and clickable local news headlines.

## 7. Automated Robolectric Verification
- Added `ZenBrowserNewFeaturesRobolectricTest.kt` covering bottom extension button default state, backup restore overwrite, factory reset defaults, Setup Wizard homescreen selection, Perplexity quick search resolution, inactive tab auto-unload sweeps, Open-Meteo/RSS parsing, and location disclosure + weather/news card rendering.
- Added optional `customDataStore` injection to `ZenRepository` for isolated per-test DataStore verification in Robolectric.
