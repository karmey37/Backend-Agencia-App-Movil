# Backend Agencia App Móvil

Microservicio REST en **Spring Boot** para la app móvil *Agencia Oportunidades* (DSY1105 – Desarrollo de Aplicaciones Móviles, Duoc UC). Expone tres recursos que la app consume con Retrofit: **organizaciones** (pantalla *Directorio en servidor*), **eventos** (pantalla *Eventos en servidor*) y **usuarios** (login y registro de cuentas).

- App móvil: https://github.com/karmey37/Empresa-Agencia-app-Moviles
- Este repositorio: https://github.com/karmey37/Backend-Agencia-App-Movil

> Los datos son ficticios y de uso académico.

## Integrantes

| Integrantes        |
|--------------------|
| Matias Valdebenito |
| Fernando Sepulveda |
| Leandro Varela     |

## Tecnologías

- Java 21
- Spring Boot 4.1.2 (Spring Web MVC y Spring Data JPA)
- MySQL (por ejemplo, el de XAMPP) con el driver `mysql-connector-j`
- Lombok
- Pruebas: JUnit (Jupiter) y Mockito
- Cobertura: JaCoCo, con mínimo del 80 %
- Maven (se incluye `mvnw`)

## Arquitectura

```
cl.duoc.agencia
├── AgenciaApiApplication   Punto de entrada
├── model/        Organizacion, Evento, Usuario (entidades JPA)
├── dto/          LoginRequest, RecuperarRequest, RestablecerRequest, RecuperacionResponse, MensajeResponse
├── repository/   OrganizacionRepository, EventoRepository, UsuarioRepository (Spring Data JPA)
├── service/      OrganizacionService, EventoService, UsuarioService (lógica de negocio)
├── controller/   OrganizacionController, EventoController, UsuarioController (endpoints REST)
└── config/       DataInitializer (carga de datos de ejemplo)
```

Cada recurso tiene sus tres capas. Flujo: `Controller → Service → Repository → MySQL`.

## Modelo de datos

Tabla `organizaciones`:

| Campo (JSON) | Columna | Tipo | Restricciones |
|---|---|---|---|
| `id` | `id_organizacion` | Long | Clave primaria, autoincremental |
| `nombre` | `nombre` | String | Obligatorio, máx. 100 |
| `tipo` | `tipo` | String | Obligatorio, máx. 30 |
| `rubro` | `rubro` | String | Obligatorio, máx. 60 |
| `comuna` | `comuna` | String | Obligatorio, máx. 60 |
| `sitioWeb` | `sitio_web` | String | Opcional, máx. 150 |
| `publicoAsociado` | `publico_asociado` | String | Opcional, máx. 150 |
| `observaciones` | `observaciones` | String | Opcional, máx. 500 |

El campo `tipo` usa los mismos valores del enum `TipoOrganizacion` de la app (`EMPRESA`, `MUNICIPALIDAD`, `CENTRO_COMERCIAL`, etc.).

Tabla `eventos` (cada evento pertenece a una organización; si se borra la organización se borran sus eventos):

| Campo (JSON) | Columna | Tipo | Restricciones |
|---|---|---|---|
| `id` | `id_evento` | Long | Clave primaria, autoincremental |
| `nombre` | `nombre` | String | Obligatorio, máx. 100 |
| `tipo` | `tipo` | String | Obligatorio, valores del enum `TipoEvento` de la app |
| `fechaInicio` | `fecha_inicio` | Date (`aaaa-mm-dd`) | Obligatorio |
| `fechaTermino` | `fecha_termino` | Date (`aaaa-mm-dd`) | Obligatorio |
| `comuna` | `comuna` | String | Obligatorio, máx. 60 |
| `ubicacion` | `ubicacion` | String | Opcional, máx. 150 |
| `asistentesEstimados` | `asistentes_estimados` | Integer | Opcional |
| `descripcion` | `descripcion` | String | Opcional, máx. 500 |
| `organizacion` | `id_organizacion` | FK → `organizaciones` | Obligatorio |

Tabla `usuarios`:

| Campo (JSON) | Columna | Tipo | Restricciones |
|---|---|---|---|
| `id` | `id_usuario` | Long | Clave primaria, autoincremental |
| `nombre` | `nombre` | String | Obligatorio, máx. 100 |
| `correo` | `correo` | String | Obligatorio, único |
| `password` | `password` | String | Obligatorio. Se recibe pero **nunca se devuelve** en el JSON |
| `perfil` | `perfil` | String | `EJECUTIVO` (por defecto), `SUPERVISOR`, `GERENTE` o `COORDINADOR` |
| `zona` | `zona` | String | Opcional |
| `ultimoAcceso` | `ultimo_acceso` | DateTime | Se actualiza en cada login |
| — | `codigo_recuperacion` | String (6) | Código de recuperación vigente. **Nunca se devuelve** en el JSON |
| — | `codigo_expira` | DateTime | Vencimiento del código (10 minutos). **Nunca se devuelve** |

