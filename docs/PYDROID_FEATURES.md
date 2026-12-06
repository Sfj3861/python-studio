# Pydroid-inspired feature scope

Python Studio will incorporate the useful capabilities expected from a full Android Python IDE, using Pydroid 3 as a feature reference. This is an implementation specification, not a claim that these features are already working.

## Core IDE features

- Multi-file project workspace and file explorer.
- Create, open, rename, and delete Python files within app-managed project storage.
- Tabs for multiple open files.
- Save and restore project state.
- Run the current file and run a project entry point.
- Console with stdout, stderr, clear-console, and execution status.
- Interactive stdin so programs using `input()` can ask questions while running.
- Stop execution and report exceptions with file and line information.

## Package manager

Provide a package-management screen inspired by Pydroid's pip workflow:

- Search package names and show package metadata.
- Install and uninstall compatible packages.
- Show installed package versions.
- Support pinned requirements and requirements files.
- Explain incompatibility before attempting installation.
- Keep package installation isolated to app-managed project/runtime storage where the embedded runtime permits it.

**Technical constraint:** Chaquopy packages Python dependencies into the Android build. A desktop-style `pip install` command cannot be assumed to work dynamically inside the APK. Runtime package installation requires a verified Android-compatible packaging strategy and compatible wheels for Python 3.13 and the device ABI. Do not expose a fake install button or claim universal PyPI support.

## Editor intelligence

- Syntax highlighting and automatic indentation.
- Pyright diagnostics and type information.
- Ruff linting and formatting.
- Completion, hover documentation, go to definition, find references, and rename.
- Configurable analysis intensity and debounce/cancellation.

Pyright and Ruff must be integrated with a tested Android-compatible execution architecture before being advertised as on-device features.

## Learning and developer quality of life

The app is intended to help users learn by writing and running real Python code. Keep the interface focused on the editor and tools rather than adding a forced tutorial flow.

- Useful error messages with file/line references.
- Copyable console output.
- Example projects only if the user chooses to open them.
- Configurable editor font size, theme, and line numbers.
- Keyboard shortcuts and an optional coding toolbar.
- Project-level settings and requirements.

## Implementation order

1. Reliable multi-file editor and project storage.
2. Runtime lifecycle, console, interactive input, and stop execution.
3. Package compatibility catalogue and a real installation strategy.
4. Pyright integration and editor diagnostics.
5. Ruff integration and formatting.
6. Debugger, navigation, completion, and advanced editor features.

## Current implementation status

The repository currently has a basic single-editor Compose screen and a Chaquopy execution bridge. The items above are planned; they are not yet implemented. Every feature must be built and tested on Android before being marked complete.
