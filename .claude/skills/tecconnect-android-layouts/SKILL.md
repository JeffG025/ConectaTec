---
name: tecconnect-android-layouts
description: Use when creating or editing Android XML layout files (res/layout/*.xml) in the TecConnect (com.conectatec) project — applies to fragments, activities, items and includes. Enforces the ConectaTec design system from the UX document (UX-A1…UX-F4): references-only palette with light/dark values, shared header/search/chip/card/row components, shared pill nav, and the shared empty state include.
---

# ConectaTec — Convenciones de layouts XML

Sistema de diseño de la propuesta de mejora de pantallas (dic-2026), basado en el documento UX
(`Requisistos_UIUX_ConectaTec.pdf`, requisitos UX-A1…UX-F4). Aplica a todo archivo bajo `app/src/main/res/layout/`.

## Reglas innegociables

### 1. Paleta, medidas y texto solo por referencia
- **Cero literales hex**. Colores en `values/colors.xml` (claro) y `values-night/colors.xml` (oscuro):
  `colorBackground`, `colorSurface`, `colorSurfaceVariant` (relleno de campo), `colorOnSurface`,
  `colorOnSurfaceVariant` (secundario), `colorLink`, `colorBorder`, `colorDivider`, `colorError`,
  `colorEstado*` (UX-B5), `colorRol*` (UX-B6), `colorTipo*` (UX-B7), `colorBurbuja*` (UX-B8).
- Medidas en `values/dimens.xml` (`margen_pantalla` 16dp, `relleno_tarjeta`, `alto_boton`, etc.).
- Texto con `textAppearance` de `values/estilos.xml`: `TituloPrincipal` 22sp, `TituloInterno` 20sp,
  `TituloSeccion` 16sp, `Cuerpo` 14sp, `Secundario` 12sp, `EtiquetaSeccion` (MAYÚSCULAS), `Indicador` 28sp, `Codigo` monoespaciada.
- Textos en `strings_comunes.xml` o en el archivo del módulo (`strings_acceso`, `strings_admin`, `strings_docente`, `strings_alumno`).

### 2. Componentes compartidos (no duplicar)
| Necesitas | Usa | Se configura con (`ui/common/componentes`) |
|---|---|---|
| Encabezado de pantalla | `<include android:id="@+id/encabezado" layout="@layout/layout_encabezado"/>` | `Encabezado.principal(...)` o `Encabezado.interno(...)` |
| Buscador | `layout_buscador` | `Buscador.configurar(...)` |
| Chips de filtro | `layout_fila_chips` | `ChipsFiltro.llenar(...)` / `llenarConIconos(...)` |
| Tarjeta de tarea | `item_tarea` | `TarjetaTarea.enlazar(...)` |
| Tarjeta de grupo | `item_grupo` | `EstilosChip.estado(...)` para el chip |
| Fila de persona 72 dp | `item_persona` | `Avatar.aplicar(...)`, `EstilosChip.rol(...)` |
| Fila de chat | `item_sala_chat` | — |
| Fila de ajustes 56 dp | `item_ajuste` | — |
| Archivo adjunto 56 dp | `item_archivo` | — |
| Tarjeta de indicador 96 dp (Inicio) | `item_indicador` | `Indicadores.numero(...)` / `Indicadores.primaria(...)` |
| Estado vacío / error | `layout_empty_state` | `EstadoVacio.mostrar(...)`, `errorRed`, `sinResultados` |
| Fila etiqueta–valor en tarjeta | `item_dato` | `FilasDatos.agregar(...)` |
| Cifra pequeña / con etiqueta | `item_mini_dato`, `item_cifra` | — |
| Gráficas de dona en carrusel | `item_grafica_dona` | `DonaGrafica.carrusel(...)` |
| Perfil de cualquier rol | `layout_perfil` | `PerfilComun.configurar(...)` |
| Botón con estado Enviando | `layout_boton_carga` | `BotonCarga` |
| Desactivar / Activar | — | `BotonActivar.pintar(...)` |
| Lista sin adaptador propio | — | `AdaptadorSimple<T, Binding>` |
| Formulario con «¿Descartar cambios?» | — | `Formulario.protegerSalida(...)` |
| Adjuntos (máx. 5 de 10 MB) | `item_archivo` | `ArchivosAdjuntos` |
| Vista previa en tarjeta primaria | `layout_vista_previa` | — |
| Fila de sala de chat | `item_sala_chat` | `FilaSala.enlazar(...)` |
| Mensajes y barra para escribir | `item_burbuja`, `layout_barra_mensaje` | `ListaMensajes` |
| Copiar código | — | `Portapapeles.copiar(...)` |
| Marco del escáner QR | `MarcoEscaneo` (vista propia) | — |
| Insets borde a borde | — | `Margenes.contenedorPantallas`, `sobreNavegacion`, `pantallaCompleta`, `bajoBarraEstado` |
| Hoja inferior | — | `HojaOpciones.mostrar(...)` |
| Confirmaciones | — | `Dialogos.confirmar(...)`, `descartarCambios`, `cerrarSesion` |
| Snackbar | — | `Avisos.mostrar(...)` (se ancla sobre la barra) |

### 3. Encabezado (UX-B16)
- Nunca el rótulo «ConectaTec» arriba del título ni barras de acento.
- Principal: título 22sp a 16 dp del borde, sin volver. Interno: `ic_volver` en botón de 48 dp, título 20sp en una línea y
  el nivel anterior como subtítulo (UX-A3).
- El relleno de la barra de estado lo pone `Encabezado` (borde a borde); no usar `paddingTop="48dp"`.

### 4. Barra de navegación (UX-A1)
- Una sola: `layout_nav_inferior` + `NavegacionInferior` en las tres `Main*Activity`. **Nunca** `BottomNavigationView`.
- Etiquetas siempre visibles; se oculta en Conversación, Escanear QR y con el teclado abierto.
- Listas que conviven con la barra: `Margenes.sobreNavegacion(lista)` (o `paddingBottom="@dimen/espacio_bajo_nav"` +
  `clipToPadding="false"`).

### 5. Tarjetas (UX-B13)
- `MaterialCardView` sin atributos de forma: el estilo por defecto (`Widget.ConectaTec.Tarjeta`) ya da superficie,
  borde de 1 dp, esquinas de 16 dp y sin sombra. Relleno interno 16 dp; separación 12 dp.

### 6. Chips
- **Estado** (relleno, UX-B5): `TextView style="@style/Widget.ConectaTec.ChipEstado"` + `EstilosChip.estado(chip, "EN_CURSO")`.
- **Rol** (delineado, UX-B6): `style="@style/Widget.ConectaTec.ChipRol"` + `EstilosChip.rol(chip, "DOCENTE")`.
- **Filtro** (UX-A5): siempre en `layout_fila_chips` con desplazamiento horizontal; nunca chips que se corten.

### 7. Botones (UX-B11)
- Primario: `MaterialButton` sin estilo (52 dp, esquinas 12 dp). Secundario: `style="?attr/materialButtonOutlinedStyle"`.
  De texto: `@style/Widget.ConectaTec.Boton.Texto`. Destructivo: `@style/Widget.ConectaTec.Boton.Destructivo`.
  Ícono: `@style/Widget.ConectaTec.BotonIcono` (48 dp). FAB: `FloatingActionButton` sin estilo.
- Campos: `TextInputLayout` sin estilo (ya es `Widget.ConectaTec.Campo`), etiqueta dentro, «(opcional)» solo en opcionales.

### 8. Avatares (UX-C2)
- `TextView style="@style/Widget.ConectaTec.Avatar"` (iniciales blancas sobre primario) + `Avatar.aplicar(tv, nombre)`.
  Tamaños: 120 dp registro, 96 dp Perfil (`bg_avatar_perfil`), 40 dp listas, 32 dp chat.

### 9. Íconos (UX-C4)
- Solo los `ic_*` del catálogo (delineados, trazo 2). Se regeneran con
  `Documents\ConectaTec-mejoras\iconos\generar_iconos.py` (fuera del repo; si no lo tienes, copia uno existente:
  vector delineado de trazo 2 con colores por referencia). Ícono tocable: área mínima de 48 dp y `contentDescription`;
  decorativo: `importantForAccessibility="no"`.

### 10. Animaciones
- Cero archivos nuevos en `res/anim/`. Respetar `ThemePreferenceManager.animacionesReducidas(ctx)` (UX-E3).

### 11. Ids únicos frente a los `<include>`
- Un id de la pantalla no puede repetirse dentro de un layout que incluye (p. ej. `tvAvatar` junto a
  `layout_encabezado`): ViewBinding toma el primero que encuentra y la pantalla falla sin error de compilación.
  Revisar con `py tools/revisar_ids.py app/src/main/res/layout`.

## Checklist antes de cerrar un archivo
- [ ] `revisar_ids.py` → «Sin choques»
- [ ] `grep "#[0-9A-Fa-f]\{6\}" archivo.xml` → vacío
- [ ] Encabezado vía `layout_encabezado`, sin «ConectaTec» ni `paddingTop="48dp"`
- [ ] Chips de estado/rol con `Widget.ConectaTec.ChipEstado` / `ChipRol`
- [ ] Estado vacío vía `layout_empty_state` si hay lista
- [ ] Textos en `strings_comunes.xml` o el `strings_*` del módulo, ninguno menor a 12sp
- [ ] Revisado en modo claro y oscuro