## Endpoints

URL base: `http://localhost:8080`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/organizaciones` | Lista todas las organizaciones | 200 |
| GET | `/organizaciones/{id}` | Busca una organización por id | 200 / 404 |
| POST | `/organizaciones` | Crea una organización (el id lo genera la base de datos) | 201 |
| PUT | `/organizaciones/{id}` | Actualiza una organización existente | 200 / 404 |
| DELETE | `/organizaciones/{id}` | Elimina una organización | 204 / 404 |
| GET | `/eventos` | Lista todos los eventos (con su organización) | 200 |
| GET | `/eventos/{id}` | Busca un evento por id | 200 / 404 |
| POST | `/eventos` | Crea un evento | 201 / 400 (organización inexistente) |
| PUT | `/eventos/{id}` | Actualiza un evento | 200 / 404 / 400 |
| DELETE | `/eventos/{id}` | Elimina un evento | 204 / 404 |
| GET | `/usuarios` | Lista los usuarios | 200 |
| GET | `/usuarios/{id}` | Busca un usuario por id | 200 / 404 |
| POST | `/usuarios` | Registra un usuario con uno de los 4 perfiles | 201 / 409 (correo ya registrado) / 400 (perfil inválido) |
| POST | `/usuarios/login` | Inicia sesión y guarda `ultimo_acceso` | 200 / 401 |
| POST | `/usuarios/recuperar` | Genera un código de 6 dígitos (vence en 10 min) | 200 / 404 |
| POST | `/usuarios/restablecer` | Cambia la contraseña si el código es correcto y está vigente | 200 / 400 |
| PUT | `/usuarios/{id}` | Actualiza un usuario (sin `password` se mantiene la actual) | 200 / 404 |
| DELETE | `/usuarios/{id}` | Elimina un usuario | 204 / 404 |

Cuerpo JSON de ejemplo para organizaciones (POST y PUT):

```json
{
  "nombre": "Centro Comercial Plaza Sur",
  "tipo": "CENTRO_COMERCIAL",
  "rubro": "Comercio",
  "comuna": "San Bernardo",
  "sitioWeb": "https://www.ejemplo-demo.cl",
  "publicoAsociado": "Visitantes y locatarios",
  "observaciones": ""
}
```

Evento (POST y PUT); de la organización basta el `id`:

```json
{
  "nombre": "Feria Laboral de Verano",
  "tipo": "FERIA_EMPRESARIAL",
  "fechaInicio": "2026-12-15",
  "fechaTermino": "2026-12-16",
  "comuna": "Santiago",
  "ubicacion": "Parque O'Higgins",
  "asistentesEstimados": 500,
  "descripcion": "",
  "organizacion": { "id": 1 }
}
```

Registro de usuario (POST `/usuarios`) y login (POST `/usuarios/login`):

```json
{ "nombre": "Juan Pérez", "correo": "juan@agencia.cl", "password": "Clave123" }
{ "correo": "juan@agencia.cl", "password": "Clave123" }
```

Recuperación de contraseña (POST `/usuarios/recuperar` y luego POST `/usuarios/restablecer`):

```json
{ "correo": "juan@agencia.cl" }
{ "correo": "juan@agencia.cl", "codigo": "123456", "nuevaPassword": "Nueva123" }
```

Como el proyecto no tiene servidor de correo, `/usuarios/recuperar` devuelve el código en la respuesta (`{"mensaje": "...", "codigo": "123456"}`) y la app lo muestra simulando el correo. El código se usa una sola vez.

## Datos de ejemplo

Al iniciar, `DataInitializer` carga (solo si la tabla está vacía):

- 3 organizaciones ficticias: Retail Andino S.A. (EMPRESA), Municipalidad de Puente Alto (MUNICIPALIDAD) y Centro Comercial Plaza Sur (CENTRO_COMERCIAL).
- Las cuentas de prueba de la app, una por rol: `ejecutivo1@agencia.cl`, `ejecutivo2@agencia.cl` y `ejecutivo3@agencia.cl` (clave `Ejec1234`), `supervisor@agencia.cl` (`Super1234`), `gerente@agencia.cl` (`Geren1234`) y `coordinador@agencia.cl` (`Coord1234`). Se revisan cuenta por cuenta, así una base existente recibe las que le falten.

## Cómo comprobar que los cambios llegan a MySQL

Con la API corriendo, en phpMyAdmin (XAMPP) o en la consola de MySQL:

```sql
USE bd_agencia;
SELECT id_usuario, nombre, correo, perfil, ultimo_acceso, codigo_recuperacion FROM usuarios;  -- registro, login y recuperación
SELECT * FROM eventos;                                                   -- eventos creados desde la app
SELECT * FROM organizaciones;                                            -- directorio en servidor
```

## Cómo ejecutar

Requisitos: **JDK 21**, **MySQL** corriendo en el puerto 3306 e internet la primera vez (Maven descarga las dependencias).

1. Iniciar MySQL. Con XAMPP basta con presionar *Start* en el módulo **MySQL**.
2. Abrir el proyecto con IntelliJ IDEA (carpeta que contiene el `pom.xml`).
3. Ejecutar `AgenciaApiApplication` y esperar el mensaje `Started AgenciaApiApplication`.
   - También se puede ejecutar por terminal: `.\mvnw.cmd spring-boot:run`
4. Comprobar en el navegador: `http://localhost:8080/organizaciones`.

