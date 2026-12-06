# Python Studio implementation status

This checklist distinguishes committed code from features actually built and verified on Android.

## Runtime migration

- [x] Remove Chaquopy Gradle plugin and application bootstrap.
- [x] Configure official CPython 3.14.10 Android runtime for arm64-v8a and x86_64.
- [x] Add CMake/JNI bridge to initialize CPython in-process.
- [x] Add native callbacks for interactive input and debugger pauses.
- [x] Bundle pip wheel and certifi into app-private runtime assets during CI.
- [ ] Verify CPython initialization on a physical Android device.
- [ ] Verify pip TLS, installation, upgrade, uninstall, and imports on a physical device.
- [ ] Verify Android-compatible native wheels and their shared-library dependencies.

## Current UI and editor

- [x] Kotlin + Jetpack Compose application scaffold.
- [x] Project picker and project creation UI.
- [x] Python file explorer, file creation, open, and save UI.
- [x] Initial syntax highlighting and line numbers.
- [x] Execute source through embedded CPython JNI bridge.
- [x] Interactive stdin bridge for input().
- [x] Basic line debugger: breakpoints, continue, step, stop, and local-variable snapshots.
- [x] Initial pip panel: install, upgrade, uninstall, list, check, versions, show, download, requirements, freeze.
- [x] Python runner unit tests pass in CI.
- [ ] Multi-tab editor and per-tab unsaved-change handling.
- [ ] Rename/delete project and file UI.
- [ ] Android document-provider import/export.
- [ ] Stop/cancel arbitrary running code and execution timeout.
- [ ] Persistent Python console/REPL.
- [ ] Package search by keyword, installed package inventory UI, and requirements export-to-file.
- [ ] Package install rollback and offline wheel cache.
- [ ] Android instrumentation tests.
- [ ] Successful Gradle build and APK verification on arm64 Android.
- [ ] Verify x86_64 build and emulator runtime.

## Editor intelligence

- [ ] Pyright running on-device and diagnostics mapped to editor ranges.
- [ ] Ruff running on-device and formatter integration.
- [ ] Completion, hover, go-to-definition, references, rename.
- [ ] Optional Mypy, Pylint, Flake8, and Bandit integrations.

## Compatibility and security constraints

Python 3.14.10 is the selected embedded runtime because Python.org publishes official Android embeddable packages for both supported ABIs. Python 3.13 was the previous Chaquopy runtime; the editor's beginner Python syntax remains compatible, but package compatibility must be checked against Python 3.14.

Python's Android platform support is Tier 3. Pure-Python packages are the broadest compatibility class. Native packages require Android wheels built for the correct Python ABI, Android API level, and device ABI. Never claim that every PyPI package works.

The package manager writes only to the app-private runtime environment. It must report pip failures honestly and must not silently treat an incompatible desktop wheel as installable.

No item should be marked complete merely because a button, placeholder, configuration file, or roadmap entry exists. Runtime items remain unverified until tested on actual Android hardware.
