package com.conectatec.ui.estudiante.tareas;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.data.model.TareaEstudiante;
import com.conectatec.databinding.FragmentEstudianteTareasBinding;
import com.conectatec.databinding.ItemTareaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.estudiante.TareaAlumno;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// EST-06 Tareas del Alumno con búsqueda y filtro por estado (UX-A5, UX-B7).
@AndroidEntryPoint
public class EstudianteTareasFragment extends Fragment {

    private static final String[] ESTADO_DE_CHIP = {null, TareaEstudiante.EST_PENDIENTE, TareaEstudiante.EST_ENTREGADA,
            TareaEstudiante.EST_CALIFICADA, TareaEstudiante.EST_VENCIDA};

    private FragmentEstudianteTareasBinding binding;
    private AdaptadorSimple<TareaEstudiante, ItemTareaBinding> adaptador;
    private final List<TareaEstudiante> tareas = new ArrayList<>();
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteTareasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_tareas), null);
        Margenes.sobreNavegacion(binding.listaTareas);
        Buscador.configurar(binding.buscador, R.string.buscar_tarea, texto -> mostrar());
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todas),
                getString(R.string.est_filtro_pendientes), getString(R.string.est_filtro_entregadas),
                getString(R.string.est_filtro_calificadas), getString(R.string.est_filtro_vencidas)}, 0, i -> {
            chip = i;
            mostrar();
        });

        adaptador = new AdaptadorSimple<>(ItemTareaBinding::inflate, (b, t, pos, total) -> {
            TareaAlumno.enlazar(b, t, getString(R.string.adm_grupo_docente, t.nombreGrupo, "Prof. " + t.docente));
            b.tarjetaTarea.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("tareaId", t.id);
                Navigation.findNavController(v).navigate(R.id.action_estudiante_tareas_to_detalle, args);
            });
        });
        binding.listaTareas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaTareas.setAdapter(adaptador);

        EstudianteTareasViewModel viewModel = new ViewModelProvider(this).get(EstudianteTareasViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaTareas, adaptador, s);
            if (!(s instanceof UiState.Success)) return;
            tareas.clear();
            tareas.addAll(((UiState.Success<List<TareaEstudiante>>) s).data);
            mostrar();
        });
        viewModel.cargarTareas();
    }

    private void mostrar() {
        if (binding == null) return;
        int pendientes = 0;
        for (TareaEstudiante t : tareas) if (TareaEstudiante.EST_PENDIENTE.equals(t.estado)) pendientes++;
        Encabezado.subtitulo(binding.encabezado, getString(R.string.est_n_pendientes, pendientes));

        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<TareaEstudiante> lista = new ArrayList<>();
        for (TareaEstudiante t : tareas) {
            if (ESTADO_DE_CHIP[chip] != null && !ESTADO_DE_CHIP[chip].equals(t.estado)) continue;
            if (!texto.isEmpty() && !t.titulo.toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(t);
        }
        adaptador.setDatos(lista);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_tareas, getString(R.string.vacio_tareas),
                    null, null, null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
