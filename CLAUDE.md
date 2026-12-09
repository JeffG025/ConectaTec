# ConectaTec (TecConnect) — App Android

Plataforma académica del TecNM para grupos, tareas y comunicación entre docentes y alumnos, con un rol
Administrativo que aprueba cuentas y supervisa. El front sigue la **propuesta de mejora de pantallas** (49 pantallas)
y el documento UX `Requisistos_UIUX_ConectaTec.pdf` (requisitos UX-A1…UX-F4); los comentarios del código citan esas claves
(p. ej. `// DOC-13 …`, `(UX-B5)`).

**Estado (dic-2026, rama `mejora-pantallas`):** el front de las 49 pantallas está terminado y funciona con datos de prueba.
El back aún no está conectado: todo lo que falta está listado en **`docs/PENDIENTES_BACK.md`** y marcado en el código con
`// TODO: llamar a …`.

## Stack

- Java 11 · minSdk 24 · targetSdk 36 · paquete `com.conectatec` · Gradle KTS (`app/build.gradle.kts`)
- Hilt (`@AndroidEntryPoint`, `@Inject`), ViewBinding (nunca `findViewById`), Navigation Component (args por `Bundle`, sin SafeArgs)
- Material 3 con tema DayNight propio (`values/` y `values-night/`), borde a borde (`EdgeToEdge.enable`)
- Retrofit (`data/network/AuthService`), MPAndroidChart (donas), CameraX + ML Kit (QR), ZXing (generar QR), Lottie

## Estructura

```
com.conectatec
├── data/
│   ├── SessionManager          jwt, rol, nombre y correo de la sesión
│   ├── model/                  Grupo, Bloque, Tarea, Entrega, EntregaPendiente, Sala, Mensaje, Miembro,
│   │                           DashboardResumen, AlumnoPerfil, GrupoEstudiante, TareaEstudiante, ResumenEstudiante…
│   ├── network/AuthService     Retrofit (solo autenticación por ahora)
│   └── repository/             interfaces + *Impl con datos de prueba coherentes entre sí
├── di/                         NetworkModule, RepositoryModule (une cada interfaz con su *Impl)
└── ui/
    ├── splash/                 SplashActivity (entrada; decide Login o módulo por rol)
    ├── auth/                   Login, Registro (nav_registro: datos → foto → verificando → éxito/fallido),
    │                           WaitingApprovalActivity (cuenta Pendiente)
    ├── admin/                  MainAdminActivity + nav_admin   (ADM-01…12)
    ├── docente/                MainDocenteActivity + nav_docente (DOC-01…17 + lista Por calificar)
    ├── estudiante/             MainEstudianteActivity + nav_estudiante (EST-01…11)
    └── common/
        ├── ajustes/            AjustesFragment (COM-01), compartido por los tres roles
        ├── componentes/        componentes de UI reutilizables (ver tabla)
        ├── Sesion              abrir el módulo de cada rol y cerrar sesión
        ├── CargaViewModel      ViewModel genérico: carga un dato del repositorio en segundo plano
        ├── UiState             Loading / Success / Error
        └── ThemePreferenceManager  tema claro/oscuro/sistema y «Reducir animaciones»
```

## Módulos y navegación

Cada rol tiene una `Main*Activity` con su nav graph y la barra inferior compartida (`NavegacionInferior`):

| Rol | Pestañas | Sub-pantallas principales |
|---|---|---|
| Administrativo (`nav_admin`) | Inicio · Usuarios · Grupos · Actividades · Perfil | Detalle de usuario (cambiar rol, activar/desactivar, eliminar), Pendientes, Detalle de grupo, Miembros, Detalle de alumno, Detalle de actividad |
| Docente (`nav_docente`) | Inicio · Grupos · Tareas · Chat · Perfil | Crear grupo, Detalle, QR del grupo, Miembros, Perfil del alumno · Bloques → Tareas del bloque → Entregas → Calificar · Crear bloque/tarea · Por calificar · Conversación |
| Alumno (`nav_estudiante`) | Inicio · Grupos · Tareas · Chat · Perfil | Detalle de grupo, Unirme con código, Escanear QR · Detalle de tarea → Entregar · Conversación |

- Perfil → Ajustes (`AjustesFragment`) en los tres graphs.
- `NavegacionInferior` marca la pestaña según el destino: cada `Pestana` declara su raíz y sus sub-destinos.
  **Al agregar un destino, agrégalo a la pestaña que le corresponde** en la `Main*Activity`.
- A una pestaña raíz se va con `NavegacionInferior.irAPestana(nav, destino, args)`; a un sub-destino con
  `nav.navigate(R.id.action_…, args)` (las animaciones vienen del `<action>`).

## Datos de prueba y login simulado

- El login no llama al servidor todavía (`LoginViewModel.simularServidor()`). El rol sale del inicio del correo:
  `admin…` → Administrativo, `docente…` → Docente, `pendiente…` → espera de aprobación, cualquier otro → Alumno.
  Casos de error: contraseña `incorrecta`, correos que empiezan con `bloqueada`, `desactivada`, `sinred` o `servidor`.
