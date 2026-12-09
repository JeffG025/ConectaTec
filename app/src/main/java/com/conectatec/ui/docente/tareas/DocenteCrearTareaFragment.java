package com.conectatec.ui.docente.tareas;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Tarea;
import com.conectatec.databinding.FragmentDocenteCrearTareaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.ArchivosAdjuntos;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.Envio;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TarjetaTarea;
import com.conectatec.ui.common.componentes.TextoCambiado;
import com.conectatec.ui.docente.grupos.DocenteGruposViewModel;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-12 Nueva tarea: «Publicar» se habilita con título y fecha; desde Inicio también se eligen grupo y bloque (UX-A4, UX-B7, UX-F4).
@AndroidEntryPoint
public class DocenteCrearTareaFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.TareasRepository repositorio;
    @javax.inject.Inject com.conectatec.data.repository.ArchivosRepository archivosRepo;

    private static final String[] TIPOS = {Tarea.TIPO_TAREA, Tarea.TIPO_TRABAJO, Tarea.TIPO_EXAMEN, Tarea.TIPO_PROYECTO};

    private FragmentDocenteCrearTareaBinding binding;
    private ArchivosAdjuntos adjuntos;
    private int grupoId;
    private int bloqueId;
    private int tipo = 0;
    @Nullable private Calendar fechaLimite;

    private final ActivityResultLauncher<String> elegirArchivos =
            registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
                if (uris != null && !uris.isEmpty()) adjuntos.agregar(uris);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteCrearTareaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        grupoId = args.getInt("grupoId");
        bloqueId = args.getInt("bloqueId");
        String nombreBloque = args.getString("nombreBloque", "");
        String nombreGrupo = args.getString("nombreGrupo", "");
        String subtitulo = TextUtils.isEmpty(nombreBloque) ? getString(R.string.nav_inicio)
                : getString(R.string.adm_grupo_docente, nombreBloque, nombreGrupo);

        Formulario.protegerSalida(this, binding.encabezado, getString(R.string.doc_nueva_tarea), subtitulo,
                () -> !titulo().isEmpty() || !Formulario.texto(binding.etDescripcion).isEmpty()
                        || fechaLimite != null || !adjuntos.lista().isEmpty());
        Margenes.sobreNavegacion(binding.scrollFormulario);

        adjuntos = new ArchivosAdjuntos(binding.contenedorArchivos, this::actualizar);
        ChipsFiltro.llenarConIconos(binding.chipsTipo.grupoChips, new String[]{getString(R.string.tipo_tarea),
                        getString(R.string.tipo_trabajo), getString(R.string.tipo_examen), getString(R.string.tipo_proyecto)},
                new int[]{R.drawable.ic_tarea, R.drawable.ic_trabajo, R.drawable.ic_examen, R.drawable.ic_proyecto}, 0, i -> {
                    tipo = i;
                    actualizar();
                });
        binding.previa.tarjetaTarea.setClickable(false);
        binding.etTitulo.addTextChangedListener(new TextoCambiado(this::actualizar));
        binding.etTitulo.setOnFocusChangeListener((v, foco) -> {
            if (!foco) binding.tilTitulo.setError(titulo().isEmpty() ? getString(R.string.doc_error_titulo) : null);
        });
        binding.etFecha.setOnClickListener(v -> elegirFecha());
        binding.btnAdjuntar.setOnClickListener(v -> elegirArchivos.launch("*/*"));
        binding.btnPublicar.setOnClickListener(v -> publicar());


        if (grupoId == 0) configurarSelectores();
        actualizar();
    }

    // Desde Inicio no hay grupo ni bloque: se eligen en dos menús desplegables
    private void configurarSelectores() {
        binding.contenedorSelectores.setVisibility(View.VISIBLE);
        List<Grupo> grupos = new ArrayList<>();
        List<Bloque> bloques = new ArrayList<>();
        DocenteBloquesViewModel bloquesVm = new ViewModelProvider(this).get(DocenteBloquesViewModel.class);

        DocenteGruposViewModel gruposVm = new ViewModelProvider(this).get(DocenteGruposViewModel.class);
        gruposVm.getState().observe(getViewLifecycleOwner(), s -> {
            if (!(s instanceof UiState.Success)) return;
            grupos.clear();
            grupos.addAll(((UiState.Success<List<Grupo>>) s).data);
            List<String> nombres = new ArrayList<>();
            for (Grupo g : grupos) nombres.add(g.nombre);
            binding.acGrupo.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, nombres));
        });
        gruposVm.cargarDatos();

        binding.acGrupo.setOnItemClickListener((p, v, pos, id) -> {
            grupoId = grupos.get(pos).id;
            bloqueId = 0;
            binding.acBloque.setText("", false);
            binding.tilBloque.setEnabled(true);
            bloquesVm.cargarBloques(grupoId);
            actualizar();
        });
        bloquesVm.getState().observe(getViewLifecycleOwner(), s -> {
            if (!(s instanceof UiState.Success)) return;
            bloques.clear();
            bloques.addAll(((UiState.Success<List<Bloque>>) s).data);
            List<String> nombres = new ArrayList<>();
            for (Bloque b : bloques) nombres.add(getString(R.string.doc_bloque_titulo, b.numero, b.nombre));
            binding.acBloque.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, nombres));
        });
        binding.acBloque.setOnItemClickListener((p, v, pos, id) -> {
            bloqueId = bloques.get(pos).id;
            actualizar();
        });
    }

    // Fecha y luego hora; solo se aceptan momentos posteriores al actual (UX-F4)
    private void elegirFecha() {
        MaterialDatePicker<Long> fecha = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.doc_campo_fecha)
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setValidator(DateValidatorPointForward.now()).build())
                .build();
        fecha.addOnPositiveButtonClickListener(dia -> {
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(dia);
            MaterialTimePicker hora = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H).setHour(23).setMinute(59)
                    .setTitleText(R.string.doc_campo_fecha).build();
            hora.addOnPositiveButtonClickListener(v -> {
                Calendar elegido = Calendar.getInstance();
                elegido.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH),
                        hora.getHour(), hora.getMinute(), 0);
                boolean futura = elegido.after(Calendar.getInstance());
                binding.tilFecha.setError(futura ? null : getString(R.string.doc_error_fecha));
                fechaLimite = futura ? elegido : null;
                binding.etFecha.setText(futura ? textoFecha(elegido) : "");
                actualizar();
            });
            hora.show(getChildFragmentManager(), "hora");
        });
        fecha.show(getChildFragmentManager(), "fecha");
    }

    private static String textoFecha(Calendar c) {
        return new SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(c.getTime());
    }

    // La vista previa toma el color del tipo elegido y el título escrito (UX-B7)
    private void actualizar() {
        if (binding == null) return;
        String fecha = fechaLimite == null ? getString(R.string.doc_previa_fecha)
                : getString(R.string.fmt_vence_el, new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fechaLimite.getTime()));
        TarjetaTarea.enlazar(binding.previa, TIPOS[tipo], titulo().isEmpty() ? getString(R.string.doc_previa_titulo) : titulo(),
                fecha, Tarea.EST_EN_CURSO, -1, 0, null);
        binding.previa.chipEstado.setVisibility(View.GONE);
        if (!titulo().isEmpty()) binding.tilTitulo.setError(null);
        binding.btnPublicar.setEnabled(!titulo().isEmpty() && fechaLimite != null && grupoId != 0 && bloqueId != 0);
    }

    private void publicar() {
        if (grupoId == 0 || bloqueId == 0) {
            Avisos.mostrar(binding.getRoot(), getString(R.string.doc_error_grupo));
            return;
        }
        String tipoElegido = TIPOS[tipo];
        String tituloTarea = titulo();
        String descripcion = Formulario.texto(binding.etDescripcion);
        String vence = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(fechaLimite.getTime());
        java.util.List<android.net.Uri> uris = new java.util.ArrayList<>();
        for (com.conectatec.ui.common.componentes.ArchivosAdjuntos.Archivo a : adjuntos.lista()) uris.add(a.uri);
        Envio.enviar(this, binding.btnPublicar,
                () -> {
                    java.util.List<Integer> ids = new java.util.ArrayList<>();
                    for (android.net.Uri u : uris) ids.add(archivosRepo.subir(u).id);
                    repositorio.publicar(grupoId, bloqueId, tipoElegido, tituloTarea, descripcion, vence, ids);
                }, () -> {
            Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.doc_tarea_publicada));
            NavHostFragment.findNavController(this).popBackStack();
        });
    }

    private String titulo() {
        return Formulario.texto(binding.etTitulo);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
