# Momo Widget — prototype

This is an initial Android project scaffold using the user's `ClockDigits.ttf` extracted from the supplied AB-Widget APK. It includes one resizable live clock widget, an overlay-permission screen, an unlock broadcast receiver, and a GitHub Actions workflow to build a debug APK.

## Important prototype limitations
- Android does not expose the real lock-screen widget view to third-party apps. The overlay is a separate visual layer shown after `USER_PRESENT`.
- The current overlay animation is only a starter fade/scale demonstration. It does **not** yet morph from the actual lock-screen widget or land on the real home-screen widget coordinates.
- A proper ColorOS-like morph requires calibration of the launcher widget's screen position/size and careful testing on the target launcher/HyperOS. Some launchers may not permit reliable overlay timing.
- The sample currently displays a placeholder `12:34`; the next implementation step is to make the overlay clock read live time and add user-configurable start/target geometry, size and wave path.
- Shizuku is not integrated yet; ordinary overlay permission is used first. Shizuku cannot bypass Android secure lock-screen restrictions.

## Build
Push this repository to GitHub. GitHub Actions builds a debug APK on push to `main` or manual workflow dispatch. Download it from the workflow run's Artifacts.
