# Ejercicio 2 · Conclusiones y hallazgos

Pruebas de los servicios REST de registro (`/signup`) e inicio de sesión (`/login`) de [demoblaze.com](https://www.demoblaze.com) con Karate.

---

## 1. Resumen de la ejecución

| Dato | Valor |
|---|---|
| Fecha de ejecución | `09-12-2026` |
| Escenarios ejecutados | `5` |
| Escenarios exitosos | `5` |
| Duración total | `8,51 s` (Karate) |
| Reporte | [`reportes/karate/karate-summary.html`](reportes/karate/karate-summary.html) |

---

## 2. Entradas y salidas observadas

| Caso | Entrada | Status | Salida real |
|---|---|---|---|
| Registro de usuario nuevo | Usuario y clave aleatorios | `200` | `""` (cadena vacía) |
| Registro de usuario existente | Mismo usuario, segunda vez | `200` | `{"errorMessage": "This user already exist."}` |
| Login correcto | Usuario registrado + su clave | `200` | `"Auth_token: <token>"` |
| Login con password incorrecto | Usuario registrado + otra clave | `200` | `{"errorMessage": "Wrong password."}` |
| Login con usuario inexistente | Usuario no registrado | `200` | `{"errorMessage": "User does not exist."}` |

---

## 3. Hallazgos

### H1 · Los errores de negocio responden HTTP 200

Los casos de error (usuario existente, password incorrecto, usuario inexistente) no responden con códigos 4xx: responden **HTTP 200** y el error viaja en el campo `errorMessage` del cuerpo.

| Caso | Código esperado según buenas prácticas REST |
|---|---|
| Usuario ya existente | `409 Conflict` |
| Password incorrecto / usuario inexistente | `401 Unauthorized` |

**Impacto:** un cliente que solo revise el código HTTP interpretaría estos errores como respuestas exitosas. Las pruebas validan además el contenido del cuerpo para no dar falsos positivos.

### H2 · La clave viaja codificada en Base64, no cifrada

El front codifica la clave en Base64 antes de enviarla. Base64 es una **codificación reversible**, no un cifrado: cualquiera que intercepte la petición puede recuperar la clave original. La protección real depende únicamente de HTTPS.

### H3 · Enumeración de usuarios

El login devuelve mensajes distintos para "usuario inexistente" y "password incorrecto". Esto permite averiguar qué usuarios están registrados, una práctica que las guías de seguridad recomiendan evitar con un mensaje genérico como "Credenciales inválidas".

### H4 · Error gramatical en el mensaje de usuario existente

El mensaje `This user already exist.` debería ser `This user already exists.`.

### H5 · Formato del token de sesión

El login exitoso responde **un texto entre comillas con un salto de línea final** (`"Auth_token: <token>"`), aunque el encabezado declara `content-type: application/json`. No es un objeto JSON (por ejemplo `{"token": "..."}`), lo que obliga a los consumidores a limpiar y procesar el texto para extraer el token.

Este comportamiento hizo fallar la primera ejecución: la validación esperaba el texto sin comillas ni salto de línea. Se ajustó el patrón para tolerar ambos y validar además que el token solo contenga caracteres Base64.

### H6 · Token de sesión predecible

Al decodificar el token desde Base64 se obtiene el **nombre de usuario seguido de un número**. Un token derivado de datos conocidos del usuario es predecible y podría falsificarse; un token de sesión debería ser aleatorio o estar firmado (por ejemplo, un JWT).

### H7 · Registro exitoso sin información

El registro exitoso responde una cadena vacía (`""`). No confirma qué usuario se creó ni devuelve un identificador, por lo que la única forma de saber si funcionó es la ausencia de `errorMessage`.

### H8 · Tiempos de respuesta inestables

En una ejecución del 09-12-2026 todas las peticiones respondieron entre 263 ms y 1.940 ms. En una ejecución anterior del mismo día, una petición a `/signup` no respondió en 15 segundos y falló por tiempo de espera (`ConnectTimeoutException`), sin cambios en la prueba. El servicio es inestable, un riesgo propio de depender de un servicio público de terceros.

### H9 · Acumulación de usuarios de prueba

Cada ejecución crea usuarios nuevos que permanecen en el sistema, porque el servicio no ofrece una forma de eliminarlos. En un ambiente propio se agregaría una limpieza de datos al final de la ejecución.

---

## 4. Elección de herramientas

### Karate

| Motivo | Detalle |
|---|---|
| Sugerido por el enunciado | Es la herramienta deseable del reto. |
| Menos código | La petición, la respuesta y las aserciones se escriben en el `.feature`, sin step definitions. |
| Aserciones sobre JSON | `match` compara estructuras completas y admite marcadores (`#regex`, `#string`...). |
| Evidencia automática | El reporte registra cada petición y respuesta, que es justo lo que pide el enunciado. |
| Reutilización | `call` permite usar un feature como precondición de otros. |

### Karate 1.5.2 (en lugar de 2.x)

Última versión estable de la línea 1.x, con documentación y ejemplos abundantes. Karate 2.x es una reescritura reciente; migrar a ella queda como mejora futura.

### Datafaker

Genera usuarios y claves distintos en cada ejecución, de modo que las pruebas se pueden repetir sin limpiar datos y sin credenciales en el repositorio.

### Claude (asistente de IA)

Se usó como apoyo para investigar versiones, proponer el diseño, generar borradores de features y documentación y analizar errores. Las decisiones finales, la ejecución y la validación se hicieron de forma manual. El detalle está en la sección *Uso de inteligencia artificial* del README.

---

## 5. Decisiones de diseño y su justificación

| Decisión | Justificación |
|---|---|
| Un usuario nuevo por escenario | Escenarios independientes y repetibles, sin depender del orden ni de datos previos. |
| Precondición con `call` a un feature `@ignore` | Los casos que necesitan un usuario existente lo crean ellos mismos, sin duplicar código. |
| Clave codificada en Base64 | Replica el comportamiento real del front. |
| Plantilla JSON única para ambos servicios | Los dos servicios reciben la misma estructura. |
| Mensajes esperados en un JSON | Un cambio de texto en el servicio se corrige en un solo archivo. |
| Caso adicional de usuario inexistente | El enunciado pide "usuario y password incorrecto", y el servicio responde distinto según cuál dato falla. |
| Mismo patrón de configuración del Ejercicio 1 | Consistencia entre ejercicios: variables de entorno, `env.properties` y constantes centralizadas. |

---

## 6. Riesgos y limitaciones

| Riesgo | Mitigación |
|---|---|
| Servicio público de terceros: una caída o un cambio haría fallar las pruebas sin defecto en la automatización. | Tiempos de espera configurados y mensajes esperados centralizados. |
| Los datos aleatorios dificultan repetir un caso con los mismos valores. | El reporte registra el usuario y el cuerpo enviados en cada petición. |
| Los usuarios de prueba se acumulan en el servidor. | Prefijo `qa_sofka_` para identificarlos. |

---

## 7. Conclusiones

1. **Los servicios cumplen su función**: los cinco casos se ejecutaron con éxito (5/5) y cada servicio respondió lo esperado para usuarios nuevos, existentes, credenciales correctas, clave incorrecta y usuario inexistente.
2. **El diseño de la API tiene debilidades importantes**: los errores responden HTTP 200, el token es predecible y viaja como texto, la clave solo se codifica en Base64 y los mensajes permiten enumerar usuarios. Ninguna rompe el flujo funcional, pero todas deberían corregirse en un sistema real.
3. **Karate fue adecuado para el alcance**: los casos se escribieron sin step definitions y el reporte registra automáticamente las entradas y salidas que pide el enunciado.
4. **Las pruebas son independientes y repetibles**: cada escenario crea sus propios datos y precondiciones, así que se pueden ejecutar en cualquier orden y tantas veces como sea necesario.
5. **La dependencia de un servicio público es el mayor riesgo**: la inestabilidad observada (H8) puede producir fallos ajenos a la automatización, por lo que los resultados deben analizarse junto con los tiempos de respuesta del reporte.

---

## 8. Próximos pasos recomendados

1. **Validación de esquema** de las respuestas con marcadores de Karate.
2. **Casos de borde**: usuario o clave vacíos, cuerpo vacío, caracteres especiales y longitudes extremas.
3. **Pruebas de rendimiento** reutilizando los mismos features con Karate Gatling.
4. **Ejecución en CI/CD** con el reporte como artefacto.
