# Proyecto Semestral — Equipo 8

### Curso: Desarrollo FullStack II — Duoc UC 2026

---

## Integrantes

* **Franco Villarroel** — fra.villarroelg@duocuc.cl
* **Nicolás Vega** — nicola.vegac@duocuc.cl
* **Lukas Tirapegui** — lu.tirapegui@duocuc.cl

---

## Links

Swagger para el entorno local está disponible en cada microservicio:

* **Usuarios** — [52.201.137.48:8081/swagger-ui/index.html](http://52.201.137.48/:8081/swagger-ui/index.html)
* **Productos** — [52.201.137.48:8082/swagger-ui/index.html](http://52.201.137.48:8082/swagger-ui/index.html)
* **Pedidos** — [52.201.137.48:8083/swagger-ui/index.html](http://52.201.137.48:8083/swagger-ui/index.html)

Usa HTTPS o un túnel SSH para enviar credenciales o tokens a un servidor remoto.

Repositorio frontend — [Proyecto Sonido Vivo — Equipo 8](https://github.com/lukasalvarado2004-alt/Proyecto-Sonido-Vivo-N-8)

## Módulo de usuarios

El backend usa Oracle Cloud mediante el wallet. El microservicio `api-usuario` escucha en el puerto `8081`. Al registrar una cuenta, guarda la contraseña con BCrypt y asigna el rol `CLIENTE` desde el servidor. Las cuentas antiguas con contraseñas en texto plano requieren un restablecimiento autorizado.

El mismo JWT permite acceder a las operaciones protegidas de `api-producto`, en el puerto `8082`, y `api-pedido`, en el puerto `8083`. El primero administra el catálogo y las categorías de Sonido Vivo. El segundo registra las compras y actualiza el stock.

### Estado del desarrollo

La columna **Diseñado** describe el comportamiento definido, **Implementado** indica lo disponible en el código y **Probado** registra el resultado observado por el equipo.

| Funcionalidad | Diseñado | Implementado | Probado |
|---|---|---|---|
| Conexión a Oracle Cloud | Persistir usuarios, productos y pedidos en Oracle mediante el wallet. | Los tres microservicios usan JDBC y validan el esquema al arrancar. | El contenedor de usuarios inició con la conexión activa. En Postman se registró y consultó una cuenta de prueba. |
| Registro de usuarios | Validar los datos, evitar correos duplicados, guardar el hash y asignar `CLIENTE`. | `POST /api/v1/usuarios` usa BCrypt y asigna el rol desde el servidor. | `201` en Postman para un alta válida. `409` por correo duplicado en una prueba aislada. |
| Inicio de sesión | Verificar el hash y emitir un JWT Bearer de 15 minutos. | `POST /api/v1/auth/login` entrega `accessToken` o devuelve `401` si fallan las credenciales. | `200` con token y `401` con credenciales incorrectas en Postman. |
| Perfil y consulta por ID | Obtener el perfil desde el JWT y reservar la consulta por ID al titular o al administrador. | `GET /api/v1/auth/me` identifica al usuario desde el token. `GET /api/v1/usuarios/{id}` comprueba los permisos sobre la cuenta. | Consulta propia por ID con `200` en Postman. `/auth/me` devolvió `401` sin token y `200` con token válido en una prueba aislada. |
| Listado y búsqueda por correo | Reservar ambas consultas al rol `ADMINISTRADOR`. | `GET /api/v1/usuarios` y `GET /api/v1/usuarios/email/{email}` exigen ese rol. | Listado con token de cliente rechazado con `403` en una prueba aislada. Pendiente verificar ambas consultas con un administrador. |
| Edición de usuarios | Permitir que el titular o un administrador edite nombre, teléfono y dirección. | `PUT /api/v1/usuarios/{id}` valida los datos y comprueba los permisos sobre la cuenta. | Edición de la cuenta propia con `200` en una prueba aislada. |
| Eliminación y cambio de rol | Reservar ambas operaciones a administradores. | `DELETE /api/v1/usuarios/{id}` y `PATCH /api/v1/usuarios/{id}/rol` requieren el rol `ADMINISTRADOR`. | Pendiente verificar ambas operaciones con un administrador en la versión con JWT. |
| Audiencia del JWT | Emitir tokens para `sonidovivo-api` y comprobar su audiencia. | El login incluye `aud` y los tres servicios exigen que contenga `sonidovivo-api`. | Emisión confirmada en Postman. Una prueba aislada verificó la aceptación de la audiencia correcta y el rechazo de una audiencia ausente o incorrecta. |
| Documentación Swagger | Exponer el contrato de cada API y sus requisitos de autenticación. | Cada microservicio publica Swagger UI y `/v3/api-docs` en su puerto. | En usuarios se obtuvo `200` en Swagger UI y `/v3/api-docs`. Se confirmaron las operaciones CRUD y el esquema Bearer. |
| Catálogo de productos | Consultar productos activos por ID o por categoría. | El catálogo devuelve nombre, marca, modelo, descripción, precio, stock, URL de imagen y nombre de la categoría. | Pendiente documentar la consulta del catálogo y el filtro por categoría. |
| Gestión de productos | Permitir que administradores y vendedores mantengan el catálogo. | La API permite crear, editar y desactivar productos. Exige una categoría existente, un precio mínimo de `0.01` y un stock entero mayor o igual a cero. | Pendiente documentar las operaciones y el rechazo de precios y existencias negativos. |
| Gestión de categorías | Organizar los productos por categoría. | La API lista las categorías por nombre, permite crearlas y editarlas, y rechaza nombres duplicados. Solo permite eliminar una categoría si carece de productos asociados. | Pendiente documentar las operaciones sobre categorías. |
| Creación de pedidos | Registrar la compra con los precios y las existencias de Oracle. | La API identifica al comprador desde el JWT, comprueba que los productos estén activos y tengan stock, crea el pedido en estado `PENDIENTE` y descuenta las unidades. | Pendiente documentar una compra y la respuesta ante stock insuficiente. |
| Consulta de pedidos | Mostrar el historial personal y ofrecer una consulta global para gestión. | `/api/v1/pedidos` lista las compras del usuario autenticado. `/api/v1/pedidos/gestion` permite a administradores y vendedores consultar todos los pedidos. | Pendiente verificar ambas consultas con cuentas de distintos roles. |
| Eliminación de pedidos | Permitir que el titular elimine un pedido pendiente y recupere las unidades disponibles. | `DELETE /api/v1/pedidos/{id}` comprueba la titularidad y el estado del pedido antes de eliminarlo y devolver el stock. | Pendiente documentar la eliminación y comprobar el stock resultante. |

### Arranque con Docker Compose

El archivo `docker-compose.yml` de la raíz define los servicios `api-usuario`, `api-producto` y `api-pedido`. Para iniciarlos, ejecuta `docker compose up -d --build` desde esa carpeta. Puedes consultar su estado con `docker compose ps`.

Por defecto, Docker Compose lee la clave JWT del archivo privado `./sonidovivo-config/jwt.env`, ubicado dentro de la carpeta del proyecto. La entrada se llama `JWT_SECRET` y debe contener al menos 32 bytes aleatorios codificados en Base64. Los tres microservicios deben usar la misma clave. Si el archivo está en otra ubicación, indica su ruta mediante `JWT_ENV_FILE`.

Compose lee `DB_URL`, `DB_USER` y `DB_PASSWORD` del entorno o del archivo `.env`. Si usas un archivo de Oracle en otra ruta, indícala mediante `--env-file`. El wallet se monta desde `./wallet` en `/wallet` con acceso de solo lectura. Las tablas deben existir antes del arranque, ya que Hibernate valida el esquema existente.

El origen permitido para el frontend se configura con `CORS_ORIGENES`. El valor predeterminado es `http://localhost:5173`.

### Autenticación y permisos

| Petición | Acceso |
|---|---|
| `POST /api/v1/usuarios` | Público. Registra una cuenta con rol `CLIENTE`. |
| `POST /api/v1/auth/login` | Público. Recibe `correo` y `contrasena`. |
| `GET /api/v1/auth/me` | Usuario autenticado. El perfil se obtiene del JWT. |
| `GET` y `PUT` en `/api/v1/usuarios/{id}` | Titular o `ADMINISTRADOR`. |
| Listar usuarios, buscar por correo, eliminar una cuenta o cambiar su rol | `ADMINISTRADOR`. |
| `GET /api/v1/productos` y `GET /api/v1/productos/{id}` | Público. Consulta del catálogo activo y del detalle de un producto. |
| `GET /api/v1/productos/categorias` y `GET /api/v1/productos/categoria/{id}` | Público. Listado de categorías y consulta de productos por categoría. |
| Crear, editar o desactivar productos | `ADMINISTRADOR` o `VENDEDOR`. |
| Crear, editar o eliminar categorías | `ADMINISTRADOR` o `VENDEDOR`. |
| `POST /api/v1/pedidos` | Usuario autenticado. El pedido queda asociado a la cuenta del token. |
| `GET /api/v1/pedidos` | Usuario autenticado. Devuelve únicamente sus pedidos, cualquiera sea su rol. |
| `GET /api/v1/pedidos/{id}` | Titular del pedido. |
| `DELETE /api/v1/pedidos/{id}` | Titular del pedido, mientras esté en estado `PENDIENTE`. |
| `GET /api/v1/pedidos/gestion` | `ADMINISTRADOR` o `VENDEDOR`. Permite consultar los pedidos de todos los usuarios. |

El login responde con `accessToken`, `tipo` (`Bearer`), `expiraEnSegundos` (`900`), `usuarioId` y `rol`. El campo `token` contiene el mismo valor que `accessToken` para mantener la compatibilidad con las pruebas existentes.

El backend verifica la firma HS256, el vencimiento, el emisor `sonidovivo` y la audiencia `sonidovivo-api`. También consulta Oracle para confirmar que la cuenta existe y que su rol actual coincide con el del JWT. Si la cuenta fue eliminada o cambió de rol, el token anterior recibe `401` al acceder a una ruta protegida.

Al recargar la página, el frontend puede consultar `GET /api/v1/auth/me` para validar la sesión. Si recibe `401`, debe eliminar del almacenamiento local el token y los datos de la cuenta. Al cerrar sesión, el cliente también descarta el token. Cuando vence, el usuario debe iniciar sesión nuevamente.

La columna `USUARIOS.PASSWORD_HASH` debe admitir al menos 60 caracteres para almacenar los hashes BCrypt.



## Material Complementario

* https://drive.google.com/drive/folders/1TMLiE_IwBiIOgN34_W6DmoD_rMoCpfB2?usp=drive_link
