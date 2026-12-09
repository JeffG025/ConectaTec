---
name: tecconnect-android-java
description: Use when creating or editing Java files (Activities, Fragments, ViewModels, repositories, models) under app/src/main/java/com/conectatec/ in the ConectaTec (TecConnect) Android project. Enforces @AndroidEntryPoint, ViewBinding lifecycle, data through repositories and ViewModels (no data inside adapters), shared UI components from ui/common/componentes, Bundle args, NavegacionInferior for tabs, and Spanish back-end TODOs.
---

# ConectaTec — Convenciones Java

Aplica a todo `.java` bajo `app/src/main/java/com/conectatec/`. Ver también `CLAUDE.md` (estructura y componentes)
y `docs/PENDIENTES_BACK.md` (qué falta del back).

## Reglas innegociables

### 1. Hilt y ViewBinding
- `@AndroidEntryPoint` en toda Activity y Fragment; ViewModels con `@HiltViewModel` + constructor `@Inject`.
- Fragments: inflar en `onCreateView`, configurar en `onViewCreated`, `binding = null` en `onDestroyView()`.
  En callbacks asíncronos (observers, diálogos) comprobar `if (binding == null) return;`.
- Nunca `findViewById`.

### 2. Los datos vienen del repositorio, nunca del adaptador
```
Fragment → ViewModel (LiveData<UiState<T>>) → Repository (interfaz en data/repository) → *Impl
```
- Los modelos viven en `data/model` con campos `public final` (los opcionales del diseño nuevo pueden ser públicos no finales).
- Las `*Impl` actuales son **datos de prueba coherentes entre sí**: si agregas un dato, que coincida en todos los
  repositorios (mismos ids de grupo, alumnos y conteos). Simulan latencia con `Thread.sleep`.
- Para una pantalla que solo carga un dato, usa el ViewModel genérico en lugar de crear uno:
  ```java
  @Inject TareasRepository repositorio;
  ...
  CargaViewModel<List<EntregaPendiente>> vm = new ViewModelProvider(this).get(CargaViewModel.class);
  vm.getEstado().observe(getViewLifecycleOwner(), s -> {
      if (!(s instanceof UiState.Success) || binding == null) return;
      mostrar(((UiState.Success<List<EntregaPendiente>>) s).data);
  });
  vm.cargar(repositorio::getPorCalificar);   // recargar(...) si debe actualizarse al volver
  ```
  Con dos cargas en la misma pantalla, usa claves: `get("grupo", CargaViewModel.class)`.
- El Administrativo es la excepción: sus datos salen de `ui/admin/DatosPruebaAdmin.java`.

### 3. Listas con `AdaptadorSimple`, sin Adapter por pantalla
```java
AdaptadorSimple<Entrega, ItemPersonaBinding> adaptador = new AdaptadorSimple<>(ItemPersonaBinding::inflate,
        (b, e, pos, total) -> {
            Avatar.aplicar(b.tvAvatar, e.alumnoNombre);
            b.tvNombre.setText(e.alumnoNombre);
            b.divisor.setVisibility(pos == total - 1 ? View.GONE : View.VISIBLE);
            b.filaPersona.setOnClickListener(v -> abrir(e));
        });
binding.lista.setLayoutManager(new LinearLayoutManager(requireContext()));
binding.lista.setAdapter(adaptador);
adaptador.setDatos(lista);
```
Antes de escribir lógica de UI, revisa `ui/common/componentes` (tabla en `CLAUDE.md`): encabezados, chips, avatares,
estados vacíos, diálogos, snackbars, formularios, adjuntos, chat y gráficas ya existen.

### 4. Navegación
- Argumentos por `Bundle` (sin SafeArgs); los nombres coinciden con los `<argument>` del nav graph.
- Sub-destino: `Navigation.findNavController(v).navigate(R.id.action_…, args)`; la animación la pone el `<action>`.
- Pestaña raíz: `NavegacionInferior.irAPestana(nav, R.id.docenteGruposFragment, args)`.
- Destino nuevo: agrégalo a su `Pestana` en la `Main*Activity` para que la barra marque la pestaña correcta.
- Cerrar sesión: `Sesion.cerrar(activity)`; abrir el módulo de un rol: `Sesion.abrirModulo(...)`.

### 5. Textos, colores y estilo de código
- Textos en `strings_*` del módulo (`aut_`, `adm_`, `doc_`, `est_`) o `strings_comunes`; plurales con `<plurals>`.
- Colores por recurso (`ContextCompat.getColor(ctx, R.color.colorLink)`); nunca hex en el código.
- Comentarios: una línea que diga qué hace; nada de Javadoc. Cabecera de clase con la clave de la pantalla
  (`// DOC-13 Entregas de una tarea…`).
- Imports explícitos, sin `*`.

### 6. TODOs del back
Donde iría una llamada al servidor:
```java
// TODO: llamar a TareasService.calificar(tareaId, alumnoId, nota)
```
Siempre en español y con «llamar a». Si agregas uno, anótalo también en `docs/PENDIENTES_BACK.md`.

## Checklist antes de cerrar un archivo
- [ ] `@AndroidEntryPoint` / `@HiltViewModel` y `binding = null` en `onDestroyView()`
- [ ] Datos desde un repositorio (o `DatosPruebaAdmin`), no dentro del Fragment ni del adaptador
- [ ] Reutiliza `ui/common/componentes` en vez de duplicar
- [ ] Destino nuevo registrado en su `Pestana`
- [ ] TODOs del back en español y listados en `docs/PENDIENTES_BACK.md`
- [ ] `./gradlew assembleDebug` compila y `py tools/revisar_ids.py app/src/main/res/layout` dice «Sin choques»

## Referencias en el repo
- `ui/docente/tareas/DocentePorCalificarFragment.java` — pantalla con `CargaViewModel` + `AdaptadorSimple`.
- `ui/docente/tareas/DocenteEntregasFragment.java` — ViewModel propio, chips de filtro y resumen.
- `ui/docente/MainDocenteActivity.java` — `NavegacionInferior` con sus pestañas.
- `ui/estudiante/tareas/EstudianteEntregarTareaFragment.java` — formulario con adjuntos y «¿Descartar cambios?».
