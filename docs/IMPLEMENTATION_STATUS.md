# Python Studio implementation status

This checklist distinguishes committed code from features actually built and verified on Android.

## Current foundation

- [x] Kotlin + Jetpack Compose application scaffold
- [x] Chaquopy embedded Python 3.13 configuration
- [x] Basic Python execution bridge with stdout/stderr capture
- [x] Initial syntax highlighting
- [x] Pyright configuration for desktop development checks
- [x] Pydroid-inspired feature specification
- [x] App-private project workspace service
- [x] Project picker and project creation UI
- [x] Python file explorer, file creation, open, and save UI
- [x] Python package compatibility catalogue (informational only)

## Still required

- [ ] Multi-tab editor and per-tab unsaved-change handling
- [ ] Rename/delete project and file UI
- [ ] Android document-provider import/export
- [ ] Interactive stdin for input()
- [ ] Stop/cancel running code and execution timeout
- [ ] Persistent Python console/REPL
- [ ] Real package installation strategy for Chaquopy
- [ ] Installed-package inventory and requirements.txt support
- [ ] Pyright running on-device and diagnostics mapped to editor ranges
- [ ] Ruff running on-device and formatter integration
- [ ] Completion, hover, go-to-definition, references, rename
- [ ] Debugger and breakpoints
- [ ] Unit and instrumentation tests
- [ ] Successful Gradle build and APK verification on arm64 Android (CI workflow added; build not yet verified)
- [ ] Verify x86_64 build if emulator support is retained

## Important constraints

Pydroid 3 is a separate Android IDE, not a dependency that can be embedded into this application. Python Studio will implement comparable features natively.

Pyright is a TypeScript/Node.js tool. Adding it to npm dependencies does not make it run inside Android. A Node runtime or a separately supported architecture must be integrated and tested.

Chaquopy package support is constrained by Android ABI, Python version, native dependencies, and available wheels. A generic PyPI search result is not proof that a package can be installed.

No item should be marked complete merely because a button, placeholder, configuration file, or roadmap entry exists.