La base `bd_agencia`, la tabla y los datos de ejemplo se crean automáticamente (`createDatabaseIfNotExist=true` y `ddl-auto=update`).

### Configuración

`src/main/resources/application.properties` apunta a MySQL en `localhost:3306` con usuario `root` y **sin contraseña** (configuración por defecto de XAMPP). Si tu MySQL usa otro usuario o clave, **no los escribas en el archivo**: defínelos como variables de entorno antes de ejecutar:

```
SPRING_DATASOURCE_USERNAME=mi_usuario
SPRING_DATASOURCE_PASSWORD=mi_clave
```

En IntelliJ: *Run > Edit Configurations > AgenciaApiApplication > Modify options > Environment variables*.

### Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| `Port 8080 was already in use` | Otro programa usa el puerto (por ejemplo el listener de Oracle). Se identifica con `netstat -ano \| findstr :8080` y se detiene ese servicio. |
| `Unable to load authentication plugin 'auth_gssapi_client'` | Con MariaDB en Windows, el usuario `root` usa autenticación de Windows y el driver Java no la soporta. Crear un usuario normal (`CREATE USER ... IDENTIFIED VIA mysql_native_password USING PASSWORD('...')`) y pasarlo por variables de entorno. |
| `Access denied for user 'root'` | La instalación de MySQL tiene contraseña. Usar las variables de entorno anteriores. |

## Conexión con la app móvil

La app usa Retrofit con la URL base `http://10.0.2.2:8080/`. En el emulador de Android, `10.0.2.2` es el PC anfitrión, así que basta con tener este servicio corriendo en el mismo computador. Con un teléfono físico hay que usar `adb reverse tcp:8080 tcp:8080`.

## Pruebas y cobertura

Más de 60 pruebas unitarias con JUnit (Jupiter) y Mockito, sin necesidad de base de datos:

| Clase de prueba | Qué comprueba |
|---|---|
| `OrganizacionControllerTest` | Códigos HTTP (200, 201, 204 y 404) de cada endpoint |
| `OrganizacionServiceTest` | Lógica de registrar, actualizar, buscar y borrar |
| `EventoControllerTest` / `UsuarioControllerTest` | Códigos HTTP de eventos y usuarios (incluye 401, 409 y la recuperación de contraseña) |
| `EventoServiceTest` / `UsuarioServiceTest` | Registro, login, actualización, borrado y validación de la organización |
| `DataInitializerTest` | Carga de datos de ejemplo solo cuando las tablas están vacías |

```
.\mvnw.cmd verify
```

Ejecuta las pruebas y verifica con JaCoCo que la cobertura sea de al menos el **80 %**. El informe queda en `target/site/jacoco/index.html`.

## Limitaciones conocidas

- El servicio **no usa Bean Validation**: un POST sin campos obligatorios produce un error 500 de la base de datos. La validación de los campos se hace en los formularios de la app (lógica separada de la UI).
- Las contraseñas se guardan y comparan **en texto plano** y la API no usa tokens ni autenticación: es de uso estrictamente académico y no apta para producción.
- El registro permite elegir cualquiera de los 4 perfiles, porque la app lo usa para demostrar los roles.