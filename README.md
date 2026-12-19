# Tarea 3 - Ingeniería de Software

Validación de solicitudes de préstamo de la Biblioteca Central de la Universidad de La Frontera.
API REST con Spring Boot desarrollada con TDD y analizada con SonarQube + JaCoCo.

- **Estudiante:** Christian Muñoz
- **Usuario de GitHub:** [Christian21321](https://github.com/Christian21321)

## Tecnologías

| Elemento | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Build | Maven (wrapper `mvnw` incluido) |
| Dependencias | Spring Web y Spring Boot Starter Test |
| Cobertura | Plugin JaCoCo 0.8.16 |

## Cómo ejecutar

```bash
# Levantar la API en http://localhost:8080
./mvnw spring-boot:run

# Ejecutar las pruebas
./mvnw test

# Pruebas + informe de cobertura JaCoCo (target/site/jacoco/index.html)
./mvnw verify
```

En Windows (cmd o PowerShell) se usa `mvnw.cmd` en lugar de `./mvnw`.

## Endpoint

`POST /api/prestamos/validar`

La solicitud llega como una cadena de 5 campos separados por coma:

```
codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
```

### Ejemplo de llamada con curl

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

Respuesta (HTTP 200):

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

Solicitud con errores (HTTP 200). Se informan todos los campos con error, en el orden de la cadena:

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-20"}'
```

```json
{
  "valido": false,
  "errores": [
    { "campo": "rut_usuario", "mensaje": "Dígito verificador incorrecto" },
    { "campo": "fecha_devolucion", "mensaje": "El plazo excede el máximo permitido para el tipo de usuario" }
  ],
  "timestamp": "2026-12-20T10:20:00Z"
}
```

Si la cadena no tiene exactamente 5 campos se responde **HTTP 400**:

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante"}'
```

```json
{
  "valido": false,
  "errores": [
    { "campo": "cadena", "mensaje": "La cadena debe contener exactamente 5 campos" }
  ],
  "timestamp": "2026-12-20T10:20:00Z"
}
```

> En Windows con `cmd` las comillas internas se escapan:
> `curl -X POST http://localhost:8080/api/prestamos/validar -H "Content-Type: application/json" -d "{\"cadena\": \"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17\"}"`.
> En PowerShell se usa `curl.exe` en lugar de `curl`.

## Reglas de validación

| # | Campo | Regla |
|---|---|---|
| 1 | `codigo_libro` | 3 letras mayúsculas + guion + 4 dígitos, y debe existir en `src/main/resources/libros.csv` |
| 2 | `rut_usuario` | Formato `XX.XXX.XXX-X` (DV número o `K` mayúscula) y dígito verificador correcto (módulo 11) |
| 3 | `tipo_usuario` | `estudiante`, `docente` o `funcionario` (en minúsculas) |
| 4 | `fecha_prestamo` | `yyyy-MM-dd`, fecha existente en el calendario y no posterior a la fecha del sistema |
| 5 | `fecha_devolucion` | `yyyy-MM-dd`, estrictamente posterior al préstamo y dentro del plazo: estudiante 7, funcionario 10, docente 14 días |

Cada campo informa como máximo un error (el primero que falla, en el orden de la tabla de errores del enunciado).

### Decisiones de interpretación

- **Cantidad de campos:** la cadena se separa por coma conservando los campos vacíos, así `a,b,c,d,e,` tiene 6 campos y se rechaza con HTTP 400. Un cuerpo sin `cadena` (`{}`) también responde 400 con el error de `cadena`.
- **Espacios:** no se recortan. Un campo con espacios no cumple el formato.
- **RUT:** se aplica literalmente el formato `XX.XXX.XXX-X` (dos dígitos antes del primer punto).
- **Regla 5:** si `fecha_prestamo` tiene cualquier error (formato o fecha futura) o `tipo_usuario` es inválido, en `fecha_devolucion` solo se valida el formato.
- **Fecha del sistema:** se obtiene de un `Clock` inyectado (zona horaria del servidor). En las pruebas se usa un reloj fijo para que no dependan del día en que se ejecutan.
- **timestamp:** instante actual en UTC con formato ISO 8601, sin fracciones de segundo.

## Estructura

```
src/main/java/cl/ufro/biblioteca/
├── BibliotecaApplication.java
├── catalogo/CatalogoLibros.java        # lee libros.csv
├── config/RelojConfig.java             # bean Clock
├── validacion/
│   ├── PrestamoValidator.java          # aplica las 5 reglas
│   ├── Rut.java                        # formato y módulo 11
│   ├── TipoUsuario.java                # tipos y plazo máximo
│   ├── CampoSolicitud.java / MensajesError.java
│   └── ErrorValidacion.java / ResultadoValidacion.java
└── web/
    ├── PrestamoController.java         # POST /api/prestamos/validar
    └── SolicitudValidacion.java / RespuestaValidacion.java
src/test/java/cl/ufro/biblioteca/
├── validacion/PrestamoValidatorTest.java   # 88 pruebas, una sección @Nested por regla
└── web/PrestamoControllerTest.java         # 4 pruebas del endpoint (MockMvc)
```

## Desarrollo con TDD

| Fase | Rama | Prefijo | Resultado |
|---|---|---|---|
| Rojo | `feature/TDD_Rojo` | `rojo:` | Pruebas escritas con clases vacías: compilan y las 92 pruebas nuevas fallan |
| Verde | `feature/TDD_Verde` | `verde:` | Código mínimo, regla por regla: las 93 pruebas pasan |
| Refactoring | `feature/TDD_Refactoring` | `refactor:` | Enum `TipoUsuario`, clase `Rut`, constantes, un método por campo: las 93 pruebas siguen pasando |

`feature/TDD_Refactoring` se integró a `develop` con merge sin borrar ninguna rama.

## Informe SonarQube

**Cómo se ejecutó:** SonarQube Community Build 26.12 en Docker (`sonarqube:community`), modo *Standard Experience*
(métricas Bugs / Vulnerabilities / Code Smells). Análisis con el escáner de Maven, sin agregarlo como dependencia:

```bash
./mvnw clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
  -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<token>
```

La cobertura la calcula JaCoCo (`target/site/jacoco/jacoco.xml`) y SonarQube la importa.

**Perfil de calidad:** con el perfil por defecto *Sonar way* el análisis inicial de `develop` no reportó problemas
(0 bugs, 0 vulnerabilidades, 0 code smells, 97,0 % de cobertura). Para tener un análisis más exigente se creó el
perfil **"Sonar way extendido"**, que hereda todas las reglas de *Sonar way* y activa 6 reglas adicionales:

| Regla | Descripción |
|---|---|
| `java:S109` | Los números mágicos deben reemplazarse por constantes con nombre |
| `java:S864` | Debe hacerse explícita la precedencia de operadores |
| `java:S103` | Las líneas no deben superar 120 caracteres |
| `java:S1228` | Cada paquete debe tener `package-info.java` |
| `java:S2698` | Las aserciones de JUnit deben incluir un mensaje |
| `java:S105` | No usar tabulaciones; indentar con espacios |

Se dejaron fuera las reglas opcionales que contradicen las convenciones de Java del proyecto (llave de apertura en
línea nueva, indentación de 2 espacios, prohibir el operador ternario, nombres de prueba con prefijo `test`, etc.).
Los dos análisis que siguen (antes y después) usan el perfil extendido.

### Tabla 1: métricas antes y después de las mejoras

| Métrica | Antes | Después |
|---|---|---|
| Bugs | 0 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 97,0 % | 97,0 % |
| Code Smells | 22 | 0 |

### Tabla 2: commits de la rama `feature/SonarQube`

| Commit | Problema reportado por SonarQube | Cambio realizado |
|---|---|---|
| 90fc2cb | `java:S109` (8 code smells): números mágicos 2, 7, 10 y 11 en el cálculo del dígito verificador de `Rut` | Se crearon las constantes `MODULO`, `MULTIPLICADOR_INICIAL`, `MULTIPLICADOR_MAXIMO`, `RESULTADO_CERO`, `RESULTADO_K` y `BASE_DECIMAL` |
| 396c5c0 | `java:S864`: precedencia de operadores implícita en el ternario del multiplicador de `Rut` | Se agregaron paréntesis en el ternario y en `MODULO - (suma % MODULO)` |
| aeb541d | `java:S109` (3 code smells): índices 2, 3 y 4 del arreglo de campos en `PrestamoValidator` | Se crearon las constantes `POS_CODIGO_LIBRO` … `POS_FECHA_DEVOLUCION` para la posición de cada campo |
| 8e7d028 | `java:S109`: número mágico 2 en `split` al leer `libros.csv` en `CatalogoLibros` | Se creó la constante `PARTES_POR_LINEA` |
| fccd29f | `java:S103` (2 code smells): líneas de 122 y 124 caracteres en `MensajesError` | Se dividieron las declaraciones de los mensajes largos en dos líneas |
| 2e2a817 | `java:S1228` (5 code smells): paquetes sin `package-info.java` | Se agregó `package-info.java` con su descripción en los 5 paquetes |
| 1c8b88d | `java:S2698`: `assertEquals` sin mensaje en `PrestamoValidatorTest` | Se agregó un mensaje que indica la cadena que falló |
| 753001d | `java:S105`: tabulaciones en `BibliotecaApplication` | Se reemplazaron las tabulaciones por espacios (también en `BibliotecaApplicationTests`) |

### Capturas

| Antes | Después |
|---|---|
| ![SonarQube antes](docs/sonarqube/SonarQube_Antes_Christian_Munoz.png) | ![SonarQube después](docs/sonarqube/SonarQube_Despues_Christian_Munoz.png) |
