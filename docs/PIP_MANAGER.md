# Pip manager: runtime limitation and implementation path

## What is now configured

The Android app's Chaquopy build reads `app/requirements.txt` through the documented Gradle `pip` block. This is a real pip dependency installation step during APK compilation. Packages are bundled into the APK.

## Why this is not an in-app pip installer

Chaquopy resolves and installs packages during the Gradle build. Its Python runtime does not provide a general-purpose, Pydroid-style package installer which can fetch and install arbitrary PyPI packages after the APK has been installed. In addition, Android packages with native extensions must have wheels built for the correct Python version and Android ABI. A desktop wheel is not interchangeable.

Therefore, the current architecture cannot truthfully offer a complete dynamic `pip install` UI. A UI which only edits a requirements file and claims that packages have been installed would be misleading.

## Requirements for a genuinely complete in-app package manager

A runtime package manager requires a different or extended Python runtime architecture which has:
- A supported runtime package installation mechanism.
- Wheel compatibility checks for Python 3.13 and Android ABI.
- Dependency resolution and version constraints.
- Download, integrity verification, installation, uninstall, and rollback.
- App-private site-packages and import-path management.
- Clear handling of packages requiring native Android builds.
- Offline cache and requirements lock/export.

The runtime must be validated on real Android hardware before the UI advertises install/uninstall as working.

## Current status

- Build-time pip dependency support: configured.
- Runtime search/install/update/uninstall of PyPI packages: not implemented.
- Do not describe the current build-time requirements file as a complete in-app pip manager.
