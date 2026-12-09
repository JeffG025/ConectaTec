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
import com.conectatec.data.model.Grupo;
import com.conectatec.databinding.FragmentDocenteTareasBinding;
import com.conectatec.databinding.ItemGrupoBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.docente.TarjetaGrupoDocente;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-08 Tareas: primer nivel del recorrido Tareas → Grupo → Bloque → Tarea (UX-A3, UX-B13).
@AndroidEntryPoint
public class DocenteTareasFragment extends Fragment {

    private FragmentDocenteTareasBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteTareasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_tareas), getString(R.string.doc_tareas_subtitulo));
        Margenes.sobreNavegacion(binding.listaGrupos);

        AdaptadorSimple<Grupo, ItemGrupoBinding> adaptador = new AdaptadorSimple<>(ItemGrupoBinding::inflate,
                (b, g, pos, total) -> TarjetaGrupoDocente.enlazar(b, g, true, v -> {
                    Bundle args = new Bundle();
                    args.putInt("grupoId", g.id);
                    Navigation.findNavController(v).navigate(R.id.action_tareas_to_bloques, args);
                }));
        binding.listaGrupos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaGrupos.setAdapter(adaptador);

        DocenteTareasViewModel viewModel = new ViewModelProvider(this).get(DocenteTareasViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            Esqueleto.segun(binding.listaGrupos, adaptador, estado);
            if (!(estado instanceof UiState.Success)) return;
            List<Grupo> grupos = ((UiState.Success<List<Grupo>>) estado).data;
            adaptador.setDatos(grupos);
            if (grupos.isEmpty()) {
                EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_grupos,
                        getString(R.string.vacio_grupos_docente), null, null, null);
            } else {
                EstadoVacio.ocultar(binding.estadoVacio);
            }
        });
        viewModel.cargarDatos();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
