# Ejercicio 2 · Pruebas de servicios REST de Demoblaze (signup y login)

Pruebas automatizadas de los servicios de **registro** y **inicio de sesión** de [demoblaze.com](https://www.demoblaze.com), construidas con **Karate**.

> Hallazgos y conclusiones: [`CONCLUSIONES.md`](CONCLUSIONES.md)

![Java](https://img.shields.io/badge/Java-21-orange)
![Gradle](https://img.shields.io/badge/Gradle-9.8-02303A)
![Karate](https://img.shields.io/badge/Karate-1.5.2-1E88E5)
![JUnit](https://img.shields.io/badge/JUnit-5.11-25A162)

---

## Tabla de contenido

1. [Alcance de la prueba](#1-alcance-de-la-prueba)
2. [Servicios bajo prueba](#2-servicios-bajo-prueba)
3. [Entradas y salidas por caso](#3-entradas-y-salidas-por-caso)
4. [Stack tecnológico](#4-stack-tecnológico)
5. [Requisitos previos](#5-requisitos-previos)
6. [Ejecución paso a paso](#6-ejecución-paso-a-paso)
7. [Configuración](#7-configuración)
8. [Reportes y evidencias](#8-reportes-y-evidencias)
9. [Arquitectura de la solución](#9-arquitectura-de-la-solución)
10. [Estructura del proyecto](#10-estructura-del-proyecto)
11. [Decisiones técnicas](#11-decisiones-técnicas)
12. [Trazabilidad con el enunciado](#12-trazabilidad-con-el-enunciado)
13. [Cómo extender el proyecto](#13-cómo-extender-el-proyecto)
14. [Solución de problemas](#14-solución-de-problemas)
15. [Uso de inteligencia artificial](#15-uso-de-inteligencia-artificial)

---

## 1. Alcance de la prueba

| # | Caso del enunciado | Feature | Tag |
|---|---|---|---|
| 1 | Crear un nuevo usuario en signup | `registro_usuario.feature` | `@registro_exitoso` |
| 2 | Intentar crear un usuario ya existente | `registro_usuario.feature` | `@registro_usuario_existente` |
| 3 | Usuario y password correcto en login | `inicio_sesion.feature` | `@inicio_sesion_exitoso` |
| 4 | Usuario y password incorrecto en login | `inicio_sesion.feature` | `@inicio_sesion_clave_incorrecta` |
| 5 | *Adicional:* login con un usuario inexistente | `inicio_sesion.feature` | `@inicio_sesion_usuario_inexistente` |

El caso 4 del enunciado ("usuario y password incorrecto") se cubre con dos variantes, porque el servicio responde distinto según cuál dato es el incorrecto: **password incorrecto** para un usuario que existe y **usuario que no existe**.

---

## 2. Servicios bajo prueba

| Servicio | Método | URL |
|---|---|---|
| Registro | `POST` | `https://api.demoblaze.com/signup` |
| Inicio de sesión | `POST` | `https://api.demoblaze.com/login` |

Ambos reciben el mismo cuerpo JSON:

```json
{
  "username": "<usuario>",
  "password": "<clave codificada en Base64>"
}
```

> El front de demoblaze.com codifica la clave en **Base64** antes de enviarla. Las pruebas replican ese comportamiento para consumir los servicios igual que la aplicación real.

---

## 3. Entradas y salidas por caso

| Caso | Entrada | Salida esperada |
|---|---|---|
| Registro de usuario nuevo | Usuario aleatorio no registrado + clave aleatoria | `HTTP 200` y cuerpo `""` (sin `errorMessage`) |
| Registro de usuario existente | Usuario registrado previamente en el mismo escenario | `HTTP 200` y `{"errorMessage": "This user already exist."}` |
| Login correcto | Usuario registrado + su clave | `HTTP 200` y un texto con el formato `"Auth_token: <token>"` |
| Login con password incorrecto | Usuario registrado + otra clave aleatoria | `HTTP 200` y `{"errorMessage": "Wrong password."}` |
| Login con usuario inexistente | Usuario aleatorio no registrado | `HTTP 200` y `{"errorMessage": "User does not exist."}` |

**Captura de salidas:** cada escenario imprime la respuesta con `print` y el reporte de Karate registra, para cada petición, la URL, los encabezados, el cuerpo enviado y el cuerpo recibido. Las salidas reales de la última ejecución quedan en [`reportes/karate`](reportes/karate).

Los mensajes esperados están centralizados en [`src/test/resources/esperados/mensajes_esperados.json`](src/test/resources/esperados/mensajes_esperados.json).

---

## 4. Stack tecnológico

| Herramienta | Versión | Rol en el proyecto |
|---|---|---|
| **Java** | 21 (LTS) | Lenguaje de las clases de soporte (configuración y datos). |
| **Gradle** | 9.8 (wrapper) | Gestión de dependencias y ejecución. |
| **Karate** (`karate-junit5`) | 1.5.2 | DSL para pruebas de servicios REST: peticiones, aserciones con `match` y reporte HTML. |
| **JUnit 5** | 5.11 (incluido en Karate) | Motor de ejecución del runner. |
| **Datafaker** | 2.7.0 | Usuarios y claves aleatorios. |

### Tareas de Gradle

| Tarea | Descripción |
|---|---|
| `:ejercicio2-demoblaze:test` | Ejecuta las pruebas. Siempre se ejecuta, aunque el código no cambie (`upToDateWhen { false }`), porque prueba servicios externos. |
| `:ejercicio2-demoblaze:publicarReporte` | Copia el reporte de Karate a `reportes/karate/`. Se ejecuta automáticamente después de `test`. |

---

## 5. Requisitos previos

| Requisito | Verificación |
|---|---|
| JDK 21 | `java -version` |
| Git | `git --version` |
| Conexión a internet | Descarga de dependencias y acceso a `api.demoblaze.com`. |

---

## 6. Ejecución paso a paso

**1. Clonar el repositorio**

```bash
git clone https://github.com/danielaPerezA/reto-tecnico-sofka.git
cd reto-tecnico-sofka
```

**2. Crear el archivo de configuración local** `ejercicio2-demoblaze/env.properties`:

```properties
ENV_URL_API=https://api.demoblaze.com
```

**3. Ejecutar las pruebas**

```powershell
# Windows
.\gradlew :ejercicio2-demoblaze:clean :ejercicio2-demoblaze:test
```

```bash
# Linux / macOS
./gradlew :ejercicio2-demoblaze:clean :ejercicio2-demoblaze:test
```

**4. Abrir el reporte**

```
ejercicio2-demoblaze/reportes/karate/karate-summary.html
```

### Ejecutar solo un grupo de casos

```powershell
# Solo registro
.\gradlew :ejercicio2-demoblaze:test "-Dkarate.options=--tags @registro"

# Solo inicio de sesión
.\gradlew :ejercicio2-demoblaze:test "-Dkarate.options=--tags @inicio_sesion"
```

El `build.gradle` reenvía la propiedad `karate.options` a la JVM de las pruebas, por eso el filtro funciona desde la consola.

---

## 7. Configuración

| Variable | Descripción |
|---|---|
| `ENV_URL_API` | URL base de los servicios de demoblaze. |

**Orden de lectura** (`LectorConfiguracion`, compartido con el Ejercicio 1):

1. Variable de entorno del sistema (CI/CD).
2. Archivo `env.properties` en la raíz del módulo (ejecución local).
3. Si no existe en ninguno, la ejecución se detiene con un mensaje que indica qué variable falta.

`env.properties` está en `.gitignore`. Este ejercicio no usa credenciales fijas: los usuarios y claves se generan en cada ejecución.

| Archivo | Contenido |
|---|---|
| `karate-config.js` | Configuración global: URL base, tiempos de espera, acceso a `DataUsuarios` y mensajes esperados. Se ejecuta antes de cada escenario. |
| `logback-test.xml` | Nivel de logs: Karate muestra cada petición y respuesta; las librerías internas solo muestran advertencias. |
| `plantillas/solicitud_autenticacion.json` | Plantilla del cuerpo de las peticiones, con expresiones `#(usuario)` y `#(claveCodificada)`. |
| `esperados/mensajes_esperados.json` | Mensajes de respuesta esperados del servicio. |

---

## 8. Reportes y evidencias

| Evidencia | Ubicación |
|---|---|
| Reporte de Karate (versionado) | `reportes/karate/karate-summary.html` |
| Reporte de Karate (salida original) | `build/karate-reports/` (no se versiona) |
| Salidas impresas | Mensajes `Salida - ...` en la consola y en el reporte. |

El reporte de Karate muestra cada petición y respuesta completas, que es la evidencia de las **entradas y salidas** pedidas en el enunciado. La tarea `publicarReporte` lo sincroniza en `reportes/karate/` para que el evaluador lo revise sin ejecutar nada.

---

## 9. Arquitectura de la solución

```mermaid
flowchart LR
    R["AutenticacionRunner<br/>(JUnit 5)"] --> F["Features<br/>registro / inicio de sesión"]
    C["karate-config.js"] --> F
    F -- "call (precondición)" --> P["comunes/registrar_usuario.feature"]
    F --> D["DataUsuarios<br/>(Datafaker + Base64)"]
    F --> T["solicitud_autenticacion.json"]
    F --> M["mensajes_esperados.json"]
    C --> L["LectorConfiguracion<br/>(entorno / env.properties)"]
    F --> API["api.demoblaze.com"]
```

| Componente | Responsabilidad |
|---|---|
| **Runner** | Punto de entrada de JUnit 5; ejecuta los features de `features/autenticacion`. |
| **karate-config.js** | Carga la configuración global una vez por escenario. |
| **Features** | Casos de prueba: petición, respuesta y aserciones. |
| **Feature reutilizable** (`@ignore`) | Registra un usuario como precondición; no se ejecuta por sí solo. |
| **DataUsuarios** | Genera usuarios y claves únicos, y codifica la clave en Base64. |
| **Plantillas JSON** | Cuerpo de la petición y mensajes esperados, separados del código. |
| **LectorConfiguracion / Constantes** | Lectura de variables y valores fijos centralizados. |

---

## 10. Estructura del proyecto

```
ejercicio2-demoblaze/
├── build.gradle                         Dependencias, tarea test y publicarReporte
├── env.properties                       Configuración local (no se versiona)
├── README.md                            Este documento
├── CONCLUSIONES.md                      Hallazgos y conclusiones
├── reportes/karate/                     Reporte de Karate de la última ejecución (evidencia)
└── src/test/
    ├── java/com/reto/demoblaze/
    │   ├── data/
    │   │   └── DataUsuarios.java            Usuarios y claves aleatorios; codificación Base64
    │   ├── runners/
    │   │   └── AutenticacionRunner.java     Runner de Karate sobre JUnit 5
    │   └── utils/
    │       ├── LectorConfiguracion.java     Lee variables del sistema o de env.properties
    │       └── constantes/
    │           ├── ConstantesGenerales.java         Prefijo de usuario, idioma y longitudes de clave
    │           └── ConstantesVariablesEntorno.java  Nombres de las variables de configuración
    └── resources/
        ├── karate-config.js
        ├── logback-test.xml
        ├── plantillas/
        │   └── solicitud_autenticacion.json   Cuerpo de las peticiones
        ├── esperados/
        │   └── mensajes_esperados.json        Respuestas esperadas del servicio
        └── features/
            ├── autenticacion/
            │   ├── registro_usuario.feature
            │   └── inicio_sesion.feature
            └── comunes/
                └── registrar_usuario.feature
```

---

## 11. Decisiones técnicas

### 11.1 ¿Por qué Karate?

- Es la herramienta sugerida por el enunciado.
- Su DSL permite escribir la petición, la respuesta y las aserciones directamente en el `.feature`, **sin step definitions en Java**. Para cuatro casos de API es la opción con menos código.
- `match` compara estructuras JSON completas y admite marcadores como `#regex`, útiles para validar el token sin conocer su valor.
- El reporte HTML registra cada petición y respuesta automáticamente, que es justo la evidencia de entradas y salidas que pide el reto.

### 11.2 ¿Por qué Karate 1.5.2 y no 2.x?

Karate 2.x es una reescritura reciente del framework. Se eligió **1.5.2**, la última versión estable de la línea 1.x, porque cuenta con documentación y ejemplos abundantes y es la versión más extendida en proyectos actuales. La migración a 2.x queda como mejora futura.

### 11.3 Datos aleatorios y escenarios independientes

- Cada escenario genera **su propio usuario** (prefijo `qa_sofka_` + nombre aleatorio + marca de tiempo). Así las pruebas se pueden repetir sin limpiar datos y sin depender del orden de ejecución.
- Los casos que necesitan un usuario existente lo crean como **precondición** con `call` al feature reutilizable `registrar_usuario.feature`. No dependen de otro escenario ni de datos fijos en el servidor.
- Las claves también son aleatorias: no hay credenciales en el repositorio.

### 11.4 Clave en Base64

El front de demoblaze codifica la clave en Base64 antes de enviarla (se puede comprobar en la pestaña **Network** de las DevTools al registrarse o iniciar sesión). `DataUsuarios.codificarClave(...)` replica ese comportamiento para que las pruebas consuman el servicio igual que la aplicación.

### 11.5 Separación de datos y código

| Ubicación | Contenido |
|---|---|
| `src/test/java/.../data/` | **Código** que genera datos en cada ejecución (`DataUsuarios`). |
| `src/test/resources/plantillas/` | **Plantillas** fijas del cuerpo de las peticiones. |
| `src/test/resources/esperados/` | **Respuestas esperadas** del servicio. |

- **Cuerpo de la petición** en una plantilla JSON reutilizada por los dos servicios.
- **Mensajes esperados** en un JSON: si el servicio cambia un texto, se ajusta un solo archivo.
- **Variables de entorno y constantes** con el mismo patrón del Ejercicio 1 (`LectorConfiguracion`, `ConstantesVariablesEntorno`, `ConstantesGenerales`).

### 11.6 Código y escenarios en español

Clases, métodos, nombres de escenarios y tags están en español. Las palabras clave de Karate (`Feature`, `Scenario`, `Given`, `url`, `path`, `request`, `method`, `status`, `match`) se mantienen en inglés porque forman parte del DSL de la herramienta.

---

## 12. Trazabilidad con el enunciado

| Requisito | Escenario | Validación principal |
|---|---|---|
| Crear un nuevo usuario en signup | `Crear un nuevo usuario` | Status 200 y respuesta sin `errorMessage` |
| Intentar crear un usuario ya existente | `Intentar crear un usuario ya existente` | `errorMessage` = mensaje de usuario existente |
| Usuario y password correcto en login | `Usuario y password correctos` | Respuesta con formato `Auth_token: <token>` |
| Usuario y password incorrecto en login | `Usuario correcto y password incorrecto` / `Usuario inexistente` | `errorMessage` = clave incorrecta / usuario inexistente |
| Identificar entradas y capturar salidas | Todos | `print` de cada salida + peticiones y respuestas en el reporte |

---

## 13. Cómo extender el proyecto

| Necesidad | Qué hacer |
|---|---|
| Nuevo caso de un servicio existente | Agregar un `Scenario` al feature correspondiente reutilizando la plantilla JSON. |
| Nuevo servicio | Crear un feature en `features/` y, si aplica, su plantilla en `plantillas/`. |
| Otro ambiente | Cambiar `ENV_URL_API`. |
| Cambio en un mensaje del servicio | Actualizar `esperados/mensajes_esperados.json`. |
| Validar el esquema completo de la respuesta | Agregar un JSON de esquema con marcadores de Karate (`#string`, `#number`...) y compararlo con `match`. |

---

## 14. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `No se encontró la variable 'ENV_URL_API'` | Falta `env.properties`. | Crearlo (paso 2 de la ejecución). |
| Falla por tiempo de espera | El servicio no respondió a tiempo. | Reintentar; ajustar `connectTimeout` / `readTimeout` en `karate-config.js`. |
| Un mensaje de error no coincide | El servicio cambió su texto. | Comparar con la salida del reporte y actualizar `mensajes_esperados.json`. |
| No aparece `reportes/karate` | La tarea `publicarReporte` no se ejecutó. | Ejecutar `.\gradlew :ejercicio2-demoblaze:publicarReporte`. |

---

## 15. Uso de inteligencia artificial

Durante el desarrollo se usó **Claude** (Anthropic) como asistente de IA. Su uso se declara de forma explícita por transparencia.

| Actividad | Apoyo de la IA | Responsabilidad propia |
|---|---|---|
| Selección del stack | Investigación de versiones de Karate y compatibilidad con Java 21. | Elección final de la herramienta y la versión. |
| Diseño de la solución | Propuestas de estructura, reutilización de precondiciones y manejo de datos. | Definición de las convenciones del proyecto, alineadas con el Ejercicio 1. |
| Implementación | Borradores de features, configuración y clases de soporte. | Revisión y ajuste del código. |
| Validación | Análisis de errores de ejecución. | Ejecución de la suite y verificación de entradas y salidas en el reporte. |
| Documentación | Redacción inicial de este README y de las conclusiones. | Revisión del contenido y de las decisiones documentadas. |

Todo el código fue ejecutado, revisado y validado antes de su entrega.
