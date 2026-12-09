package com.conectatec.ui.docente.grupos;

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
import com.conectatec.databinding.FragmentDocenteGruposBinding;
import com.conectatec.databinding.ItemGrupoBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.docente.TarjetaGrupoDocente;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-02 Grupos del Docente con búsqueda, filtro por estado y Crear grupo (UX-A5, UX-B11).
@AndroidEntryPoint
public class DocenteGruposFragment extends Fragment {

    private FragmentDocenteGruposBinding binding;
    private AdaptadorSimple<Grupo, ItemGrupoBinding> adaptador;
    private final List<Grupo> grupos = new ArrayList<>();
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteGruposBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_grupos), null);
        Margenes.sobreNavegacion(binding.listaGrupos);
        Buscador.configurar(binding.buscador, R.string.doc_buscar_grupos, texto -> mostrar());
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todos),
                getString(R.string.adm_filtro_activos), getString(R.string.adm_filtro_desactivados)}, 0, i -> {
            chip = i;
            mostrar();
        });
        binding.fabCrear.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_grupos_to_crear));

        adaptador = new AdaptadorSimple<>(ItemGrupoBinding::inflate, (b, g, pos, total) ->
                TarjetaGrupoDocente.enlazar(b, g, false, v -> {
                    Bundle args = new Bundle();
                    args.putInt("grupoId", g.id);
                    Navigation.findNavController(v).navigate(R.id.action_grupos_to_detalle, args);
                }));
        binding.listaGrupos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaGrupos.setAdapter(adaptador);

        DocenteGruposViewModel viewModel = new ViewModelProvider(this).get(DocenteGruposViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            Esqueleto.segun(binding.listaGrupos, adaptador, estado);
            if (estado instanceof UiState.Success) {
                grupos.clear();
                grupos.addAll(((UiState.Success<List<Grupo>>) estado).data);
                mostrar();
            } else if (estado instanceof UiState.Error) {
                EstadoVacio.errorServidor(binding.estadoVacio, v -> viewModel.cargarDatos());
            }
        });
        viewModel.cargarDatos();
    }

    private void mostrar() {
        if (binding == null) return;
        int activos = 0;
        for (Grupo g : grupos) if (g.activo) activos++;
        Encabezado.subtitulo(binding.encabezado, getString(R.string.doc_grupos_resumen, activos));

        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Grupo> lista = new ArrayList<>();
        for (Grupo g : grupos) {
            if (chip == 1 && !g.activo || chip == 2 && g.activo) continue;
            if (!texto.isEmpty() && !(g.nombre + " " + g.materia).toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(g);
        }
        adaptador.setDatos(lista);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_grupos, getString(R.string.vacio_grupos_docente),
                    null, getString(R.string.accion_crear_grupo),
                    v -> Navigation.findNavController(v).navigate(R.id.action_grupos_to_crear));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
