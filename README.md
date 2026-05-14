1. ARQUITECTURA DE NAVEGACIÓN Y RELACIÓN ENTRE VISTAS
El sistema funciona como una Single Page Application (SPA). Aquí te explico cómo se llega de un punto a otro:

A. El Camino del Usuario (Flujo de Navegación)
Ingreso (Landing Page): El usuario entra a tuweb.com. Ve los sorteos.

Si hace clic en "Participar" o "Comprar", el sistema verifica si hay sesión.

Redirección: Si no está logueado, lo envía automáticamente a la vista de Login.

De Login a Registro: En la vista de Login, si el usuario no tiene cuenta, hay un enlace que dice "¿No tienes cuenta? Regístrate aquí" que lo lleva a la vista de Registro (DNI/Sunat).

Del Registro al Inicio: Tras registrarse con éxito, el sistema lo loguea automáticamente y lo devuelve a la Landing Page.

De la Landing al Pago: Al estar logueado y elegir un sorteo, se abre la vista de Pasarela QR. Aquí sube su voucher. Al finalizar, el sistema lo redirige a "Mis Tickets".

Acceso a "Mis Tickets": El usuario puede llegar aquí en cualquier momento desde el menú de navegación (Navbar) haciendo clic en su nombre o en el icono de tickets.

Si el pago está en validación: Solo ve el resumen.

Si está aprobado: El contenedor es clickeable y lo lleva a la Vista Detalle de Tickets.

De Detalle de Tickets a la Descarga: En esta vista, al pulsar "Descargar", el navegador genera la imagen y la guarda en la carpeta de descargas del usuario.

B. El Camino del Administrador
Login especial: El admin entra por la misma vista de Login, pero su token JWT lo identifica como "ADMIN".

Redirección automática: Al entrar, el sistema lo envía directo al Dashboard Admin (el usuario normal nunca ve esto).

Validación: En el menú del admin, hay una opción de "Validar Pagos". Al aprobar uno, el cambio impacta inmediatamente en la vista del cliente.

2. REQUERIMIENTOS FUNCIONALES (DETALLADOS)
RF-01: Registro con DNI (API Sunat): El sistema debe validar que el DNI tenga 8 dígitos, consultar la API y bloquear los inputs de nombre para evitar ediciones manuales.

RF-02: Gestión de Sesión (JWT): El servidor Java emite un token que expira en 24h. Este token viaja en cada petición para saber quién es el usuario.

RF-03: Carga de Voucher: El frontend permite seleccionar una imagen de la galería. El backend la sube a Cloudinary y guarda la URL en la tabla pagos.

RF-04: Motor de Números de Ticket: Al aprobar un pago, el backend busca el último número vendido de ese sorteo y genera los siguientes (N+1, N+2...) según la cantidad comprada.

RF-05: Render de Ticket a Imagen: El frontend toma los datos (Nombre, DNI, Número, Sorteo), dibuja un ticket con CSS bonito y usa html2canvas para convertir ese div en un .jpg.

3. CRONOGRAMA DE ACTIVIDADES (DETALLE TÉCNICO)
Semana 1: El Esqueleto (Backend y Auth)
Día 1-2: Configuración de Java Spring Boot, tablas en Postgres y conexión a Cloudinary.

Día 3-4: Integración con la API de Sunat y creación del endpoint de registro/login.

Día 5-6: Maquetación en React de la Landing Page y el formulario de Registro inteligente.

Semana 2: El Corazón (Ventas y Admin)
Día 1-2 (BE): Lógica para crear órdenes de compra "Pendientes" y recibir la imagen del voucher.

Día 1-2 (FE): Vista de Pasarela QR (mostrar imagen de QR del admin y subir archivo).

Día 3-4 (FE/BE): Panel de Administrador: lista de vouchers pendientes con previsualización de la imagen.

Día 5-6 (BE): Botón de aprobación: Al hacer clic, el backend crea los registros de tickets en la base de datos.

Semana 3: Los Tickets y el Pulido Final
Día 1-2 (FE): Vista de "Mis Tickets" con los contenedores y sus estados (Naranja/Verde).

Día 3-4 (FE): Diseño del ticket en HTML/CSS y función para convertirlo a imagen y descargarlo.

Día 5-6: Pruebas de flujo completo: Registro -> Compra -> Validación Admin -> Descarga de imagen. Despliegue a producción.

4. SERVIDORES Y SERVICIOS RECOMENDADOS
Backend (Java): Render.com. Es sencillo, permite subir el archivo .jar y se conecta fácil a la BD.

Frontend (React TS): Vercel.com. Es el estándar para React. Muy rápido.

Base de Datos: Supabase. Te ofrece PostgreSQL gratis con una interfaz web para que tú, como admin, veas las tablas manualmente si es necesario.

Imágenes: Cloudinary. Servicio gratuito para guardar los vouchers y fotos de premios.

Seguridad: SSL gratuito incluido en Vercel y Render (HTTPS).

Resumen de la Base de Datos (Relaciones)
Tabla Usuarios: (ID, DNI, Nombres, Celular, Password, Rol).

Tabla Sorteos: (ID, Título, Descripción, Precio, FotoPremio, QR_Admin).

Tabla Compras: (ID, Usuario_ID, Sorteo_ID, FotoVoucher, Estado[Pendiente/Aprobado]).

Tabla Tickets: (ID, Compra_ID, Numero_Ticket). Esta tabla solo se llena cuando la compra pasa a "Aprobado".

Con este detalle, ya tienes el plano de construcción completo. El usuario siempre sabe dónde está y el administrador tiene el control total de los pagos.