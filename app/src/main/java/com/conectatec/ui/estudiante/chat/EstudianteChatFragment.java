package com.conectatec.ui.estudiante.chat;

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
import com.conectatec.data.model.Sala;
import com.conectatec.databinding.FragmentEstudianteChatBinding;
import com.conectatec.databinding.ItemSalaChatBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.FilaSala;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// EST-09 Chat del Alumno: salas de grupo y privadas con búsqueda y no leídos (UX-A5, UX-D6).
@AndroidEntryPoint
public class EstudianteChatFragment extends Fragment {

    private static final String[] TIPO_DE_CHIP = {null, "GRUPO", "PRIVADO"};

    private FragmentEstudianteChatBinding binding;
    private AdaptadorSimple<Sala, ItemSalaChatBinding> adaptador;
    private final List<Sala> salas = new ArrayList<>();
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_chat), null);
        Margenes.sobreNavegacion(binding.scrollChat);
        Buscador.configurar(binding.buscador, R.string.buscar_conversacion, texto -> mostrar());
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todos),
                getString(R.string.doc_filtro_grupos), getString(R.string.doc_filtro_privados)}, 0, i -> {
            chip = i;
            mostrar();
        });

        adaptador = new AdaptadorSimple<>(ItemSalaChatBinding::inflate, (b, s, pos, total) ->
                FilaSala.enlazar(b, s, pos == total - 1, v -> {
                    Bundle args = new Bundle();
                    args.putInt("salaId", s.id);
                    args.putString("nombreSala", s.nombre);
                    args.putBoolean("grupo", "GRUPO".equals(s.tipo));
                    args.putInt("miembros", s.miembros);
                    Navigation.findNavController(v).navigate(R.id.action_estudiante_chat_to_conversacion, args);
                }));
        binding.listaSalas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaSalas.setAdapter(adaptador);

        EstudianteChatViewModel viewModel = new ViewModelProvider(this).get(EstudianteChatViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaSalas, adaptador, s);
            if (!(s instanceof UiState.Success)) return;
            salas.clear();
            salas.addAll(((UiState.Success<List<Sala>>) s).data);
            mostrar();
        });
        viewModel.cargarSalas();
    }

    private void mostrar() {
        if (binding == null) return;
        int sinLeer = 0;
        for (Sala s : salas) sinLeer += s.noLeidos;
        Encabezado.subtitulo(binding.encabezado, sinLeer > 0 ? getString(R.string.doc_sin_leer, sinLeer) : null);

        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Sala> lista = new ArrayList<>();
        for (Sala s : salas) {
            if (TIPO_DE_CHIP[chip] != null && !TIPO_DE_CHIP[chip].equals(s.tipo)) continue;
            if (!texto.isEmpty() && !s.nombre.toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(s);
        }
        adaptador.setDatos(lista);
        binding.tarjetaLista.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_chat, getString(R.string.vacio_chat), null, null, null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
