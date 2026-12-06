# Python Studio: Python tooling plan

Python Studio aims to provide a serious Python development environment, not just a text editor and a run button.

## Important distinction: runtime vs editor tools

- The Python runtime executes user programs.
- The Python standard library is bundled with Chaquopy, subject to Android-specific omissions.
- Third-party Python packages are bundled as Android-compatible wheels.
- Editor tools such as Pyright need a separate integration and must not be presented as available until they run on-device.

## Pyright

Pyright is a priority feature. It provides static type checking and diagnostics; it does not execute Python programs.

The repository includes:
- `pyrightconfig.json`: targets Python 3.13 and Android.
- `package.json`: pins Pyright as a development-time tool so contributors can run checks on a supported desktop Node.js environment.

**Android integration is not complete yet.** The official Pyright implementation is TypeScript/Node.js-based. A desktop Node installation or a normal npm dependency does not automatically run inside an Android APK. The app needs a tested Android-compatible Node runtime (or another supported execution architecture), a Kotlin bridge, cancellation, workspace access, and diagnostic mapping into editor positions. Do not mark the in-app Pyright feature as complete until this works on a real Android device.

## Planned editor intelligence

Priority order:

1. Pyright diagnostics and type information.
2. Completion, hover information, go to definition, find references, and rename.
3. Ruff diagnostics and formatting, after confirming an Android-compatible distribution.
4. Import completion and standard-library / installed-package stubs.
5. Optional additional analyzers such as Mypy, Pylint, Flake8, and Bandit, each independently tested.

Tools with overlapping functionality should be configurable rather than all running on every keystroke. Analysis should be asynchronous, cancellable, and debounced.

## Python package support

The goal is broad practical coverage, not blindly bundling every package on PyPI. PyPI contains packages for different operating systems, CPU architectures, Python versions, and native dependencies. Only packages with compatible Android wheels (or packages which can be built for the supported Android ABIs) can be installed into the embedded runtime.

Package management should eventually provide:
- Search and package metadata.
- Compatibility checks for Python 3.13 and the device ABI.
- Install / uninstall into an app-private project environment where technically supported.
- Version pinning and requirements files.
- Clear errors when a package has no compatible Android build.
- Package size estimates and dependency summaries.

Never silently claim a desktop-only package is supported on Android.

## Runtime and security

User scripts must run away from the UI thread. The execution layer should support cancellation and timeouts, capture stdout and stderr separately, and provide interactive stdin for `input()`. File access should be scoped to the user's selected project directory. A timeout is not a complete security sandbox; the app must not describe it as one.

## Compatibility matrix

Every bundled package and tool must be tested against:
- Python 3.13.
- Android API 24+.
- Supported ABIs: arm64-v8a and x86_64.
- Actual Android devices, not only desktop unit tests.

## Current status

Pyright configuration and desktop development dependency are present. On-device Pyright, Ruff, other analyzers, package manager, interactive stdin, and runtime cancellation remain future implementation work.
