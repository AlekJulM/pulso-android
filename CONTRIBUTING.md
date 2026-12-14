# Contributing to PULSO

Thank you for your interest in contributing to **PULSO**!

## Guiding Principles

- **100% offline & zero tracking:** Never add network permissions (`INTERNET`), analytics SDKs, or external telemetry.
- **Data safety first:** Preserve backward compatibility with the JSON v2 backup schema (shared with the [`web`](https://github.com/AlekJulM/pulso-android/tree/web) PWA branch) and keep atomic `.bak` persistence guarantees intact.
- **Deterministic domain logic:** Pure calculations belong in `domain/` (`PulsoEngine`, `PulsoModels`) with fast JVM unit tests.

## Development Workflow

1. Fork the repository and create a branch from `main` (for Android) or `web` (for the offline PWA).
2. Make focused, well-tested changes.
3. Verify locally before opening a Pull Request:
   ```bash
   gradle testDebugUnitTest
   gradle assembleDebug
   ```
4. Never commit `.keystore`, `.jks`, `.env`, or personal backup `.json` files.
5. Open a Pull Request describing the user-facing problem, your solution, and the test results.

## Reporting Bugs

Please open an issue with:
- Android version and device model (or browser for the `web` branch)
- Clear reproduction steps (without attaching personal backup data)
- Expected vs. actual behavior
