# Ejercicio 1 · Prueba E2E del flujo de compra en Swag Labs

Prueba funcional automatizada (end-to-end) del flujo de compra de [saucedemo.com](https://www.saucedemo.com), construida con **Serenity BDD + Screenplay** y **Playwright** como motor de navegador.

> Hallazgos y conclusiones: [`CONCLUSIONES.md`](CONCLUSIONES.md)

![Java](https://img.shields.io/badge/Java-21-orange)
![Gradle](https://img.shields.io/badge/Gradle-9.8-02303A)
![Serenity BDD](https://img.shields.io/badge/Serenity%20BDD-5.3.9-6DB33F)
![Playwright](https://img.shields.io/badge/Playwright-Java-2EAD33)
![Cucumber](https://img.shields.io/badge/Cucumber-7.34.2-23D96C)
![JUnit](https://img.shields.io/badge/JUnit%20Platform-6.0.3-25A162)

---

## Tabla de contenido

1. [Alcance de la prueba](#1-alcance-de-la-prueba)
2. [Stack tecnológico](#2-stack-tecnológico)
3. [Requisitos previos](#3-requisitos-previos)
4. [Ejecución paso a paso](#4-ejecución-paso-a-paso)
5. [Configuración](#5-configuración)
6. [Reportes y evidencias](#6-reportes-y-evidencias)
7. [Arquitectura y patrón de diseño](#7-arquitectura-y-patrón-de-diseño)
8. [Estructura del proyecto](#8-estructura-del-proyecto)
9. [Decisiones técnicas](#9-decisiones-técnicas)
10. [Selectores utilizados](#10-selectores-utilizados)
11. [Trazabilidad con el enunciado](#11-trazabilidad-con-el-enunciado)
12. [Cómo extender el proyecto](#12-cómo-extender-el-proyecto)
13. [Solución de problemas](#13-solución-de-problemas)
14. [Uso de inteligencia artificial](#14-uso-de-inteligencia-artificial)

---

## 1. Alcance de la prueba

El escenario automatiza el flujo completo de compra exigido por el reto:

| # | Paso del flujo | Validación |
|---|---|---|
| 1 | Autenticarse con el usuario estándar de la tienda | Acceso al inventario |
| 2 | Agregar dos productos al carrito | Ambos productos quedan agregados |
| 3 | Visualizar el carrito | El carrito contiene **exactamente** los productos agregados |
| 4 | Completar el formulario de compra | Datos de envío diligenciados |
| 5 | Finalizar la compra | Se muestra el mensaje **"THANK YOU FOR YOUR ORDER"** |

El escenario está escrito en Gherkin en español:

```gherkin
# language: es
@compra @e2e
Característica: Compra de productos en la tienda Swag Labs

  Antecedentes:
    Dado que el cliente inicia sesión en la tienda como usuario "estandar"

  @compra_exitosa
  Escenario: Compra exitosa de varios productos con datos de envío válidos
    Cuando agrega al carrito los siguientes productos
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Y consulta su carrito de compras
    Entonces debería ver en el carrito los productos agregados
    Cuando realiza la compra con sus datos de envío
    Entonces debería ver el mensaje de confirmación "THANK YOU FOR YOUR ORDER"
```

---

## 2. Stack tecnológico

| Herramienta | Versión | Rol en el proyecto |
|---|---|---|
| **Java** | 21 (LTS) | Lenguaje de la automatización. Se usan `record` y `switch` con expresiones. |
| **Gradle** | 9.8 (wrapper) | Gestión de dependencias y ejecución. El wrapper evita instalar Gradle. |
| **Serenity BDD** | 5.3.9 | Framework de automatización: patrón Screenplay, ejecución y reporte vivo. |
| **serenity-screenplay-playwright** | 5.3.9 | Integración oficial de Screenplay con Playwright (Ability `BrowseTheWebWithPlaywright`, `Target`, interacciones). |
| **Playwright para Java** | Gestionada por Serenity | Motor del navegador. Reemplaza a Selenium WebDriver. |
| **Hamcrest** | Incluida en Serenity | Matchers de las aserciones (`containsInAnyOrder`, `containsStringIgnoringCase`), usados con `seeThat` de Screenplay. |
| **Cucumber** | 7.34.2 | Escenarios BDD en Gherkin (en español). |
| **JUnit Platform** | 6.0.3 | Motor de ejecución; runner basado en `@Suite`. |
| **Datafaker** | 2.7.0 | Generación de datos de envío aleatorios. |
| **SLF4J Simple** | 2.0.20 | Implementación de logs para las librerías internas (evita el aviso *No SLF4J providers were found*). |

### Plugins de Gradle

| Plugin | Uso |
|---|---|
| `java` | Compilación y ejecución de pruebas. |
| `net.serenity-bdd.serenity-gradle-plugin` (5.3.9) | Agrega la tarea `aggregate`, que construye el reporte HTML de Serenity. Está encadenada a `test` con `finalizedBy`, así que el reporte se genera siempre, pase o falle la prueba. Al terminar, la tarea `publicarReporte` lo copia a `reportes/serenity/`. |

### Configuración adicional de la tarea `test`

| Opción | Motivo |
|---|---|
| `jvmArgs '-XX:+EnableDynamicAgentLoading'` | Autoriza el agente de ByteBuddy que Serenity carga en tiempo de ejecución; evita la advertencia de Java 21. |
| `testLogging.showStandardStreams = true` | Muestra en consola la salida de Cucumber durante la ejecución. |

### Tareas de Gradle disponibles

| Tarea | Descripción |
|---|---|
| `:ejercicio1-saucedemo:test` | Ejecuta la prueba y genera el reporte. |
| `:ejercicio1-saucedemo:aggregate` | Regenera el reporte de Serenity a partir de los resultados. |
| `:ejercicio1-saucedemo:publicarReporte` | Copia el reporte a `reportes/serenity/` para versionarlo como evidencia. Se ejecuta automáticamente después de `aggregate`. |
| `:ejercicio1-saucedemo:codegen` | Abre **Playwright Codegen** sobre saucedemo para grabar acciones y obtener selectores. |

---

## 3. Requisitos previos

| Requisito | Verificación |
|---|---|
| JDK 21 | `java -version` |
| Git | `git --version` |
| Conexión a internet | La primera ejecución descarga las dependencias y los navegadores de Playwright. |

> No es necesario instalar Gradle, Node.js ni navegadores: el wrapper de Gradle y Playwright los gestionan.

---

## 4. Ejecución paso a paso

**1. Clonar el repositorio**

```bash
git clone https://github.com/danielaPerezA/reto-tecnico-sofka.git
cd reto-tecnico-sofka
```

**2. Crear el archivo de configuración local**

Crear el archivo `ejercicio1-saucedemo/env.properties` con el siguiente contenido y completar los valores:

```properties
ENV_URL_BASE=https://www.saucedemo.com
ENV_USUARIO_ESTANDAR=
ENV_CLAVE_USUARIOS=
HEADLESS_MODE=false
# chromium | firefox | webkit
ENV_NAVEGADOR=chromium
```

> El usuario estándar y su clave se encuentran publicados en la pantalla de inicio de sesión de [saucedemo.com](https://www.saucedemo.com). Por seguridad, no se incluyen en el repositorio.

**3. Ejecutar la prueba**

```powershell
# Windows
.\gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
```

```bash
# Linux / macOS
./gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
```

**4. Abrir el reporte**

```
ejercicio1-saucedemo/reportes/serenity/index.html
```

> El repositorio ya incluye el reporte de la última ejecución en esa misma ruta, por lo que puede consultarse sin ejecutar la prueba.

También se puede ejecutar desde IntelliJ IDEA con clic derecho sobre `FlujoCompraRunner` → **Run**.

### Ejecución en otros navegadores

Playwright permite correr la misma prueba en los tres motores de navegador. Las variables de entorno del sistema tienen prioridad sobre `env.properties`, así que no hace falta editar el archivo:

```powershell
# Windows (PowerShell)
$env:ENV_NAVEGADOR="firefox"; .\gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
$env:ENV_NAVEGADOR="webkit";  .\gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
```

```bash
# Linux / macOS
ENV_NAVEGADOR=firefox ./gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
ENV_NAVEGADOR=webkit  ./gradlew :ejercicio1-saucedemo:clean :ejercicio1-saucedemo:test
```

---

## 5. Configuración

### Variables de entorno (`env.properties`)

| Variable | Descripción |
|---|---|
| `ENV_URL_BASE` | URL de la tienda. |
| `ENV_USUARIO_ESTANDAR` | Usuario de prueba. |
| `ENV_CLAVE_USUARIOS` | Clave del usuario de prueba. |
| `HEADLESS_MODE` | `true` ejecuta sin ventana; `false` muestra el navegador. |
| `ENV_NAVEGADOR` | `chromium`, `firefox` o `webkit`. |

Las credenciales no se versionan ni se documentan en el repositorio.

**Orden de lectura** (`LectorConfiguracion`):

1. Variable de entorno del sistema (pensado para CI/CD, donde los valores llegan como *secrets*).
2. Archivo `env.properties` en la raíz del módulo (ejecución local).
3. Si no existe en ninguno, la ejecución se detiene con un mensaje que indica qué variable falta.

`env.properties` está en `.gitignore` y no se versiona: cada persona lo crea localmente (paso 2 de la ejecución) y en CI/CD los valores llegan como variables de entorno.

### Archivos de configuración del framework

| Archivo | Contenido |
|---|---|
| `src/test/resources/serenity.conf` | Nombre del proyecto en el reporte y política de capturas (`FOR_FAILURES`). |
| `FlujoCompraRunner.java` | Paquete de features, *glue*, plugin de reporte de Serenity y filtro por tag `@compra`. |

---

## 6. Reportes y evidencias

| Evidencia | Ubicación |
|---|---|
| Reporte HTML de Serenity (versionado) | `reportes/serenity/index.html` |
| Reporte HTML de Serenity (salida original) | `target/site/serenity/index.html` (no se versiona) |
| Capturas de pantalla | Dentro del reporte, solo en pasos fallidos (`take.screenshots = FOR_FAILURES`). |
| Salida de consola | Formato `pretty` de Cucumber durante la ejecución. |

El reporte de Serenity muestra cada paso del Gherkin, las Tasks que lo componen y cada interacción con su valor (por ejemplo, los datos aleatorios usados en el formulario), lo que permite reconstruir cualquier ejecución.

**¿Por qué una carpeta `reportes/`?** La carpeta `target/` contiene archivos generados y está excluida del repositorio. Para que el evaluador pueda revisar la evidencia sin ejecutar nada, la tarea `publicarReporte` sincroniza el reporte en `reportes/serenity/` después de cada ejecución; esa carpeta sí se versiona.

---

## 7. Arquitectura y patrón de diseño

El proyecto implementa el patrón **Screenplay**: las pruebas se describen desde la perspectiva de un **Actor** que tiene **Abilities**, ejecuta **Tasks** y hace **Questions** sobre el estado del sistema.

```mermaid
flowchart LR
    F["Feature<br/>(Gherkin en español)"] --> S["Step Definitions"]
    S --> A["Actor 'Cliente'"]
    H["Hooks"] -- "Ability:<br/>BrowseTheWebWithPlaywright" --> A
    A -- "attemptsTo" --> T["Tasks"]
    A -- "should(seeThat)" --> Q["Questions"]
    T --> UI["UserInterfaces<br/>(Targets)"]
    Q --> UI
    UI --> PW["Playwright"]
    PW --> APP["saucedemo.com"]
    D["Data<br/>(usuarios / clientes)"] --> S
    C["LectorConfiguracion<br/>(entorno / env.properties)"] --> D
    C --> H
```

| Capa | Responsabilidad | Ejemplo |
|---|---|---|
| **Feature** | Describe el comportamiento en lenguaje de negocio. | `compra_exitosa.feature` |
| **Step Definitions** | Traducen cada paso del Gherkin a Tasks y Questions. No conocen la UI. | `CompraStepDefinitions` |
| **Hooks** | Preparan el escenario: navegador, modo headless y actor. | `ConfiguracionEscenarioHooks` |
| **Tasks** | Acciones de negocio compuestas por interacciones. | `RealizarCompra.con(datosCliente)` |
| **Questions** | Consultan el estado de la aplicación para validarlo. | `ProductosEnCarrito.listados()` |
| **UserInterfaces** | Solo selectores (`Target`) agrupados por pantalla. | `InventarioPage.BOTON_AGREGAR_PRODUCTO` |
| **Models** | Objetos de datos inmutables (`record`). | `DatosCliente`, `CredencialesUsuario` |
| **Data** | Origen de los datos de prueba. | `DataUsuarios`, `DataClientes` |
| **Utils** | Lectura de configuración y constantes. Ninguna otra clase declara valores fijos. | `LectorConfiguracion`, `ConstantesGenerales`, `ConstantesVariablesEntorno` |

### Principios SOLID aplicados

| Principio | Aplicación |
|---|---|
| **S** – Responsabilidad única | Cada Task representa una sola acción de negocio, cada Question una sola consulta y cada Page solo contiene selectores. |
| **O** – Abierto/cerrado | Un producto, usuario, navegador o ambiente nuevo se agrega desde el feature o la configuración, sin modificar clases existentes. |
| **L** – Sustitución de Liskov | Todas las Tasks son `Performable` y se combinan de forma intercambiable dentro de `attemptsTo(...)`. |
| **I** – Segregación de interfaces | Screenplay separa `Task`, `Question` e interacciones en contratos pequeños y específicos. |
| **D** – Inversión de dependencias | Los steps dependen de Tasks y Questions, no de Playwright. El navegador llega al actor como una *Ability* inyectada por el `Cast`. |

---

## 8. Estructura del proyecto

```
ejercicio1-saucedemo/
├── build.gradle                         Dependencias, plugin de Serenity y tareas codegen y publicarReporte
├── env.properties                       Configuración local (no se versiona)
├── README.md                            Este documento
├── CONCLUSIONES.md                      Hallazgos y conclusiones
├── reportes/serenity/                   Reporte de Serenity de la última ejecución (evidencia)
└── src/test/
    ├── java/com/reto/saucedemo/
    │   ├── data/
    │   │   ├── DataUsuarios.java            Usuarios por tipo, leídos desde la configuración
    │   │   └── DataClientes.java            Datos de envío aleatorios con Datafaker
    │   ├── models/
    │   │   ├── CredencialesUsuario.java     record (usuario, clave); oculta la clave en toString
    │   │   └── DatosCliente.java            record (nombre, apellido, codigoPostal)
    │   ├── questions/
    │   │   ├── ProductosEnCarrito.java      Nombres de los productos listados en el carrito
    │   │   └── MensajeConfirmacionOrden.java Texto del encabezado de confirmación
    │   ├── runners/
    │   │   └── FlujoCompraRunner.java       Suite de JUnit Platform con el motor de Cucumber
    │   ├── stepdefinitions/
    │   │   ├── CompraStepDefinitions.java   Steps del flujo de compra
    │   │   └── hooks/
    │   │       └── ConfiguracionEscenarioHooks.java  Navegador, headless y actor "Cliente"
    │   ├── tasks/
    │   │   ├── IniciarSesion.java           Abre la tienda y se autentica
    │   │   ├── AgregarProductosAlCarrito.java Agrega cada producto recibido del feature
    │   │   ├── AbrirCarritoCompras.java     Abre el carrito desde el inventario
    │   │   └── RealizarCompra.java          Checkout, formulario, continuar y finalizar
    │   ├── userinterfaces/
    │   │   ├── InicioSesionPage.java
    │   │   ├── InventarioPage.java
    │   │   ├── CarritoPage.java
    │   │   ├── InformacionClientePage.java
    │   │   ├── ResumenCompraPage.java
    │   │   └── CompraFinalizadaPage.java
    │   └── utils/
    │       ├── LectorConfiguracion.java     Lee variables del sistema o de env.properties
    │       └── constantes/
    │           ├── ConstantesGenerales.java         Actor, navegadores soportados y valores fijos del proyecto
    │           └── ConstantesVariablesEntorno.java  Nombres de las variables de configuración
    └── resources/
        ├── features/compra/compra_exitosa.feature
        └── serenity.conf
```

---

## 9. Decisiones técnicas

### 9.1 ¿Por qué Serenity BDD?

- Es el framework sugerido por el enunciado.
- Su **reporte vivo** documenta cada paso, Task e interacción sin código adicional, lo que sirve como evidencia para el evaluador.
- Trae una implementación madura del patrón **Screenplay**.

### 9.2 ¿Por qué Playwright como motor del navegador?

Serenity se usa tradicionalmente con Selenium WebDriver. En este proyecto se reemplazó por **Playwright** mediante el módulo oficial `serenity-screenplay-playwright`:

| Ventaja de Playwright | Cómo se refleja en el proyecto |
|---|---|
| **Auto-waiting**: espera a que el elemento sea visible, estable y accionable antes de interactuar. | No hay `Thread.sleep` ni esperas fijas. La única espera explícita es `waitFor()` en `ProductosEnCarrito`, porque la lectura de una lista completa (`allTextContents()`) no espera por sí sola. |
| **Selectores propios**, más expresivos que CSS o XPath. | El botón "Add to cart" se localiza por el nombre del producto con `:has(...)` y `:text-is(...)`. |
| **Multinavegador real**: Chromium, Firefox y WebKit (motor de Safari). | El navegador se cambia con la variable `ENV_NAVEGADOR`, sin tocar código. |
| **Instalación autocontenida**: descarga sus propios navegadores. | No hace falta instalar navegadores ni drivers en la máquina. |
| **Herramientas de apoyo** (Codegen, Inspector). | Tarea `codegen` en Gradle para obtener y verificar selectores. |

### 9.3 ¿Por qué Screenplay y no Page Object Model?

- **Legibilidad**: el código se lee como el negocio: `cliente.attemptsTo(RealizarCompra.con(datos))`.
- **Reutilización**: cada Task es independiente y se compone con otras. Un escenario nuevo reutiliza Tasks existentes en lugar de duplicar métodos de páginas.
- **Separación de responsabilidades**: las Pages solo guardan selectores; la lógica vive en Tasks y las validaciones en Questions.

### 9.4 ¿Por qué Cucumber con Gherkin en español?

- Los escenarios quedan como **especificación ejecutable** que el equipo de negocio puede leer.
- El idioma del Gherkin coincide con el idioma del dominio y del equipo.
- El encabezado `# language: es` permite usar `Característica`, `Escenario`, `Dado`, `Cuando` y `Entonces`.

### 9.5 Código en español

Clases, métodos, variables y paquetes están en español para que el código sea coherente con el Gherkin y con el dominio. Se evitaron tildes y la letra "ñ" en los identificadores para no tener problemas de codificación entre sistemas operativos. Las palabras reservadas de Java y la API de Serenity se mantienen en inglés.

### 9.6 Granularidad de las Tasks

| Task | Por qué es una Task independiente |
|---|---|
| `IniciarSesion` | Precondición de cualquier escenario de la tienda. |
| `AgregarProductosAlCarrito` | Recibe una lista, así que sirve para uno o varios productos. |
| `AbrirCarritoCompras` | El enunciado exige visualizar el carrito y en ese punto se hace una validación. |
| `RealizarCompra` | El checkout (datos, continuar y finalizar) es un único proceso de negocio. |

### 9.7 Selectores con `data-test`

La aplicación expone el atributo `data-test` en sus elementos. Se usó como estrategia principal porque **no depende del diseño ni de la estructura del DOM**, a diferencia de un XPath posicional, que se rompe ante cualquier cambio visual.

El botón de agregar es un `Target` **parametrizado**: una sola constante sirve para cualquier producto.

```java
public static final Target BOTON_AGREGAR_PRODUCTO = Target.the("botón agregar {0}")
        .locatedBy("[data-test='inventory-item']:has([data-test='inventory-item-name']:text-is('{0}')) button");

// Uso en la Task
Click.on(BOTON_AGREGAR_PRODUCTO.of("Sauce Labs Backpack"))
```

### 9.8 Gestión de datos de prueba

| Dato | Origen | Motivo |
|---|---|---|
| URL, usuario, clave | Variables de entorno o `env.properties` | Nada sensible queda en el código ni en el feature; cambiar de ambiente no requiere recompilar. |
| Tipo de usuario | Feature (`"estandar"`) | El feature habla en términos de negocio; `DataUsuarios.porTipo(...)` lo traduce a credenciales. |
| Productos | Feature (DataTable) | Agregar o cambiar productos no requiere tocar código. |
| Datos de envío | Datafaker (aleatorios) | Evita depender de datos fijos y cubre más variaciones. |

Los productos agregados se guardan en la **memoria del actor** (`remember` / `recall`). Así el carrito se valida contra lo que realmente se agregó, no contra una lista repetida.

### 9.9 Validaciones

| Validación | Implementación | Detalle |
|---|---|---|
| Productos en el carrito | `containsInAnyOrder` | Exige exactamente los productos agregados, ni más ni menos, sin importar el orden. |
| Mensaje de confirmación | `containsStringIgnoringCase` | La página muestra "Thank you for your order!" y el enunciado pide "THANK YOU FOR YOUR ORDER": se compara sin distinguir mayúsculas y aceptando el signo final. |

### 9.10 Configuración y ejecución

- **Actor único "Cliente"**, creado en los hooks: el actor representa al usuario de la tienda, no a quien ejecuta la prueba.
- **`drawTheCurtain()` al final de cada escenario**: cierra el navegador y garantiza que los escenarios sean independientes.
- **Capturas solo en fallos** (`FOR_FAILURES`): tomar una captura por cada interacción hacía parpadear el navegador y alargaba la ejecución.
- **Runner con `@SelectPackages("features.compra")`**: forma recomendada por Cucumber para seleccionar un paquete de features.
- **Multi-módulo de Gradle**: el Ejercicio 1 y el Ejercicio 2 viven en módulos separados del mismo repositorio, cada uno con sus propias dependencias.

---

## 10. Selectores utilizados

| Pantalla | Target | Selector |
|---|---|---|
| Inicio de sesión | `CAMPO_USUARIO` | `[data-test='username']` |
| | `CAMPO_CLAVE` | `[data-test='password']` |
| | `BOTON_INGRESAR` | `[data-test='login-button']` |
| Inventario | `BOTON_AGREGAR_PRODUCTO` | `[data-test='inventory-item']:has([data-test='inventory-item-name']:text-is('{0}')) button` |
| | `ICONO_CARRITO` | `[data-test='shopping-cart-link']` |
| Carrito | `NOMBRES_PRODUCTOS` | `[data-test='inventory-item-name']` |
| | `BOTON_CHECKOUT` | `[data-test='checkout']` |
| Información del cliente | `CAMPO_NOMBRE` | `[data-test='firstName']` |
| | `CAMPO_APELLIDO` | `[data-test='lastName']` |
| | `CAMPO_CODIGO_POSTAL` | `[data-test='postalCode']` |
| | `BOTON_CONTINUAR` | `[data-test='continue']` |
| Resumen | `BOTON_FINALIZAR` | `[data-test='finish']` |
| Compra finalizada | `MENSAJE_CONFIRMACION` | `[data-test='complete-header']` |

---

## 11. Trazabilidad con el enunciado

| Requisito del reto | Paso Gherkin | Task / Question |
|---|---|---|
| Autenticarse con el usuario estándar | `Dado que el cliente inicia sesión en la tienda como usuario "estandar"` | `IniciarSesion` |
| Agregar dos productos al carrito | `Cuando agrega al carrito los siguientes productos` | `AgregarProductosAlCarrito` |
| Visualizar el carrito | `Y consulta su carrito de compras` / `Entonces debería ver en el carrito los productos agregados` | `AbrirCarritoCompras` / `ProductosEnCarrito` |
| Completar el formulario de compra y finalizar | `Cuando realiza la compra con sus datos de envío` | `RealizarCompra` |
| Confirmación "THANK YOU FOR YOUR ORDER" | `Entonces debería ver el mensaje de confirmación "THANK YOU FOR YOUR ORDER"` | `MensajeConfirmacionOrden` |

---

## 12. Cómo extender el proyecto

| Necesidad | Qué hacer |
|---|---|
| Probar otros productos | Cambiar o agregar filas en la DataTable del feature. |
| Nuevo tipo de usuario (por ejemplo, un usuario bloqueado) | Agregar la variable en `env.properties`, su constante y un `case` en `DataUsuarios.porTipo(...)`. |
| Otro navegador | Cambiar `ENV_NAVEGADOR` a `firefox` o `webkit`. |
| Otro ambiente | Cambiar `ENV_URL_BASE`. |
| Nuevo escenario | Escribir el Gherkin y reutilizar las Tasks y Questions existentes; crear solo las acciones nuevas. |
| Obtener selectores de una pantalla nueva | Ejecutar `.\gradlew :ejercicio1-saucedemo:codegen`. |

---

## 13. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `No se encontró la variable 'ENV_...'` | Falta `env.properties` o una variable. | Crear `env.properties` con todas las variables (paso 2 de la ejecución). |
| `Navegador no soportado por Playwright` | Valor inválido en `ENV_NAVEGADOR`. | Usar `chromium`, `firefox` o `webkit`. |
| La primera ejecución tarda varios minutos | Descarga de dependencias y navegadores de Playwright. | Es normal; las siguientes ejecuciones son rápidas. |
| No aparece el reporte | La tarea `aggregate` no se ejecutó. | Ejecutar `.\gradlew :ejercicio1-saucedemo:aggregate` (también actualiza `reportes/serenity/`). |

---

## 14. Uso de inteligencia artificial

Durante el desarrollo se usó **Claude** (Anthropic) como asistente de IA. Su uso se declara de forma explícita por transparencia.

| Actividad | Apoyo de la IA | Responsabilidad propia |
|---|---|---|
| Selección del stack | Investigación de versiones compatibles entre Serenity, Playwright, Cucumber y JUnit. | Elección final de las herramientas y de su alcance. |
| Diseño de la solución | Propuestas de estructura, patrones y alternativas de diseño. | Definición de las convenciones: Screenplay, código en español, constantes centralizadas, manejo de variables de entorno y granularidad de las Tasks. |
| Implementación | Borradores de clases y configuración. | Revisión, ajuste y simplificación del código según el estilo del proyecto. |
| Validación | Análisis de errores y advertencias de ejecución. | Prueba exploratoria, ejecución de la suite, verificación de selectores y del reporte. |
| Documentación | Redacción inicial de este README y de las conclusiones. | Revisión del contenido y de las decisiones documentadas. |

Todo el código fue ejecutado, revisado y validado antes de su entrega.

