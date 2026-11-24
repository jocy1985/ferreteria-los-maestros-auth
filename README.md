# Ferretería Los Maestros — Auth

Servicio de autenticación (Guía 17, DSY1104 Evaluación Parcial 3). Es dueño de los usuarios:
login, registro de clientes, emisión y renovación del JWT, y CRUD de usuarios.
El backend de la tienda (`ferreteria-los-maestros-backend`, puerto 8080) **no** consulta esta base:
solo verifica la firma del token con la misma clave `JWT_SECRET`.

| | Auth | Backend tienda |
|---|---|---|
| Puerto | 8081 | 8080 |
| Base | `ferreteria_auth` | `ferreteria_los_maestros` |
| JWT | Firma (genera) | Verifica |

## Requisitos

- Java 17 o superior.
- XAMPP con **MySQL** encendido en el puerto 3306 (usuario `root` sin contraseña).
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

En una base nueva quedan con ids 1–3, los mismos `usuario_id` de las boletas de prueba del backend.
Las claves salen de `app.demo.clave-*` (variables `DEMO_CLAVE_CLIENTE`, `DEMO_CLAVE_VENDEDOR` y
`DEMO_CLAVE_ADMIN`); en desarrollo valen lo de la tabla. Solo se usan al **crear** un usuario que
no existe: cambiar la variable después no cambia la clave de un usuario ya creado.

## Clave del JWT (`JWT_SECRET`)

`application.properties` trae un valor por defecto **solo para desarrollo**, para que el proyecto
arranque y `mvnw test` funcione sin configurar nada. Como el repositorio es público, ese valor no
debe usarse fuera del computador de desarrollo.

En producción la clave se entrega por variable de entorno, con **el mismo valor en Auth y en el
backend**:

```powershell
# Generar una vez (32 bytes en Base64)
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$secretoJwt = [Convert]::ToBase64String($bytes)

# Terminal de Auth
$env:JWT_SECRET = $secretoJwt
.\mvnw.cmd spring-boot:run

# Terminal del backend (mismo valor)
$env:JWT_SECRET = $secretoJwt
.\mvnw.cmd spring-boot:run
```

Si los valores no coinciden, el backend responde 401 a todos los tokens.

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
solo se genera con MySQL encendido. 12 pruebas:

- `ClaveNoExpuestaTests`: el JSON de usuario y de login no trae la clave.
- `JwtServiceTests`: el token generado trae correo, rol e id, y un token alterado se rechaza.
- `RutValidadorTests`: dígito verificador (con puntos, sin puntos, K, 0 e incorrectos), sin Spring.
- `RutApiTests`: registro, POST y PUT de usuarios con dígito incorrecto responden 400 (MockMvc).

## Producción (Guía 18)

El perfil `prod` (`application-prod.properties`) se activa con `SPRING_PROFILES_ACTIVE=prod`.
Escucha solo en `127.0.0.1:8081` y todo sale de variables de entorno, **sin valores por defecto**
para los secretos (si falta una, Auth no arranca):

| Variable | Qué es |
|---|---|
| `AUTH_DB_URL`, `AUTH_DB_USER`, `AUTH_DB_PASSWORD` | Base `ferreteria_auth` y su usuario propio `auth_app` |
| `JWT_SECRET` | El mismo valor que la tienda |
| `APP_CORS_ALLOWED_ORIGIN` | Origen del frontend, por ejemplo `http://IP_PUBLICA` (en desarrollo `http://localhost:5173`) |
| `DEMO_CLAVE_CLIENTE`, `DEMO_CLAVE_VENDEDOR`, `DEMO_CLAVE_ADMIN` | Claves de los usuarios demo en la base nueva |

Detrás de Nginx, Auth se publica en `/api/auth-service/` y su Swagger en `/swagger/auth/`
(`server.forward-headers-strategy=framework`). Los pasos completos, la configuración de Nginx, las
unidades systemd y las plantillas de variables están en
`ferreteria-los-maestros-backend/deploy/DESPLIEGUE.md`.
