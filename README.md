<p align="center"><img src="docs/img/icono.png" width="120" alt="Ícono de ConectaTec"></p>

# ConectaTec

App Android para una escuela: **grupos, tareas, entregas, calificaciones, avisos, chat y archivos** entre Docentes, Estudiantes y Administradores. Se conecta a un backend propio (monolito modular) que corre en Render con base de datos en TiDB.

| | |
|---|---|
| Plataforma | Android nativo · Java 11 · XML con ViewBinding |
| SDK | mínimo 24 (Android 7), objetivo 36 |
| Inyección y red | Hilt · Retrofit + OkHttp + Gson |
| Navegación | Navigation Component (un gráfico por rol) |
| Diseño | Material 3, según la propuesta de Figma «ConectaTec · Propuesta de mejora de pantallas» |
| Backend | [conectatec-backend](https://github.com/CrisGod7/conectatec-backend) → https://conectatec-api.onrender.com |

## Qué hace cada rol

**Estudiante**
- Se une a grupos con un código `TC-XXXX` (o escaneando su QR).
- Ve sus tareas por grupo y bloque, entrega con texto y archivos, y ve su calificación y retroalimentación.
- Avisos del grupo, chat de grupo y chat privado con su docente.

**Docente**
- Crea grupos, bloques y tareas (Tarea, Trabajo, Examen, Proyecto), publica avisos y comparte el código y el QR.
- Revisa entregas, las califica de 0 a 100 con retroalimentación, y ve las que faltan por calificar.
- Inicio con gráficas: tareas por tipo, estado de entregas y calificaciones por rango.
- Chat con sus grupos y con sus alumnos.

**Administrador**
- Inicio con indicadores y gráficas globales (usuarios por rol, tareas por tipo, calificaciones).
- Usuarios: buscar, filtrar por rol, asignar rol a los pendientes, activar/desactivar y eliminar.
- Grupos y actividades de toda la escuela, con detalle de miembros y avance de entregas.

**Todos**
- Foto de perfil desde Perfil (cámara o galería) con **verificación de rostro en el teléfono**.
- Notificaciones locales de mensajes, avisos, entregas y calificaciones.
- Tema claro/oscuro/sistema y opción de reducir animaciones.
- Esqueletos de carga mientras llegan los datos.

Detalle de lo implementado, el porqué y los límites: [docs/IMPLEMENTACION.md](docs/IMPLEMENTACION.md).

## Instalar la app

El APK de depuración se compila con Gradle (o se pide ya compilado a quien mantiene el proyecto):

```bash
ANDROID_HOME=$HOME/Android/Sdk ./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Por defecto apunta a la API de Render. Para una API local:

```bash
./gradlew assembleDebug -PapiUrl=http://10.0.2.2:8080/     # emulador
adb reverse tcp:8080 tcp:8080                              # teléfono por USB
```

> La primera petición del día puede tardar cerca de un minuto: el plan gratis de Render duerme el servicio tras 15 min sin uso. Conviene abrir la app un par de minutos antes de una demostración.

### Cuentas de prueba

| Rol | Correo |
|---|---|
| Administrador | `admin@conectatec.mx` |
| Docente | `docente@conectatec.mx` |
| Estudiante | `alumno@conectatec.mx` |

La contraseña es el valor de `SEMILLA_PASSWORD` del servidor; no se publica en el repositorio. Quien se registra desde la app entra como Estudiante.

## Estructura

```
app/src/main/java/com/conectatec/
  ui/{admin,docente,estudiante,auth,splash}/   pantallas por rol (Fragments y ViewModels)
  ui/common/                                   piezas compartidas: Envio, CargaViewModel, ChatEnVivo,
                                               componentes/ (Esqueleto, FotoPerfilUi, HojaOpciones…),
                                               notificaciones/ (NovedadesWorker)
  data/network/ApiService                      todas las llamadas HTTP
  data/repository/                             interfaces + *Remoto (contra la API) + *Impl (datos de prueba)
  data/model/                                  modelos con los mismos nombres de campo que el JSON del servidor
  di/                                          módulos de Hilt (red y repositorios)
```

Más documentos: [arquitectura del backend](docs/ARQUITECTURA_BACKEND.md) · [API y backend](docs/BACKEND.md) · reglas de diseño en [CLAUDE.md](CLAUDE.md) y `.claude/rules/figma-design-system.md`.

## Límites principales

Lista completa con su porqué en [docs/IMPLEMENTACION.md](docs/IMPLEMENTACION.md#límites).

- No hay notificaciones push instantáneas: se consultan cada 2 a 15 minutos y Android puede retrasarlas.
- El chat consulta cada 4 segundos; no es en tiempo real.
- La sesión dura 7 días; después hay que volver a entrar.
- La verificación de rostro confirma que hay **un rostro de frente**, no la identidad de la persona.
- El plan gratis de Render se duerme; cada pantalla tarda de 2 a 3 s por la distancia a la base de datos.
