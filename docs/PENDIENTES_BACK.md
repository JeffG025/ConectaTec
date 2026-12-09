> **Histórico.** Esta lista era de la fase con datos de prueba. Lo que ya se conectó y lo que falta está en [IMPLEMENTACION.md](IMPLEMENTACION.md).

# Pendientes del back (rama `mejora-pantallas`)

El front de la propuesta de mejora de pantallas ya está hecho para las 49 pantallas: **Acceso y registro (AUT)**, **Administrativo (ADM)**, **Docente (DOC)**, **Alumno (EST)** y **Ajustes (COM-01)**. Cada punto donde hay que conectar el servidor está marcado
en el código con `// TODO: llamar a …`; esta es la lista.

## Acceso y registro

| Archivo | Qué conectar |
|---|---|
| `ui/auth/LoginViewModel.java` → `simularServidor()` | `AuthService.login(correo, contrasena)`. Respuestas que la pantalla ya maneja: 200 → rol; 401 → credenciales; 423 → bloqueada (minutos); 403 → desactivada; sin respuesta en 15 s → sin conexión; 5xx → error del servidor |
| `ui/auth/registro/RegistroVerificandoFragment.java` → `registrar()` | `AuthService.registrar(nombre, correo, contrasena, foto)`; la pantalla avanza tres pasos (datos, foto, verificación) y si la foto se rechaza muestra el motivo |
| `ui/splash/SplashActivity.java` | `AuthService.validarToken()`; si expiró, abrir Login con `LoginActivity.EXTRA_SESION_EXPIRADA` |
| `ui/auth/WaitingApprovalActivity.java` | `AuthService.miSolicitud()` para nombre y correo de la solicitud |
| `ui/common/Sesion.java` → `cerrar()` | `AuthService.logout()` |

La sesión se guarda en `data/SessionManager.java` (jwt, rol, nombre y ahora también correo).

## Administrativo

Todos los datos salen de `ui/admin/DatosPruebaAdmin.java` (usuarios, grupos y tareas). Al reemplazarla por los
servicios, los conteos de las pantallas salen solos.

| Archivo | Qué conectar |
|---|---|
| `ui/admin/dashboard/AdminDashboardFragment.java` | Resumen: usuarios por rol, pendientes, grupos activos, tareas por tipo y calificaciones por rango |
| `ui/admin/usuarios/AdminUsuariosFragment.java` | `UsuariosService.cambiarRol(id, rol)` desde la pestaña Pendientes |
| `ui/admin/usuarios/AdminUsuarioDetalleFragment.java` | `UsuariosService.cambiarRol`, `activar`, `desactivar`, `eliminar` |
| `ui/admin/grupos/AdminGrupoDetalleFragment.java` | `GruposService.activar`, `desactivar`, `eliminar` |
| `ui/admin/perfil/AdminPerfilFragment.java` | `UsuariosService.miPerfil()` (nombre, correo y foto) |

## Docente

A diferencia del Administrativo, el Docente ya usa la capa `data/`: las pantallas piden los datos a los ViewModels y estos
a los repositorios (`GruposRepository`, `TareasRepository`, `ChatRepository`, `DashboardRepository`). Basta con
implementar esas interfaces contra el servidor; las `*Impl` actuales son datos de prueba coherentes entre sí
(los alumnos de cada grupo salen de Miembros y las entregas de cada tarea salen de esos mismos alumnos).

Cambios en el contrato para el diseño nuevo: `Grupo.totalTareas` y `Grupo.porCalificar`, `Bloque.enCurso`,
`DashboardResumen.porCalificar` y los arreglos de las gráficas (tareas por tipo, entregas por estado y calificaciones por rango),
`Entrega.comentario`, `Sala.miembros` y `ChatRepository.getSala(id)`.

Acciones que todavía no tienen método en los repositorios:

| Archivo | Qué conectar |
|---|---|
| `ui/docente/grupos/DocenteCrearGrupoFragment.java` | `GruposService.crear(nombre, materia, descripcion)`; el servidor genera el código TC-XXXX |
| `ui/docente/grupos/DocenteGrupoDetalleFragment.java` | `GruposService.publicarAviso(grupoId, texto)` |
| `ui/docente/tareas/DocenteCrearBloqueFragment.java` | `TareasService.crearBloque(grupoId, numero, nombre)` |
| `ui/docente/tareas/DocenteCrearTareaFragment.java` | `TareasService.publicar(grupoId, bloqueId, tipo, titulo, descripcion, fechaLimite, adjuntos)` |
| `ui/docente/tareas/DocenteCalificarEntregaFragment.java` | `TareasService.archivosDeEntrega` y `TareasService.calificar(tareaId, alumnoId, calificacion, retroalimentacion)` |
| `ui/docente/chat/DocenteConversacionFragment.java` | `ChatService.enviar(salaId, texto, adjunto)` y mensajes en tiempo real |
| `ui/docente/grupos/DocenteMiembrosGrupoFragment.java` y `DocenteAlumnoPerfilFragment.java` | `ChatService.abrirPrivado(alumnoId)` para la sala privada |
| `ui/docente/MainDocenteActivity.java` | Mensajes sin leer para el punto de la barra |
| `ui/docente/tareas/DocentePorCalificarFragment.java` | `TareasRepository.getPorCalificar()`: entregas sin calificar de todos los grupos del docente (la abre la tarjeta «Por calificar» del Inicio) |

## Alumno

Como el Docente, usa la capa `data/`: todo pasa por `EstudianteRepository`; basta con implementarlo contra el servidor.
Cambios en el contrato: `TareaEstudiante.descripcion` y `Sala.miembros` en las salas de grupo.

| Archivo | Qué conectar |
|---|---|
| `ui/estudiante/tareas/EstudianteEntregarTareaFragment.java` | Enviar los archivos de la entrega (hoy `entregarTarea` solo recibe el texto) |
| `ui/estudiante/tareas/EstudianteTareaDetalleFragment.java` | Hora límite real y archivos que adjuntó el docente |
| `ui/estudiante/grupos/EstudianteUnirseGrupoFragment.java` y `EstudianteEscanearQrFragment.java` | Distinguir «Este grupo ya no admite alumnos» y «Ya perteneces a este grupo» al unirse |
| `ui/estudiante/chat/EstudianteConversacionFragment.java` | `ChatService.enviar` y mensajes en tiempo real |

## Ajustes

| Archivo | Qué conectar |
|---|---|
| `ui/common/ajustes/AjustesFragment.java` | `NotificacionesService.guardarPreferencia(tipo, activo)` para Tareas nuevas, Recordatorios, Calificaciones, Mensajes y Avisos del grupo (hoy se guardan solo en el teléfono) |

## Cómo probar sin servidor

En Iniciar sesión, el rol sale del inicio del correo (la contraseña puede ser cualquiera):
`admin…`, `docente…`, `pendiente…`; cualquier otro correo entra como Alumno.
Contraseña `incorrecta` → error 401. Correos `bloqueada…`, `desactivada…`, `sinred…` y `servidor…` → sus errores.
En el registro, un correo que empieza con `rechazo` muestra la foto rechazada.
