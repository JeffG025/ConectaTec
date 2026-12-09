package com.conectatec.ui.docente.tareas;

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
import com.conectatec.data.model.Tarea;
import com.conectatec.databinding.FragmentDocenteTareasBloqueBinding;
import com.conectatec.databinding.ItemTareaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TarjetaTarea;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-11 Tareas del bloque con filtros combinables por tipo y estado (UX-A5, UX-B7).
@AndroidEntryPoint
public class DocenteTareasBloqueFragment extends Fragment {

    static final String[] TIPOS = {null, Tarea.TIPO_TAREA, Tarea.TIPO_TRABAJO, Tarea.TIPO_EXAMEN, Tarea.TIPO_PROYECTO};
    private static final String[] ESTADOS = {null, Tarea.EST_EN_CURSO, Tarea.EST_VENCIDA, Tarea.EST_COMPLETADA};

    private FragmentDocenteTareasBloqueBinding binding;
    private AdaptadorSimple<Tarea, ItemTareaBinding> adaptador;
    private final List<Tarea> tareas = new ArrayList<>();
    private int tipo = 0;
    private int estado = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteTareasBloqueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        int grupoId = args.getInt("grupoId");
        int bloqueId = args.getInt("bloqueId");
        String nombreBloque = args.getString("nombreBloque", "");
        String nombreGrupo = args.getString("nombreGrupo", "");

        Encabezado.interno(binding.encabezado, nombreBloque, nombreGrupo, v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.listaTareas);
        Buscador.configurar(binding.buscador, R.string.buscar_tarea, texto -> mostrar());
        ChipsFiltro.llenarConIconos(binding.chipsTipo.grupoChips, new String[]{getString(R.string.adm_filtro_todas),
                        getString(R.string.tipo_tarea), getString(R.string.tipo_trabajo), getString(R.string.tipo_examen),
                        getString(R.string.tipo_proyecto)},
                new int[]{0, R.drawable.ic_tarea, R.drawable.ic_trabajo, R.drawable.ic_examen,
                        R.drawable.ic_proyecto}, 0, i -> {
                    tipo = i;
                    mostrar();
                });
        ChipsFiltro.llenar(binding.chipsEstado.grupoChips, new String[]{getString(R.string.adm_filtro_todas),
                getString(R.string.adm_filtro_en_curso), getString(R.string.adm_filtro_vencidas),
                getString(R.string.adm_filtro_completadas)}, 0, i -> {
            estado = i;
            mostrar();
        });

        Bundle crear = new Bundle();
        crear.putInt("grupoId", grupoId);
        crear.putInt("bloqueId", bloqueId);
        crear.putString("nombreBloque", nombreBloque);
        crear.putString("nombreGrupo", nombreGrupo);
        binding.fabCrear.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_tareas_bloque_to_crear, crear));

        adaptador = new AdaptadorSimple<>(ItemTareaBinding::inflate, (b, t, pos, total) -> {
            TarjetaTarea.enlazar(b, t.tipo, t.titulo, getString(t.estado.equals(Tarea.EST_EN_CURSO)
                    ? R.string.fmt_vence_el : R.string.fmt_vencio_el, t.fechaVence), t.estado, t.entregadas, t.totalAlumnos, null);
            b.tarjetaTarea.setOnClickListener(v -> {
                Bundle e = new Bundle();
                e.putInt("tareaId", t.id);
                e.putString("nombreBloque", nombreBloque);
                Navigation.findNavController(v).navigate(R.id.action_tareas_bloque_to_entregas, e);
            });
        });
        binding.listaTareas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaTareas.setAdapter(adaptador);

        DocenteTareasBloqueViewModel viewModel = new ViewModelProvider(this).get(DocenteTareasBloqueViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaTareas, adaptador, s);
            if (!(s instanceof UiState.Success)) return;
            tareas.clear();
            tareas.addAll(((UiState.Success<List<Tarea>>) s).data);
            mostrar();
        });
        viewModel.cargarTareas(grupoId, bloqueId);
    }

    private void mostrar() {
        if (binding == null) return;
        int enCurso = 0, completadas = 0;
        for (Tarea t : tareas) {
            if (t.estado.equals(Tarea.EST_EN_CURSO)) enCurso++;
            if (t.estado.equals(Tarea.EST_COMPLETADA)) completadas++;
        }
        binding.tvResumen.setText(getString(R.string.doc_resumen_tareas,
                getResources().getQuantityString(R.plurals.plural_tareas, tareas.size(), tareas.size()), enCurso,
                getResources().getQuantityString(R.plurals.plural_completadas, completadas, completadas)));

        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Tarea> lista = new ArrayList<>();
        for (Tarea t : tareas) {
            if (TIPOS[tipo] != null && !t.tipo.equals(TIPOS[tipo])) continue;
            if (ESTADOS[estado] != null && !t.estado.equals(ESTADOS[estado])) continue;
            if (!texto.isEmpty() && !t.titulo.toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(t);
        }
        adaptador.setDatos(lista);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_tareas, getString(R.string.vacio_tareas), null,
                    getString(R.string.accion_crear_tarea), v -> binding.fabCrear.performClick());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
