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
import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.Grupo;
import com.conectatec.databinding.FragmentDocenteBloquesBinding;
import com.conectatec.databinding.ItemBloqueBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.docente.grupos.DocenteGrupoDetalleViewModel;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-09 Bloques del grupo con conteo en singular o plural y tareas en curso (UX-A3, UX-B11).
@AndroidEntryPoint
public class DocenteBloquesFragment extends Fragment {

    private FragmentDocenteBloquesBinding binding;
    private final List<Bloque> bloques = new ArrayList<>();
    private int grupoId;
    private String nombreGrupo = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteBloquesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        grupoId = getArguments() == null ? 0 : getArguments().getInt("grupoId");
        Encabezado.interno(binding.encabezado, getString(R.string.doc_bloques), null,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.listaBloques);
        binding.fabCrear.setOnClickListener(v -> crearBloque());

        AdaptadorSimple<Bloque, ItemBloqueBinding> adaptador = new AdaptadorSimple<>(ItemBloqueBinding::inflate,
                (b, bloque, pos, total) -> {
                    String titulo = getString(R.string.doc_bloque_titulo, bloque.numero, bloque.nombre);
                    String tareas = getResources().getQuantityString(R.plurals.plural_tareas,
                            bloque.totalTareas, bloque.totalTareas);
                    b.tvNumero.setText(String.valueOf(bloque.numero));
                    b.tvTitulo.setText(titulo);
                    b.tvDetalle.setText(bloque.enCurso > 0 ? getString(R.string.doc_bloque_en_curso, tareas, bloque.enCurso)
                            : getString(R.string.doc_bloque_sin_publicar, tareas));
                    b.tarjetaBloque.setContentDescription(titulo + ", " + b.tvDetalle.getText());
                    b.tarjetaBloque.setOnClickListener(v -> {
                        Bundle args = new Bundle();
                        args.putInt("grupoId", grupoId);
                        args.putInt("bloqueId", bloque.id);
                        args.putString("nombreBloque", titulo);
                        args.putString("nombreGrupo", nombreGrupo);
                        Navigation.findNavController(v).navigate(R.id.action_bloques_to_tareas_bloque, args);
                    });
                });
        binding.listaBloques.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaBloques.setAdapter(adaptador);

        DocenteGrupoDetalleViewModel grupoVm = new ViewModelProvider(this).get(DocenteGrupoDetalleViewModel.class);
        grupoVm.getState().observe(getViewLifecycleOwner(), estado -> {
            if (!(estado instanceof UiState.Success)) return;
            nombreGrupo = ((UiState.Success<Grupo>) estado).data.nombre;
            Encabezado.subtitulo(binding.encabezado, nombreGrupo);
        });
        grupoVm.cargarDetalle(grupoId);

        DocenteBloquesViewModel viewModel = new ViewModelProvider(this).get(DocenteBloquesViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            Esqueleto.segun(binding.listaBloques, adaptador, estado);
            if (!(estado instanceof UiState.Success)) return;
            bloques.clear();
            bloques.addAll(((UiState.Success<List<Bloque>>) estado).data);
            adaptador.setDatos(bloques);
            if (bloques.isEmpty()) {
                EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_tareas, getString(R.string.vacio_bloques),
                        null, getString(R.string.accion_crear_bloque), v -> crearBloque());
            } else {
                EstadoVacio.ocultar(binding.estadoVacio);
            }
        });
        viewModel.cargarBloques(grupoId);
    }

    // El número del bloque nuevo se asigna en orden
    private void crearBloque() {
        Bundle args = new Bundle();
        args.putInt("grupoId", grupoId);
        args.putInt("siguienteNumero", bloques.size() + 1);
        args.putString("nombreGrupo", nombreGrupo);
        Navigation.findNavController(requireView()).navigate(R.id.action_bloques_to_crear_bloque, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
