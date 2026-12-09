# Implementación: qué se hizo, por qué y qué límites tiene

Este documento cuenta el trabajo de conectar la app (hecha primero con datos de prueba) a un backend real. Para la arquitectura del servidor, ver [ARQUITECTURA_BACKEND.md](ARQUITECTURA_BACKEND.md); para las rutas, [BACKEND.md](BACKEND.md).

## Punto de partida

La rama `mejora-pantallas` traía las 49 pantallas de la propuesta de Figma hechas con datos estáticos (`DatosPruebaAdmin`, adaptadores `*Dummy`, `simularServidor()`), cada punto de conexión marcado con `// TODO: llamar a …`. El objetivo fue sustituir esos datos por un servidor propio sin rehacer las pantallas.

## Qué se implementó y por qué

| Qué | Cómo | Por qué |
|---|---|---|
| **Backend monolito modular** (Spring Boot, TiDB, Render) | Módulos `usuarios`, `grupos`, `archivos`, `tareas`, `chat`, `novedades`, `admin` | Pedido del proyecto: un solo servicio, sin microservicios. Un despliegue, una base, fronteras claras entre módulos. |
| **Login y sesión** | Token opaco de 7 días; en la base solo su SHA-256; interceptor de OkHttp lo agrega; ante un 401 la app cierra sesión | Se revoca al instante y no se puede usar un volcado de la base para entrar. |
| **Registro** | Siempre crea Estudiante | Nadie se hace docente o administrador por su cuenta; el admin asigna el rol. |
| **Grupos, bloques, tareas, entregas, calificación** | Repositorios `*Remoto` en lugar de los `*Impl` de prueba, inyectados desde `RepositoryModule` | Cambiar solo la fuente de datos: las pantallas siguen iguales. |
| **Estados calculados en el servidor** | `EN_CURSO`, `VENCIDA`, `COMPLETADA`, `PENDIENTE`, `ENTREGADA`, `CALIFICADA` | No hay un campo que se desincronice; sale de fechas y entregas. |
| **Pantallas que escriben** | `Envio.enviar(...)`: bloquea el botón, hace la llamada fuera del hilo principal y muestra el error del servidor | Un solo patrón para crear grupo, bloque, tarea y calificar; evita dobles envíos. |
| **Pantallas que cargan** | `CargaViewModel<T>` + `UiState` (Loading, Success, Error) | Reusar la misma carga sin repetir hilos ni estados. |
| **Avisos** | Módulo `grupos`; el docente publica y el alumno los ve en el detalle del grupo | Comunicación unidireccional simple, sin pasar por el chat. |
| **Chat** | Salas de grupo y privadas docente–alumno (solo si comparten grupo); la app consulta cada 4 s (`ChatEnVivo`) | Sin WebSocket hay menos piezas que fallen y es suficiente para este uso. |
| **Archivos adjuntos** | Se suben primero (`POST /api/archivos`, ≤ 4 MB) y se enlazan por id a tareas, entregas y mensajes | Una sola ruta de subida para todo; cada módulo decide quién ve sus archivos. |
| **Notificaciones locales** | `NovedadesWorker` (WorkManager) consulta `/api/novedades?desde=`; cadena de 2 min y respaldo de 15 min; solo notifica si la app no está a la vista | Firebase (push) exige un proyecto de Google ajeno al repo; esto funciona sin él. |
| **Pantallas de Admin con datos reales** | `GET /api/admin/resumen` llena las listas que antes salían de `DatosPruebaAdmin` (`AdminDatos`); cambiar rol, activar/desactivar y eliminar van al servidor | Los filtros y búsquedas se quedaron igual; una sola carga alimenta todas las pantallas. |
| **Rol PENDIENTE** | Existe como rol asignable | La pestaña «Pendientes» del admin tenía sentido en el diseño; así el admin puede dejar a alguien en espera. |
| **Rendimiento** | Se eliminaron los N+1, la sesión se recuerda 30 s y se ajustó el driver | Las pantallas pasaron de 3–7 s a 2–3 s. Detalle en [BACKEND.md](BACKEND.md#rendimiento). |
| **Esqueletos de carga** | `Esqueleto`: filas de relleno que laten dentro del `RecyclerView`; en Inicio, las tarjetas laten | Antes la pantalla quedaba en blanco mientras llegaban los datos. Va dentro del propio `RecyclerView` para no depender del layout de cada pantalla. |
| **Foto de perfil** | Avatar de Perfil → cámara o galería → verificación de rostro → recorte 1:1 a 512 px (JPEG 85) → `PUT /api/archivos/foto-perfil`; se muestra en Perfil e Inicio, con copia en caché | El botón de cambiar foto era un `TODO`. Se guarda como adjunto de tipo `FOTO`, sin tocar la tabla de usuarios. |
| **Verificación de rostro** | ML Kit Face Detection **en el teléfono** (`VerificadorRostro`) | Las APIs de visión de Google en la nube son de pago; ML Kit corre sin internet y sin costo, y la foto no sale del dispositivo. Pide un solo rostro, de frente, de tamaño suficiente y con ojos abiertos. |
| **Ícono de la app** | Birrete con tres nodos conectados, con los colores de la marca; ícono adaptable (vector) y variantes WebP para Android 7 | Reemplaza la plantilla de Android que traía el proyecto. |

## Pruebas realizadas

- **Servidor:** 5 pruebas automáticas de punta a punta con H2 (flujo de tareas, chat/avisos/archivos con permisos, novedades, administrador, foto de perfil).
- **App en emulador:** inicio de sesión de los tres roles, navegación por las pestañas, pantallas de Admin con datos reales, desactivar un grupo, avisos, esqueletos de carga, y foto de perfil (aceptar una cara, rechazar una imagen sin rostro, persistencia tras reiniciar, eliminar).
- **App en un Samsung real:** instalada y usada con sesión. De las notificaciones solo se verificó la de un aviso.

### No probado

- Cámara real para la foto de perfil, y los rechazos de «dos personas», «cabeza ladeada» y «ojos cerrados».
- Adjuntar archivos desde el selector del sistema; registro completo desde la app.
- Notificaciones de chat, entrega y calificación (solo se verificó la de aviso).
- Cambiar rol, desactivar o eliminar un usuario y eliminar un grupo **desde las pantallas** (sí están probados en el servidor).

## Límites

### Del servicio
- **Plan gratis de Render:** se duerme a los 15 min; el primer acceso tarda cerca de 1 minuto.
- **Latencia:** Render está en Oregon y TiDB en us-east-1; cada pantalla tarda de 2 a 3 s. Pasar a la región de Virginia ahorraría unos 70 ms por consulta, pero exige recrear el servicio (y puede cambiar la URL).
- **Una sola instancia**; la caché de sesión es local.
- **Archivos en la base:** máximo 4 MB; pdf, docx, xlsx, pptx, jpg, png, zip.
- **El resumen de Admin no pagina:** pensado para cientos de registros, no miles.

### De la app
- **Sin push instantáneo:** las notificaciones se consultan cada 2 a 15 min y Android puede retrasarlas en segundo plano. Para push haría falta Firebase Cloud Messaging.
- **Chat sin tiempo real:** consulta cada 4 s.
- **Sesión de 7 días sin renovación:** al vencer pide volver a entrar.
- **Estudiante nuevo, sin carrera ni semestre:** se muestran como «Sin registrar» y 0°.
- **El admin no crea cuentas:** un docente nuevo se registra y el admin le cambia el rol. No se puede eliminar a un docente que tenga grupos (409).
- **Los datos de pantalla de Admin se cargan completos** al entrar a cada pestaña.

### De la verificación de fotos
- Confirma que hay **un rostro de frente**; **no** reconoce a la persona ni distingue una foto real de una foto de otra pantalla.
- La foto elegida **durante el registro** no se sube (aún no hay sesión): se cambia desde Perfil al entrar.
- La foto la ven el dueño, el administrador y quienes comparten grupo con él (docente con sus alumnos y compañeros entre sí). En el chat privado y en el encabezado de Inicio de otras cuentas aún se muestran iniciales.
- El modelo de ML Kit va dentro del APK (suma peso: ≈72 MB en depuración).

### De la compilación
- El APK entregado es **de depuración**: permite HTTP sin cifrar solo en depuración, no está minimizado ni firmado para una tienda.
- `lintDebug` reporta **13 errores** y 199 avisos. Son de compatibilidad o estilo y no impiden compilar ni ejecutar: 2 por `android:windowLightNavigationBar` (API 27 con mínimo 24), 1 por la API experimental de CameraX en `EstudianteEscanearQrFragment` y 10 por usar `android:tint` en lugar de `app:tint`.
- Los repositorios `*Impl` con datos de prueba siguen en el código (el chat del alumno aún usa uno); la app usa los `*Remoto`.
- `AndroidManifest.xml` conserva, comentados, los `intent-filter` LAUNCHER de las actividades de Admin y Docente de la fase de pruebas (con un `TODO` para quitarlos). El único launcher activo es `SplashActivity`.

## Seguridad y secretos

- Ninguna credencial está en los repositorios. La API lee `DB_*` y `SEMILLA_PASSWORD` del entorno.
- La contraseña de TiDB se compartió durante el desarrollo: **hay que rotarla** en TiDB Cloud y actualizarla en Render antes de dar el proyecto por terminado.
- La contraseña de las cuentas de prueba (`SEMILLA_PASSWORD`) debe cambiarse si el servicio queda público.
