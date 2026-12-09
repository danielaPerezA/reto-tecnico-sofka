# Reto técnico QA Automation · Sofka

Solución de los dos ejercicios del reto técnico: una prueba **E2E de interfaz web** y pruebas de **servicios REST**, organizadas como un proyecto Gradle multi-módulo.

![Java](https://img.shields.io/badge/Java-21-orange)
![Gradle](https://img.shields.io/badge/Gradle-9.8-02303A)
![Serenity BDD](https://img.shields.io/badge/Serenity%20BDD-5.3.9-6DB33F)
![Playwright](https://img.shields.io/badge/Playwright-Java-2EAD33)
![Karate](https://img.shields.io/badge/Karate-1.5.2-1E88E5)

---

## Ejercicios

| # | Ejercicio | Herramientas | Resultado | Documentación |
|---|---|---|---|---|
| 1 | Prueba E2E del flujo de compra en [saucedemo.com](https://www.saucedemo.com) | Serenity BDD · Screenplay · Playwright · Cucumber | 1/1 escenario exitoso | [README](ejercicio1-saucedemo/README.md) · [Conclusiones](ejercicio1-saucedemo/CONCLUSIONES.md) · [Reporte](ejercicio1-saucedemo/reportes/serenity/index.html) |
| 2 | Pruebas de los servicios `signup` y `login` de [demoblaze.com](https://www.demoblaze.com) | Karate | 5/5 escenarios exitosos | [README](ejercicio2-demoblaze/README.md) · [Conclusiones](ejercicio2-demoblaze/CONCLUSIONES.md) · [Reporte](ejercicio2-demoblaze/reportes/karate/karate-summary.html) |

> Los reportes HTML se ven correctamente al descargar el repositorio y abrirlos en el navegador; GitHub muestra solo su código fuente.

---

## Requisitos

| Requisito | Verificación |
|---|---|
| JDK 21 | `java -version` |
| Git | `git --version` |
| Conexión a internet | Descarga de dependencias, navegadores de Playwright y acceso a los sitios bajo prueba. |

No es necesario instalar Gradle: el proyecto incluye el wrapper (`gradlew`).

---

## Ejecución rápida

```bash
git clone https://github.com/danielaPerezA/reto-tecnico-sofka.git
cd reto-tecnico-sofka
```

Antes de ejecutar, cada ejercicio necesita su archivo `env.properties`. El contenido de cada uno está en el paso 2 de su README:

- [Ejercicio 1 · configuración](ejercicio1-saucedemo/README.md#4-ejecución-paso-a-paso)
- [Ejercicio 2 · configuración](ejercicio2-demoblaze/README.md#6-ejecución-paso-a-paso)

| Qué ejecutar | Windows | Linux / macOS |
|---|---|---|
| Ejercicio 1 | `.\gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test` | `./gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test` |
| Ejercicio 2 | `.\gradlew :ejercicio2-demoblaze:clean :ejercicio2-demoblaze:test` | `./gradlew :ejercicio2-demoblaze:clean :ejercicio2-demoblaze:test` |
| Ambos | `.\gradlew clean test` | `./gradlew clean test` |

Al terminar, cada ejercicio actualiza su carpeta `reportes/` con el reporte de la ejecución.

---

## Estructura del repositorio

```
reto-tecnico-sofka/
├── README.md                 Este documento
├── settings.gradle           Declara los dos módulos
├── build.gradle              Configuración común: Java 21, UTF-8, repositorios
├── gradlew / gradlew.bat     Gradle wrapper
├── ejercicio1-saucedemo/     Ejercicio 1: E2E web con Serenity + Screenplay + Playwright
└── ejercicio2-demoblaze/     Ejercicio 2: servicios REST con Karate
```

### ¿Por qué un solo repositorio con dos módulos?

- **Un solo enlace de entrega** con los dos ejercicios.
- **Dependencias aisladas**: Serenity y Karate viven en módulos separados, sin conflictos de versiones.
- **Configuración común** (Java 21, codificación UTF-8) declarada una sola vez en el `build.gradle` raíz.
- **Cada módulo es autosuficiente**: tiene su propio README, conclusiones, configuración y reportes, y se ejecuta de forma independiente.

---

## Convenciones comunes

| Convención | Detalle |
|---|---|
| Idioma | Código, escenarios y documentación en español; sin tildes ni "ñ" en identificadores. |
| Configuración | Variables de entorno con respaldo en `env.properties` (no versionado), leídas por `LectorConfiguracion`. |
| Valores fijos | Centralizados en `ConstantesGenerales` y `ConstantesVariablesEntorno`. |
| Datos de prueba | Generados en cada ejecución con Datafaker; sin datos estáticos ni credenciales en el repositorio. |
| Evidencias | Reporte HTML de cada ejercicio publicado automáticamente en su carpeta `reportes/`. |

---

## Uso de inteligencia artificial

Durante el desarrollo se usó **Claude** (Anthropic) como asistente de IA. El detalle de su uso está en la sección *Uso de inteligencia artificial* del README de cada ejercicio.
