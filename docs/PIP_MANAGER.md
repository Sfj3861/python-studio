# Embedded pip manager

## Runtime

Python Studio now uses the official CPython 3.14.10 Android embeddable runtime instead of Chaquopy. The runtime is loaded in-process through JNI and stores its writable environment under the app-private files directory.

The build packages:
- The Android CPython standard library and native shared libraries for `arm64-v8a` and `x86_64`.
- The pip wheel, placed on the embedded interpreter's import path.
- The certifi CA bundle, used for HTTPS requests to package indexes.

The app-private `lib/python3.14/site-packages` directory is writable. Pip therefore installs packages into the same environment that the embedded interpreter imports from.

## UI operations

The initial package panel exposes:
- Install a package or version specifier.
- Upgrade a package.
- Uninstall a package.
- List installed packages.
- Check dependency consistency.
- Show available versions for a named package.
- Show package metadata.
- Download a package.
- Install a project `requirements.txt`.
- Display a `pip freeze` export.

These operations call pip inside the embedded CPython interpreter; they are not simulated Gradle edits.

## Compatibility

Android is a distinct Python platform. Pip must select Android wheels compatible with the runtime's Python version, Android API level, and ABI. Desktop Linux, Windows, or macOS wheels are not compatible.

Pure-Python packages generally have the widest support. Native extensions require Android-specific wheels or a supported build path. Pip errors such as “No matching distribution found” are valid compatibility results, not a reason to bypass wheel checks.

Official references:
- [Python on Android](https://docs.python.org/3/using/android.html)
- [PEP 738: Android platform support](https://peps.python.org/pep-0738/)
- [Python Android releases](https://www.python.org/downloads/android/)

## Remaining work

- Add keyword package search and a searchable PyPI result list.
- Add an installed-package inventory with individual package actions.
- Save/export `pip freeze` directly to the project requirements file.
- Add offline wheel caching and rollback for failed upgrades.
- Verify pip TLS and actual package installation on a physical arm64 Android device.
- Verify native extension loading for packages with Android wheels.

The UI and JNI bridge are committed, but the in-app manager must not be called device-verified until those tests pass.
