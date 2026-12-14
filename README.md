# PULSO · Web (PWA Offline)

**Versión web 100 % local y sin dependencias externas de PULSO — compatible 1:1 con respaldos JSON de la app Android en [`main`](https://github.com/AlekJulM/pulso-android/tree/main).**

[![Test PULSO Web](https://github.com/AlekJulM/pulso-android/actions/workflows/test-web.yml/badge.svg?branch=web)](https://github.com/AlekJulM/pulso-android/actions/workflows/test-web.yml)
![Vanilla JS](https://img.shields.io/badge/JavaScript-ESM%20Zero--Deps-F7DF1E?logo=javascript&logoColor=black)
![PWA](https://img.shields.io/badge/PWA-Offline--First-5A0FC8)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Características

- **3 temas visuales:** Oscuro, Blanco neutro y Rosado editorial con cambio instantáneo.
- **Totalmente personalizable:** Hábitos, rutina lunes a viernes, plan nocturno de estudio, perfil, avatar y meta diaria de pasos.
- **Instalable como PWA offline:** Incluye `manifest.webmanifest` y Service Worker (`sw.js`) con caché local.
- **Compatible con Android:** Exporta e importa el mismo archivo JSON esquema v2 (con migración automática desde v1) usado por la app Android en la rama [`main`](https://github.com/AlekJulM/pulso-android/tree/main).
- **Cero servidores externos ni `.openai`:** Solo HTML, CSS y JavaScript puro, más un servidor local mínimo en Node.js (`127.0.0.1`) para desarrollo.

---

## Cómo ejecutarla en local

Requisitos: **Node.js 20+** (sin `npm install`, cero dependencias).

```bash
# Iniciar servidor local en http://127.0.0.1:4187
npm start

# Ejecutar pruebas unitarias (14 tests)
npm test
```

---

## Estructura

```text
.
├── .github/workflows/test-web.yml  # CI: suite de pruebas unitarias con Node
├── dist/
│   ├── index.html                  # Punto de entrada PWA
│   ├── styles.css                  # Sistema de diseño y 3 temas visuales
│   ├── model.js                    # Lógica de dominio, estadísticas y validador JSON v2
│   ├── app.js                      # Interfaz reactiva, modales y accesibilidad
│   ├── drag-scroll.js              # Desplazamiento táctil/arrastre de matriz
│   ├── manifest.webmanifest        # Manifiesto PWA
│   ├── sw.js                       # Service Worker offline
│   └── favicon.svg                 # Ícono vectorial
├── server.mjs                      # Servidor local seguro (127.0.0.1 + CSP)
├── tests/model.test.mjs            # 14 pruebas unitarias del motor y esquema JSON
├── LICENSE
├── SECURITY.md
└── README.md
```

---

## Licencia

Distribuido bajo licencia [MIT](LICENSE).
