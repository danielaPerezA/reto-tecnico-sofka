# Ejercicio 1 · Conclusiones y hallazgos

Prueba E2E del flujo de compra en [saucedemo.com](https://www.saucedemo.com) con Serenity BDD, Screenplay y Playwright.

---

## 1. Resumen de la ejecución

| Dato | Valor |
|---|---|
| Fecha de ejecución | `09-12-2026` |
| Navegador(es) | `chromium` |
| Escenarios ejecutados | `1` |
| Escenarios exitosos | `1` |
| Duración total | `15s` |
| Reporte | [`reportes/serenity/index.html`](reportes/serenity/index.html) |

---

## 2. Hallazgos

### H1 · Diferencia de texto en el mensaje de confirmación

| | |
|---|---|
| **Esperado según el enunciado** | `THANK YOU FOR YOUR ORDER` |
| **Mostrado por la aplicación** | `Thank you for your order!` |
| **Impacto** | Una comparación exacta haría fallar la prueba aunque la compra sea exitosa. |
| **Tratamiento** | La validación compara sin distinguir mayúsculas (`containsStringIgnoringCase`) y verifica que el mensaje **contenga** el texto esperado, aceptando el signo de exclamación final. |

### H2 · La aplicación está preparada para automatización

Todos los elementos del flujo exponen el atributo `data-test`. Gracias a eso, los 13 selectores del proyecto son estables y no dependen del diseño ni de la estructura del DOM. No fue necesario usar XPath.

### H3 · Botones de agregar sin identificador por posición

Los botones "Add to cart" se distinguen solo por el producto al que pertenecen. En lugar de crear un selector por producto, se usó un único `Target` parametrizado con selectores propios de Playwright (`:has(...)` y `:text-is(...)`), que localiza el botón a partir del nombre exacto del producto.

### H4 · Credenciales públicas en la pantalla de inicio

La pantalla de inicio de sesión de saucedemo muestra en texto plano los usuarios y la clave de prueba. Es aceptable en un sitio de demostración, pero en una aplicación real sería un hallazgo de seguridad.

---

## 3. Elección de herramientas

### Serenity BDD

| Motivo | Detalle |
|---|---|
| Sugerido por el enunciado | Es el framework deseable del reto. |
| Reporte vivo | Documenta cada paso, Task e interacción sin código adicional; sirve como evidencia para el evaluador. |
| Screenplay maduro | Trae Actor, Tasks, Questions y Abilities listos para usar. |

### Playwright (en lugar de Selenium WebDriver)

| Motivo | Resultado en el proyecto |
|---|---|
| **Auto-waiting** | No hay `Thread.sleep` ni esperas fijas; la única espera explícita (`waitFor()`) está en la lectura de la lista del carrito. |
| **Selectores más expresivos** | Un solo `Target` dinámico resuelve el botón de cualquier producto. |
| **Multinavegador** (Chromium, Firefox, WebKit) | La misma prueba corre en los tres motores cambiando solo `ENV_NAVEGADOR`. |
| **Instalación autocontenida** | No requiere instalar navegadores ni drivers. |
| **Codegen e Inspector** | Herramientas para obtener y verificar selectores (tarea `codegen`). |
| **Integración oficial con Serenity** | El módulo `serenity-screenplay-playwright` conserva el patrón Screenplay y el reporte de Serenity. |

### Screenplay (en lugar de Page Object Model)

| Motivo | Detalle |
|---|---|
| Legibilidad | El código se lee como el negocio: `cliente.attemptsTo(RealizarCompra.con(datos))`. |
| Reutilización | Las Tasks se componen entre sí; un escenario nuevo reutiliza las existentes. |
| Responsabilidad única | Pages con selectores, Tasks con acciones y Questions con validaciones. |

### Cucumber + Gherkin en español

Permite que el escenario sea una **especificación ejecutable**, legible por personas no técnicas y escrita en el idioma del dominio.

### Datafaker

Genera nombres, apellidos y códigos postales distintos en cada ejecución, para no depender de datos estáticos. Es el sucesor mantenido de JavaFaker, que ya no recibe actualizaciones.

### Gradle multi-módulo

Mantiene los dos ejercicios del reto en un mismo repositorio, cada uno con sus propias dependencias y sin conflictos de versiones entre Serenity y Karate.

### Claude (asistente de IA)

Se usó como apoyo para investigar versiones compatibles, proponer alternativas de diseño, generar borradores de código y documentación, y analizar errores de ejecución. Las decisiones finales, la ejecución y la validación de la suite se hicieron de forma manual. El detalle está en la sección *Uso de inteligencia artificial* del README.

---

## 4. Decisiones de diseño y su justificación

| Decisión | Justificación |
|---|---|
| Configuración en variables de entorno con respaldo en `env.properties` | Nada sensible queda en el código ni en el feature; el mismo código funciona en local y en CI/CD. |
| Credenciales fuera del repositorio | `env.properties` no se versiona y no existe plantilla con valores. El README indica qué variables crear y dónde obtener las credenciales; en CI/CD llegarían como *secrets*. |
| Usuario por **tipo** en el feature (`"estandar"`) | El feature habla en términos de negocio; agregar otro tipo de usuario no cambia el Gherkin. |
| Productos desde una DataTable | Cambiar o agregar productos no requiere modificar código. |
| Memoria del actor (`remember` / `recall`) | El carrito se valida contra lo que realmente se agregó, sin repetir datos. |
| Checkout en una sola Task (`RealizarCompra`) | Datos, continuar y finalizar son un único proceso de negocio. |
| `AbrirCarritoCompras` como Task independiente | El enunciado exige visualizar el carrito y en ese punto hay una validación. |
| Capturas solo en fallos | Una captura por interacción hacía parpadear el navegador y alargaba la ejecución. |
| Código en español sin tildes ni "ñ" en identificadores | Coherencia con el Gherkin y el dominio, sin problemas de codificación entre sistemas. |

---

## 5. Riesgos y limitaciones

| Riesgo | Mitigación |
|---|---|
| saucedemo es un sitio público de terceros: una caída o un cambio en el sitio haría fallar la prueba sin que exista un defecto en la automatización. | Selectores basados en `data-test`, que son los menos propensos a cambiar. |
| Los datos aleatorios dificultan reproducir un fallo con los mismos valores. | El reporte de Serenity registra el valor escrito en cada campo. |
| El texto de confirmación podría cambiar en la aplicación. | La validación es tolerante a mayúsculas y al signo final, pero sigue exigiendo el contenido del mensaje. |
| La integración Serenity–Playwright es más reciente que la de Selenium, así que hay menos documentación y ejemplos disponibles. | Uso del módulo oficial en la versión 5.3.9, la más reciente publicada tanto para la librería de Playwright como para el plugin de Gradle de Serenity. |

---

## 6. Conclusiones

1. **El flujo de compra completo funciona y está automatizado de punta a punta**: autenticación, carrito, formulario y confirmación se ejecutaron con éxito (1/1) en Chromium en unos 15 segundos.
2. **Serenity y Playwright se complementan**: Serenity aporta el patrón Screenplay y el reporte vivo; Playwright aporta estabilidad gracias al auto-waiting, por lo que el código no necesita esperas fijas.
3. **Las validaciones son estrictas donde importa y tolerantes donde no**: el carrito debe contener exactamente los productos agregados, mientras que el mensaje final tolera diferencias de mayúsculas y puntuación que no afectan al negocio.
4. **La prueba es reproducible y segura**: la configuración y las credenciales viven fuera del código, y los datos de envío se generan en cada ejecución.
5. **La suite es fácil de extender**: productos, usuarios, navegadores y ambientes se cambian desde el feature o la configuración, y las Tasks y Questions se reutilizan en escenarios nuevos.

---

## 7. Próximos pasos recomendados

1. **Escenarios negativos**: inicio de sesión con un usuario bloqueado, credenciales inválidas y formulario de compra con campos vacíos.
2. **Validación de montos**: verificar subtotal, impuesto y total en el resumen de la compra.
3. **Ejecución en CI/CD**: pipeline en GitHub Actions con los valores sensibles como *secrets* y el reporte de Serenity como artefacto.
4. **Ejecución en paralelo** por navegador para reducir el tiempo total.
5. **Trazas de Playwright en fallos** para analizarlos paso a paso con el Trace Viewer.
