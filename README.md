# Python Studio

A native Android Python 3 IDE focused on a professional code editor and an embedded Python runtime.

## Stack

- Kotlin
- Jetpack Compose
- Chaquopy 17.2
- Python 3.13
- Material 3

## Python standard library

Chaquopy packages the Python standard library with the app runtime. No separate pip installation is needed for standard modules such as:

- `math`, `random`, `statistics`
- `datetime`, `time`, `calendar`
- `json`, `csv`, `re`
- `os`, `pathlib`, `shutil`, `glob`
- `collections`, `itertools`, `functools`
- `sqlite3`, `hashlib`, `base64`
- `decimal`, `fractions`, `typing`

Android-specific limitations apply. Chaquopy documents unsupported modules including `tkinter`, `turtle`, `readline`, `curses`, `grp`, `nis`, `spwd`, `crypt`, `dbm.gnu`, and `dbm.ndbm`. See the [Chaquopy documentation](https://chaquo.com/chaquopy/doc/current/android.html#python-standard-library).

## Third-party packages

Additional PyPI packages can be bundled into the APK through the Chaquopy `pip` block in `app/build.gradle.kts`. A package must provide a wheel compatible with the selected Python version and Android ABI. Not every desktop Python package is available on Android.

We will add third-party dependencies deliberately, after checking Android and Python 3.13 compatibility, to avoid unnecessary APK size and build failures.

## Project status

Initial project scaffold. Build and device testing are still required.

The current execution bridge captures standard output and errors. Interactive `input()` support, project/file management, and richer editor features are still pending.

## Build

Open the project in Android Studio, allow Gradle sync, then build the `:app` debug variant.


## Professional tooling

The project includes a Pyright configuration targeting Python 3.13 on Android and a development-time Pyright dependency. This currently supports desktop-side checks; Pyright has **not yet been integrated into the Android app** because its Node.js runtime needs a separately tested Android integration.

See [docs/TOOLING.md](docs/TOOLING.md) for the tooling roadmap, package compatibility policy, and implementation status.
## Pydroid-inspired IDE scope

Python Studio is planned to include a multi-file workspace, integrated console with interactive input, a compatible package manager, and advanced editor tools inspired by Android Python IDEs. These are roadmap items, not completed features yet. See [docs/PYDROID_FEATURES.md](docs/PYDROID_FEATURES.md) for the detailed scope and technical constraints.

## Implementation tracking

See [docs/IMPLEMENTATION_STATUS.md](docs/IMPLEMENTATION_STATUS.md) for what is implemented, what remains, and what still needs Android-device verification.

Android debug APK builds are configured in GitHub Actions (`Android CI`).
