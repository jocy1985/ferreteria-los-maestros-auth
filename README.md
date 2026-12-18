# Ferretería Los Maestros — Auth (Examen Final)

Servicio de autenticación iniciado en EP3 y conservado para el Examen Final. Se encarga de los usuarios:
login, registro de clientes, emisión y renovación del JWT, y CRUD de usuarios.
Los otros servicios, **Productos (8080)** y **Ventas (8082)**, no consultan la base de Auth: validan los JWT utilizando la configuración de seguridad común. Los tres servicios tienen bases separadas.

| Servicio | Puerto | Base de datos | Función |
|---|---:|---|---|
| Auth | 8081 | `ferreteria_auth` | Genera y renueva JWT; usuarios y roles |
| Productos | 8080 | `ferreteria_los_maestros` | Valida JWT; catálogo, categorías y stock |
| Ventas | 8082 | `ferreteria_ventas` | Valida JWT; boletas y compras |

## Requisitos

- Java 17 o superior.
- **MySQL/MariaDB** encendido en el puerto 3306; la configuración local predeterminada utiliza `root` sin contraseña y debe adaptarse si el servidor tiene otras credenciales.
- Maven no hace falta: se usa `mvnw.cmd`.

## Puesta en marcha

```powershell
.\mvnw.cmd spring-boot:run
```

Al primer arranque se crea la base `ferreteria_auth`, la tabla `usuario` y los usuarios de prueba
(clase `config/DatosIniciales`, con la clave cifrada en BCrypt). No hay script SQL que importar.

### Usuarios de prueba (solo desarrollo)

| id | Rol | Correo | Clave |
|---|---|---|---|
| 1 | CLIENTE | `cliente@losmaestros.cl` | `cliente123` |
| 2 | VENDEDOR | `vendedor@losmaestros.cl` | `vendedor123` |
| 3 | ADMINISTRADOR | `admin@losmaestros.cl` | `admin123` |

En una base recién creada normalmente obtendrán ids consecutivos; no se deben dar por garantizados los valores 1–3 si ya existen usuarios.
Las claves salen de `app.demo.clave-*` (variables `DEMO_CLAVE_CLIENTE`, `DEMO_CLAVE_VENDEDOR` y
`DEMO_CLAVE_ADMIN`); en desarrollo valen lo de la tabla. Solo se usan al **crear** un usuario que
no existe: cambiar la variable después no cambia la clave de un usuario ya creado.

## Clave del JWT (`JWT_SECRET`)

`application.properties` trae un valor por defecto **solo para desarrollo**, para que el proyecto
arranque y `mvnw test` funcione sin configurar nada. Como el repositorio es público, ese valor no
debe usarse fuera del computador de desarrollo.

En producción la clave se entrega por variable de entorno, con **el mismo valor en Auth, Productos y Ventas**:

```powershell
# Generar una vez (32 bytes en Base64)
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$secretoJwt = [Convert]::ToBase64String($bytes)

# Terminal de Auth
$env:JWT_SECRET = $secretoJwt
.\mvnw.cmd spring-boot:run

# Repite en terminales separadas de Productos y de Ventas
$env:JWT_SECRET = $secretoJwt
.\mvnw.cmd spring-boot:run
```

Si el secreto no coincide entre los servicios, las operaciones protegidas responderán 401. Cada proyecto se ejecuta desde su carpeta en su propia terminal.

## Endpoints

| Método y ruta | Acceso | Respuesta |
|---|---|---|
| `POST /api/v1/auth/login` | Público | 200 `{token, usuario}` · 401 credenciales inválidas |
| `POST /api/v1/auth/registro` | Público | 201 usuario (siempre rol `CLIENTE`) · 409 correo repetido |
| `POST /api/v1/auth/renovar` | Token válido | 200 `{token, usuario}` con un token nuevo · 401 sin token |
| `GET/POST /api/v1/usuarios` · `GET/PUT/DELETE /api/v1/usuarios/{id}` | Solo `ADMINISTRADOR` | 200/201/204 · 401 sin token · 403 otro rol |

