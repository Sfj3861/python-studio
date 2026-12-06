# Python Studio

A native Android Python IDE built with Kotlin, Jetpack Compose, and the official embedded CPython Android runtime.

## Runtime architecture

- Kotlin + Jetpack Compose UI.
- CPython 3.14.10, embedded in-process through the official Android `libpython3.14.so` runtime.
- Supported Android ABIs: `arm64-v8a` and `x86_64`.
- Runtime files are extracted into the app-private directory on first launch.
- Python package installations are stored in the writable app-private `site-packages` directory.
- The runtime uses the Android-compatible Python wheel tags defined by PEP 738.

The runtime binaries are downloaded from the official Python.org Android release packages during CI; they are not checked into Git.

## Current editor features

- Project creation and switching.
- Python file explorer, create/open/save.
- Syntax highlighting and line numbers.
- Python execution through embedded CPython.
- Interactive `input()` callback to the Android UI.
- Basic line debugger with breakpoints, continue, step, stop, and local-variable snapshots.
- Initial pip panel: install, upgrade, uninstall, list, check, versions, package details, download, requirements install, and freeze output.

## Package compatibility

The package manager uses the actual Android CPython runtime and pip's platform tags. Packages with compatible Android wheels can be installed after the APK is installed. Desktop-only wheels and packages requiring unavailable native libraries will fail with pip's compatibility error; this is expected and must be shown clearly.

Python's Android support is Tier 3. The standard library has platform-specific omissions, and native extensions need Android-compatible builds. See the [official Python Android guide](https://docs.python.org/3/using/android.html) and [PEP 738](https://peps.python.org/pep-0738/).

## Build

GitHub Actions downloads the official CPython Android runtime packages for both supported ABIs, prepares the embedded assets and native libraries, runs Python runner tests, and builds the debug APK.

Open the project in Android Studio after the CI runtime assets have been downloaded, or run the CI workflow. A local Gradle build requires these directories under `app/build`:

- `python-prefixes/arm64-v8a/prefix`
- `python-prefixes/x86_64/prefix`
- `python-wheels/pip.whl`
- `python-packages/certifi`

The app is not considered device-verified until the APK is installed and tested on physical Android hardware.

## Implementation tracking

See [docs/IMPLEMENTATION_STATUS.md](docs/IMPLEMENTATION_STATUS.md), [docs/PIP_MANAGER.md](docs/PIP_MANAGER.md), and [docs/TOOLING.md](docs/TOOLING.md).
