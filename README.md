# Aether M3 Launcher (Kotlin + Jetpack Compose)

A lightweight Material 3 Android Launcher with a fully customizable **ColorOS 17 Style Control Center**.

## Included Features
- **Home Screen:** Material You dynamic colors (`Light`, `Dark`, `AMOLED`), 5 swipe animations (`Slide`, `Depth`, `Zoom`, `Cube`, `Fade`), custom app opening animations (`Container Scale`, `Fade Up`, `Circle Reveal`), wallpaper blur/dim/parallax.
- **ColorOS 17 Style Control Center (Swipe Down):** Asymmetric 2-column hero (Media card, Wi-Fi, Ring, Mobile Data w/ green arrows badge, dual white-fill vertical Brightness/Volume sliders), pure circular toggle grid with **solid white active state + colored icons**, full Gaussian blur (`Modifier.blur` on Android 12+).
- **Full Control Center Customization (Settings -> Control Center):**
  - Circle Tile Size (`44dp–68dp`)
  - Card Corner Radius (`14dp–34dp`)
  - Slider Capsule Height (`96dp–156dp`)
  - Grid Spacing (`6dp–20dp`)
  - Toggle Columns (`3`, `4`, or `5`)
  - Gaussian Blur Strength (`0dp–80dp`)
  - Tile Glass Opacity & Backdrop Tint Darkness
  - Show/Hide Labels & Contour Glow Borders
  - Open Animation (`Slide Down`, `Scale Fade`, `Spring Bounce`, `Blur Reveal`) & Animation Speed (`180ms–600ms`)
- **App Drawer & Hidden Apps Vault:** Auto-categorized (`All`, `Social`, `Media`, `Tools`, `Games`), live search, PIN-locked vault (default PIN: `1234`).
- **Third-Party Themes:** Icon pack discovery (`Nova`/`Apex`/`ADW` compatible) + `.aether`/JSON theme Export & Import.

## How to Build in Android Studio
1. Extract `AetherM3Launcher.zip`.
2. Open the `AetherM3Launcher` folder in **Android Studio (Ladybug or newer)**.
3. Let Gradle sync (JDK 17, compileSdk 35, minSdk 26).
4. Connect your phone and click **Run**.
5. Go to **Settings > Apps > Default apps > Home app** and select **Aether M3 Launcher**.

## Optional Permissions
- **Modify System Settings (`WRITE_SETTINGS`):** Required for the Brightness slider to change screen brightness.
- **Do Not Disturb access:** Required for the DND circle toggle.
