# Política de Seguridad — PULSO Web (PWA)

- **100 % local y sin dependencias externas:** No utiliza APIs de terceros, telemetría ni servidores en la nube. Toda la información se almacena únicamente en `localStorage` del navegador.
- **Servidor local endurecido (`server.mjs`):** Escucha exclusivamente en `127.0.0.1`, protege contra *path traversal*, aplica cabeceras de seguridad (`Content-Security-Policy`, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`) y no expone ningún endpoint de escritura.
- **Validación estricta de JSON (`dist/model.js`):** Valida esquema v1/v2, tipos, rangos y rechaza claves peligrosas (`__proto__`, `constructor`, `prototype`) antes de importar respaldos.
- **CI con privilegios mínimos:** `.github/workflows/test-web.yml` corre con `permissions: contents: read` sin secretos ni dependencias externas.