- Administrativo: todo sale de `ui/admin/DatosPruebaAdmin.java`.
- Docente y Alumno: pantallas → ViewModels → repositorios (`GruposRepository`, `TareasRepository`, `ChatRepository`,
  `DashboardRepository`, `EstudianteRepository`). Para conectar el back basta con implementar esas interfaces;
  los grupos, alumnos, tareas y entregas de prueba coinciden entre repositorios (mismos ids y conteos).
- Las acciones que modifican (calificar, crear, eliminar…) solo muestran el resultado; no persisten, salvo la entrega
  del Alumno, que se refleja en sus listas.

## Sistema de diseño

- **Colores:** solo por referencia (`@color/colorBackground`, `colorSurface`, `colorOnSurface`, `colorOnSurfaceVariant`,
  `colorLink`, `colorEstado*`, `colorRol*`, `colorTipo*`, `colorCalif*`…). Cada color tiene valor claro (`values/colors.xml`)
  y oscuro (`values-night/colors.xml`). Cero literales hex en layouts y código.
- **Tema:** `Base.Theme.ConectaTec` (`values/themes.xml`) define todos los roles de Material 3 y los estilos por defecto de
  botones, campos, tarjetas y chips; `values-night` solo cambia lo que difiere. Estilos en `values/estilos.xml`,
  medidas en `values/dimens.xml`.
- **Textos:** `strings_comunes.xml`, `strings_acceso.xml`, `strings_admin.xml`, `strings_docente.xml`, `strings_alumno.xml`
  (prefijos `aut_`, `adm_`, `doc_`, `est_`); `strings.xml` solo tiene los generales.
- **Íconos:** `ic_*` delineados generados por un script (`Documents\ConectaTec-mejoras\iconos\generar_iconos.py`, fuera del repo).

### Componentes (`ui/common/componentes`)

| Componente | Para qué |
|---|---|
| `Encabezado` + `layout_encabezado` | Encabezado principal (título 22sp, avatar o acción) o interno (volver + título + subtítulo); pone el margen de la barra de estado |
| `NavegacionInferior` + `layout_nav_inferior` | Barra inferior de los tres roles; se oculta con el teclado y en Conversación/Escanear |
| `Margenes` | Insets borde a borde: `contenedorPantallas`, `sobreNavegacion` (listas sobre la barra), `pantallaCompleta` |
| `Buscador`, `ChipsFiltro` | Campo de búsqueda y fila de chips de filtro con desplazamiento |
| `AdaptadorSimple<T, Binding>` | Adaptador genérico para listas; evita escribir un Adapter por pantalla |
| `TarjetaTarea` (`item_tarea`), `item_grupo`, `item_persona`, `FilaSala` (`item_sala_chat`) | Filas y tarjetas de lista |
| `EstilosChip` | Chips de estado (relleno) y de rol (delineado) con sus colores |
| `Avatar` | Iniciales sobre círculo primario (ignora títulos como «Prof.») |
| `EstadoVacio` + `layout_empty_state` | Vacío, sin resultados, error de red y de servidor |
| `Indicadores` (`item_indicador`), `DonaGrafica` (`item_grafica_dona`) | Tarjetas de Inicio y carrusel de gráficas |
| `FilasDatos` (`item_dato`), `PerfilComun` (`layout_perfil`) | Filas etiqueta–valor y Perfil de cualquier rol |
| `Formulario`, `TextoCambiado`, `BotonCarga` | «¿Descartar cambios?», validación al escribir y botón con estado Enviando |
| `Dialogos`, `HojaOpciones`, `Avisos` | Confirmaciones, hojas inferiores y snackbars anclados sobre la barra |
| `ArchivosAdjuntos` (`item_archivo`) | Adjuntar hasta 5 archivos de 10 MB |
| `ListaMensajes` (`item_burbuja`, `layout_barra_mensaje`) | Conversación de chat |
| `MarcoEscaneo`, `Portapapeles`, `BotonActivar` | Marco del escáner QR, copiar código, botón Activar/Desactivar |

## Convenciones

Detalles en las skills `.claude/skills/tecconnect-android-layouts` (XML) y `tecconnect-android-java` (Java). Lo esencial:

- `@AndroidEntryPoint` en toda Activity y Fragment; `binding = null` en `onDestroyView()`.
- Sin Adapters con datos dentro: los datos vienen de un repositorio (o de `DatosPruebaAdmin` en el Administrativo).
- TODOs del back en español: `// TODO: llamar a XService.metodo()`; y anotarlos en `docs/PENDIENTES_BACK.md`.
- Comentarios de una línea que digan qué hace el código; sin Javadoc.
- **Ids:** un id de una pantalla no puede repetirse en un layout que esa pantalla incluye (ViewBinding toma el equivocado
  sin error). Revisar con `py tools/revisar_ids.py app/src/main/res/layout` → debe decir «Sin choques».
- Probar cada cambio visual en modo claro y oscuro.

## Documentos

- `docs/PENDIENTES_BACK.md` — qué conectar del back, archivo por archivo (**vigente**).
- `docs/PROJECT.md` y `docs/superpowers/` — planes y specs de la versión anterior a la propuesta; solo referencia histórica.
