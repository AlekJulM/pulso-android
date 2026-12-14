> 🌐 **Language:** [English](README.md) · **Español**

# PULSO · Android

**Organizador personal de hábitos, horario, aprendizaje y objetivos — 100 % offline, privado y personalizable.**

[![Build PULSO APK](https://github.com/AlekJulM/pulso-android/actions/workflows/build-apk.yml/badge.svg?branch=main)](https://github.com/AlekJulM/pulso-android/actions/workflows/build-apk.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=black)
![Offline First](https://img.shields.io/badge/Offline--First-0%20Permisos-1D824C)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Qué es PULSO

**PULSO** es una aplicación nativa para Android desarrollada con **Kotlin, Jetpack Compose y Material 3** pensada para sostener la constancia diaria sin fricción ni cuentas obligatorias. Viene con una plantilla genérica y editable (hábitos, metas mensuales, horario de lunes a viernes y plan de estudio) que puedes adaptar por completo a tu estilo de vida desde el primer día.

> **¿Buscas la versión Web (PWA offline)?** Está disponible en la rama [`web`](https://github.com/AlekJulM/pulso-android/tree/web) de este mismo repositorio y comparte el mismo esquema de respaldos JSON v2.

---

## Funcionalidades principales

| Módulo | Qué incluye |
|---|---|
| **Resumen** | 4 KPIs en tiempo real (cumplimiento mensual, checks completados, tiempo de aprendizaje y pasos diarios sincronizados), matriz interactiva de hábitos por día con auto-scroll al día actual, donut mensual, podio Top 10, desglose semanal, comparativa semestral mes a mes, objetivos y notas con autoguardado. |
| **Horario** | Rutina editable de lunes a viernes ordenada automáticamente por hora de inicio con selector horario nativo de Material 3 (`TimePicker` 24h + entrada numérica `TimeInput`) y plan nocturno de estudio editable por día con cálculo automático de metas semanales. |
| **Estudio** | Bitácora de sesiones de aprendizaje por área, gráfica semanal de minutos y progreso independiente de los checks de hábitos (`+5 XP` cada 15 minutos reales). |
| **Objetivos** | Metas mensuales independientes por mes/año con barra de avance, donut de logro y espacio de notas rápidas. |
| **Ajustes** | Cambio instantáneo entre **3 temas visuales**, personalización de perfil (avatar, nombre, espacio, lema y meta diaria de pasos), respaldo automático con Android Auto Backup y exportación/importación JSON vía SAF. |

### 3 temas visuales integrados

| Tema | Estilo |
|---|---|
| **Oscuro** | Profundo y sereno, con acento verde menta suave para sesiones prolongadas. |
| **Blanco neutro** | Limpio, minimalista y luminoso con alto contraste diurno. |
| **Rosado** | Editorial, cálido y delicado con acentos frambuesa. |

---

## Arquitectura

PULSO sigue un diseño **unidireccional (UDF)**, desacoplando por completo la lógica de negocio de la interfaz para mantener cálculos deterministas, pruebas rápidas en JVM y persistencia atómica.

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(5 Pantallas + Diálogos Saveable)"] --> VM["PulsoViewModel\n(StateFlow + Cola Secuencial)"]
    VM --> ENG["PulsoEngine\n(Cálculos, Rachas, XP, Calendario)"]
    VM --> REPO["PulsoRepository\n(Mutex + Escritura Atómica + .bak)"]
    REPO --> CODEC["PulsoJsonCodec\n(Esquema v2 + Migración v1)"]
    REPO --> DISK["Almacenamiento Interno\n(pulso_personal_v2.json / .bak)"]
    DISK --> BACKUP["Android Auto Backup\n& Exportación SAF JSON"]
```

### Decisiones técnicas destacadas

- **Persistencia resiliente:** Escritura atómica con `fd.sync()`, respaldo rotativo `.bak` antes de cada actualización, preservación de archivos dañados en `.corrupt` y autorrecuperación automática en `PulsoRepository`.
- **Cola única secuencial de guardado:** `PulsoViewModel` canaliza todas las escrituras a través de un `MutableSharedFlow` conflated protegido con `NonCancellable` y `Mutex`, evitando condiciones de carrera.
- **Estado derivado precalculado:** Estadísticas mensuales, semanales, racha y nivel/XP se calculan solo cuando cambian datos relevantes (editar notas, objetivos, rutina o tema no recalcula la matriz).
- **Resistencia a rotación:** El estado de diálogos vive en `PulsoViewModel` y los formularios usan `rememberSaveable` para no perder borradores al girar la pantalla.
- **Compatibilidad JSON v1 → v2:** Los respaldos exportados son 100 % compatibles con la versión web de PULSO e incluyen migración automática desde respaldos v1.

---

## Privacidad y seguridad

- **0 permisos invasivos:** No solicita acceso a internet, ubicación, contactos ni almacenamiento externo heredado (exportación/importación mediante Android Storage Access Framework).
- **Validación defensiva:** `PulsoJsonCodec` valida estructura, tipos, fechas reales de calendario y límites estrictos; las importaciones se leen en bloques de 8 KB con tope de **10 MB**.
- **Respaldo del sistema acotado:** `backup_rules.xml` y `data_extraction_rules.xml` respaldan únicamente los archivos validados (`pulso_personal_v2.json` y `pulso_personal_v2.bak`) en la copia de seguridad de Google del dispositivo.
- Consulta todos los detalles en [SECURITY.md](SECURITY.md).

---

## Descargar el APK (sin instalar nada en tu PC)

Puedes descargar el APK desde [GitHub Releases](https://github.com/AlekJulM/pulso-android/releases) o desde la última ejecución del workflow [Build PULSO APK](.github/workflows/build-apk.yml) en **Actions → Artifacts → `PULSO-APK`**.

> **Firma persistente opcional para actualizaciones sin desinstalar:**
> Si deseas que cada nuevo APK generado en GitHub Actions se instale encima del anterior sin cambiar la firma, codifica tu `debug.keystore` en Base64 y guárdalo en **Settings → Secrets and variables → Actions** bajo el nombre `PULSO_DEBUG_KEYSTORE_BASE64`.

---

## Compilación y pruebas locales (opcional)

Requisitos: **JDK 21**, **Android SDK (API 36.1)** y **Gradle 9.3.1** (o Android Studio actualizado).

```bash
# Ejecutar toda la suite de pruebas unitarias y Robolectric
gradle testDebugUnitTest

# Compilar APK de depuración
gradle assembleDebug
```

El APK generado se guarda en `app/build/outputs/apk/debug/app-debug.apk`.

---

## Contribuir

Consulta [CONTRIBUTING.md](CONTRIBUTING.md) para ver cómo proponer mejoras, reportar bugs y enviar Pull Requests.

---

## Licencia

Distribuido bajo licencia [MIT](LICENSE).
