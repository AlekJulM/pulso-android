# Política de Seguridad — PULSO

## Diseño privado y offline-first

PULSO está diseñado para operar **sin servidores externos ni rastreadores**:

- **Cero permisos de red:** `AndroidManifest.xml` no declara `INTERNET` ni accede a servicios de terceros.
- **Almacenamiento privado del dispositivo:** Los datos se guardan exclusivamente en `context.filesDir` (`pulso_personal_v2.json`) con escritura atómica (`fd.sync()`), copia de recuperación rotativa (`.bak`) y preservación segura (`.corrupt`) ante cortes inesperados.
- **Respaldo controlado del sistema:** `backup_rules.xml` y `data_extraction_rules.xml` aplican una lista blanca estricta que solo incluye `pulso_personal_v2.json` y `pulso_personal_v2.bak` para Android Auto Backup y transferencia entre dispositivos.
- **Validación estricta de respaldos JSON:** `PulsoJsonCodec` valida tipos, rangos, longitudes, fechas y rechaza identificadores reservados (`__proto__`, `constructor`, `prototype`). `PulsoRepository.importFromUri()` lee en bloques de 8 KB con un límite máximo de **10 MB** para evitar agotamiento de memoria (OOM).
- **CI con privilegios mínimos:** El flujo de GitHub Actions (`.github/workflows/build-apk.yml`) opera con `permissions: contents: read` y sin credenciales ni llaves privadas en el repositorio.

## Manejo de llaves de firma

- Nunca subas archivos `.keystore`, `.jks` ni `.env` al repositorio (todos están bloqueados en `.gitignore`).
- Si utilizas firma persistente en GitHub Actions, guarda únicamente la copia codificada en Base64 como secreto cifrado del repositorio (`PULSO_DEBUG_KEYSTORE_BASE64`).

## Reporte de vulnerabilidades

Si detectas un fallo de seguridad o de corrupción de datos, abre un *Security Advisory* privado o un *Issue* en este repositorio describiendo los pasos para reproducirlo sin incluir datos personales sensibles.
