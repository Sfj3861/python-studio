# Python Studio: Python tooling plan

Python Studio aims to provide a serious Python development environment, not just a text editor and a run button.

## Runtime vs editor tools

- The embedded CPython 3.14.10 runtime executes user programs.
- The standard library is packaged from the official Android CPython release.
- Pip installs compatible packages into the app-private site-packages directory.
- Editor tools such as Pyright need a separate integration and must not be presented as available until they run on-device.

## Pyright

Pyright is a priority feature. It provides static type checking and diagnostics; it does not execute Python programs.

The repository includes:
- `pyrightconfig.json`: targets Python 3.14 and Android.
- `package.json`: pins Pyright as a development-time tool for contributors using a supported desktop Node.js environment.

Android integration is not complete. The official Pyright implementation is TypeScript/Node.js-based. A desktop Node installation or normal npm dependency does not automatically run inside an Android APK. The app needs a tested Android-compatible Node runtime or another supported architecture, a Kotlin bridge, cancellation, workspace access, and diagnostic mapping into editor positions.

## Planned editor intelligence

Priority order:
1. Pyright diagnostics and type information.
2. Completion, hover, go to definition, find references, and rename.
3. Ruff diagnostics and formatting, after confirming an Android-compatible distribution.
4. Import completion and standard-library / installed-package stubs.
5. Optional additional analyzers such as Mypy, Pylint, Flake8, and Bandit, each independently tested.

Analysis should be asynchronous, cancellable, and debounced. Tools with overlapping functionality should be configurable rather than all running on every keystroke.

## Python package support

The runtime manager uses pip inside embedded CPython. Support depends on Android wheel tags, Python version, Android API level, ABI, and native shared-library dependencies. It cannot install arbitrary desktop-only packages.

The current target ABIs are `arm64-v8a` and `x86_64`. Compatibility must be tested on real Android hardware, not inferred from a PyPI project page alone.

## Runtime and execution

User scripts run away from the UI thread. The execution layer captures output and provides interactive stdin for `input()`. Cancellation and timeouts remain to be implemented. A timeout is not a complete security sandbox; the app must not describe it as one.

## Current status

Embedded CPython execution, input callbacks, a basic line debugger, and an initial pip panel are committed. Device verification, cancellation, REPL, Pyright, Ruff, and the remaining editor intelligence features are still pending.