- El token dura 1 hora y lleva: `sub` (correo), `rol`, `id` y el emisor `ferreteria-los-maestros-auth`.
- En el `PUT` de usuario la clave es opcional: vacía conserva la actual; con valor se reemplaza (cifrada).
- Ninguna respuesta incluye la clave ni su hash.
- Errores con cuerpo `{ "error": "mensaje" }`, incluido el 403:
  `{ "error": "No tienes permisos para esta operación" }`. El 401 sin token responde
  `{ "error": "Debes iniciar sesión" }` y con token alterado o expirado
  `{ "error": "Token inválido o expirado" }`.
- Login y registro ignoran el encabezado `Authorization`: un token viejo no bloquea un login válido.
- RUT y celular se validan con formato chileno (`12.345.678-5`, `9 1234 5678` o `+56 9 1234 5678`);
  si no cumplen, 400.
- El RUT además se revisa con su **dígito verificador** (módulo 11, `util/RutValidador`, el mismo
  algoritmo del frontend) en el registro y en el POST y PUT de usuarios:
  `12.345.678-9` responde 400 `{ "error": "rut: dígito verificador inválido" }` sin guardar nada.

## Probar en Swagger

<http://localhost:8081/swagger-ui/index.html>

1. Ejecutar `POST /api/v1/auth/login` y copiar el `token` (sin comillas).
2. Presionar **Authorize**, pegar solo el token y confirmar.
3. Probar `GET /api/v1/usuarios` (200 con admin, 403 con cliente o vendedor) y `POST /api/v1/auth/renovar`.

## Pruebas automáticas

```powershell
.\mvnw.cmd test
```

Necesitan **MySQL de XAMPP encendido** (`contextLoads`, `JwtServiceTests` y `RutApiTests` levantan
la aplicación). También `.\mvnw.cmd clean package` las ejecuta, así que el JAR para producción
solo se genera con MySQL encendido. 16 pruebas:

- `ClaveNoExpuestaTests`: el JSON de usuario y de login no trae la clave.
- `JwtServiceTests`: el token generado trae correo, rol e id, y un token alterado se rechaza.
- `RutValidadorTests`: dígito verificador (con puntos, sin puntos, K, 0 e incorrectos), sin Spring.
- `RutApiTests`: registro, POST y PUT de usuarios con dígito incorrecto responden 400 (MockMvc).
- `UsuarioApiTests`: mantenedor de usuarios; sin apellidos o con dirección de más de 300 caracteres responde 400, alta 201 y baja 204, y el vendedor recibe 403.
- `AuthApplicationTests`: el contexto de Spring arranca.

## Producción

El perfil `prod` (`application-prod.properties`) se activa con `SPRING_PROFILES_ACTIVE=prod`.
Escucha solo en `127.0.0.1:8081` y todo sale de variables de entorno, **sin valores por defecto**
para los secretos (si falta una, Auth no arranca):

| Variable | Qué es |
|---|---|
| `AUTH_DB_URL`, `AUTH_DB_USER`, `AUTH_DB_PASSWORD` | Base `ferreteria_auth` y su usuario propio `auth_app` |
| `JWT_SECRET` | El mismo valor que Productos y Ventas |
| `APP_CORS_ALLOWED_ORIGIN` | Origen del frontend, por ejemplo `http://IP_PUBLICA` (en desarrollo `http://localhost:5173`) |
| `DEMO_CLAVE_CLIENTE`, `DEMO_CLAVE_VENDEDOR`, `DEMO_CLAVE_ADMIN` | Claves de los usuarios demo en la base nueva |

La propuesta de Nginx del examen publica Auth en `/api/auth-service/`, Productos en `/api/productos-service/` y Ventas en `/api/ventas-service/`; la configuración usada está en `deploy/nginx/ferreteria.conf` y el procedimiento en `deploy/REDESPLIEGUE_EFT.md`. El 18/12/2026 los tres servicios quedaron publicados en AWS EC2.


## Resultado comprobado para el examen

El 18/12/2026 se ejecutó `./mvnw.cmd test` en Windows con **16 pruebas aprobadas, 0 fallidas y `BUILD SUCCESS`**. El usuario incorpora los campos del Anexo 1: apellidos, fecha de nacimiento (opcional), región, comuna y dirección. También se comprobó login de Cliente, Vendedor y Administrador, una consulta sin JWT (`401`) y una consulta administrativa con JWT del vendedor (`403`). La advertencia de Hibernate sobre `MySQLDialect` no impidió estas pruebas.
