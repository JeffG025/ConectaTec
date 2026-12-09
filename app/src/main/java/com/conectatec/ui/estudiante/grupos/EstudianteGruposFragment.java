package com.conectatec.ui.estudiante.grupos;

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
import com.conectatec.data.model.GrupoEstudiante;
import com.conectatec.databinding.FragmentEstudianteGruposBinding;
import com.conectatec.databinding.ItemGrupoBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// EST-02 Grupos del Alumno con acceso a Unirme a un grupo (UX-B11, UX-B13, UX-A6).
@AndroidEntryPoint
public class EstudianteGruposFragment extends Fragment {

    private FragmentEstudianteGruposBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteGruposBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_grupos), null);
        Margenes.sobreNavegacion(binding.listaGrupos);
        binding.btnUnirme.setOnClickListener(v -> unirme());

        AdaptadorSimple<GrupoEstudiante, ItemGrupoBinding> adaptador = new AdaptadorSimple<>(ItemGrupoBinding::inflate,
                (b, g, pos, total) -> {
                    b.tvNombre.setText(g.nombre);
                    b.tvMateria.setText(g.materia);
                    b.tvAlumnos.setText(getString(R.string.adm_alumnos_docente, getResources().getQuantityString(
                            R.plurals.plural_alumnos, g.totalAlumnos, g.totalAlumnos), "Prof. " + g.docente));
                    EstilosChip.estado(b.chipEstado, "ACTIVO");
                    b.tarjetaGrupo.setOnClickListener(v -> {
                        Bundle args = new Bundle();
                        args.putInt("grupoId", g.id);
                        Navigation.findNavController(v).navigate(R.id.action_estudiante_grupos_to_detalle, args);
                    });
                });
        binding.listaGrupos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaGrupos.setAdapter(adaptador);

        EstudianteGruposViewModel viewModel = new ViewModelProvider(requireActivity()).get(EstudianteGruposViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaGrupos, adaptador, s);
            if (!(s instanceof UiState.Success)) return;
            List<GrupoEstudiante> grupos = ((UiState.Success<List<GrupoEstudiante>>) s).data;
            adaptador.setDatos(grupos);
            Encabezado.subtitulo(binding.encabezado,
                    getResources().getQuantityString(R.plurals.est_n_grupos, grupos.size(), grupos.size()));
            if (grupos.isEmpty()) {
                EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_grupos, getString(R.string.vacio_grupos_alumno),
                        null, getString(R.string.accion_unirme_grupo), v -> unirme());
            } else {
                EstadoVacio.ocultar(binding.estadoVacio);
            }
        });
        viewModel.cargarGrupos();
    }

    private void unirme() {
        Navigation.findNavController(requireView()).navigate(R.id.action_estudiante_grupos_to_unirse);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
