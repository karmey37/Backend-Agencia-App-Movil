# Backend Agencia App Móvil

Microservicio REST en **Spring Boot** para la app móvil *Agencia Oportunidades* (DSY1105 – Desarrollo de Aplicaciones Móviles, Duoc UC). Expone un CRUD de **organizaciones** (empresas, municipalidades e instituciones) que la app consume con Retrofit desde su pantalla *Directorio en servidor*.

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
├── model/        Organizacion (entidad JPA)
├── repository/   OrganizacionRepository (Spring Data JPA)
├── service/      OrganizacionService (lógica del CRUD)
├── controller/   OrganizacionController (endpoints REST)
└── config/       DataInitializer (carga de datos de ejemplo)
```

Flujo: `Controller → Service → Repository → MySQL`.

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

## Endpoints

URL base: `http://localhost:8080`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/organizaciones` | Lista todas las organizaciones | 200 |
| GET | `/organizaciones/{id}` | Busca una organización por id | 200 / 404 |
| POST | `/organizaciones` | Crea una organización (el id lo genera la base de datos) | 201 |
| PUT | `/organizaciones/{id}` | Actualiza una organización existente | 200 / 404 |
| DELETE | `/organizaciones/{id}` | Elimina una organización | 204 / 404 |

Cuerpo JSON de ejemplo (POST y PUT):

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

## Datos de ejemplo

Al iniciar con la tabla vacía, `DataInitializer` carga 3 organizaciones ficticias: Retail Andino S.A. (EMPRESA), Municipalidad de Puente Alto (MUNICIPALIDAD) y Centro Comercial Plaza Sur (CENTRO_COMERCIAL).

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

18 pruebas unitarias con JUnit (Jupiter) y Mockito, sin necesidad de base de datos:

| Clase de prueba | Qué comprueba |
|---|---|
| `OrganizacionControllerTest` | Códigos HTTP (200, 201, 204 y 404) de cada endpoint |
| `OrganizacionServiceTest` | Lógica de registrar, actualizar, buscar y borrar |
| `DataInitializerTest` | Carga de datos de ejemplo solo cuando la tabla está vacía |

```
.\mvnw.cmd verify
```

Ejecuta las pruebas y verifica con JaCoCo que la cobertura sea de al menos el **80 %**. El informe queda en `target/site/jacoco/index.html`.

## Limitaciones conocidas

- El servicio **no valida** los campos en el backend: un POST sin campos obligatorios produce un error 500 de la base de datos. En la app la validación se hace en el formulario. Mejora pendiente para el EFT: Bean Validation (`@Valid`) para responder 400.
- Sin autenticación: la API es de uso académico.
