package com.conectatec.ui.docente.tareas;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.data.model.Entrega;
import com.conectatec.databinding.FragmentDocenteEntregasBinding;
import com.conectatec.databinding.ItemCifraBinding;
import com.conectatec.databinding.ItemPersonaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-13 Entregas de una tarea: resumen, filtro por estado y acceso a calificar (UX-A5, UX-B5).
@AndroidEntryPoint
public class DocenteEntregasFragment extends Fragment {

    private FragmentDocenteEntregasBinding binding;
    private AdaptadorSimple<Entrega, ItemPersonaBinding> adaptador;
    private final List<Entrega> entregas = new ArrayList<>();
    private int tareaId;
    private int chip = 0;
    private String tituloTarea = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteEntregasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        tareaId = args.getInt("tareaId");
        String nombreBloque = args.getString("nombreBloque", "");

        Encabezado.interno(binding.encabezado, getString(R.string.doc_entregas), null,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollEntregas);
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todas),
                getString(R.string.doc_filtro_pendientes), getString(R.string.doc_filtro_entregadas),
                getString(R.string.doc_filtro_calificadas), getString(R.string.doc_filtro_sin_entregar)}, 0, i -> {
            chip = i;
            mostrar();
        });

        adaptador = new AdaptadorSimple<>(ItemPersonaBinding::inflate, (b, e, pos, total) -> {
            Avatar.aplicar(b.tvAvatar, e.alumnoNombre, e.alumnoId);
            b.tvNombre.setText(e.alumnoNombre);
            b.divisor.setVisibility(pos == total - 1 ? View.GONE : View.VISIBLE);
            b.chipEstado.setVisibility(View.VISIBLE);
            if (e.estado == Entrega.ESTADO_CALIFICADA) {
                b.tvDetalle.setText(getString(R.string.doc_calificacion_n, e.calificacion));
                EstilosChip.estado(b.chipEstado, "CALIFICADA");
            } else if (e.estado == Entrega.ESTADO_ENTREGADA) {
                b.tvDetalle.setText(getString(R.string.doc_entregada_el, e.fechaEntrega));
                EstilosChip.estado(b.chipEstado, "ENTREGADA");
            } else {
                b.tvDetalle.setText(R.string.doc_sin_entrega);
                EstilosChip.estado(b.chipEstado, "SIN_ENTREGAR");
            }
            // Solo se califica lo que se entregó
            boolean entregada = e.estado == Entrega.ESTADO_ENTREGADA || e.estado == Entrega.ESTADO_CALIFICADA;
            b.filaPersona.setOnClickListener(entregada ? v -> {
                Bundle c = new Bundle();
                c.putInt("tareaId", tareaId);
                c.putInt("alumnoId", e.alumnoId);
                c.putString("tituloTarea", tituloTarea);
                Navigation.findNavController(v).navigate(R.id.action_entregas_to_calificar, c);
            } : null);
            b.filaPersona.setClickable(entregada);
        });
        binding.listaEntregas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaEntregas.setAdapter(adaptador);

        DocenteEntregasViewModel viewModel = new ViewModelProvider(this).get(DocenteEntregasViewModel.class);
        viewModel.getTituloTarea().observe(getViewLifecycleOwner(), titulo -> {
            tituloTarea = titulo;
            Encabezado.subtitulo(binding.encabezado, TextUtils.isEmpty(nombreBloque) ? titulo
                    : getString(R.string.adm_grupo_docente, titulo, nombreBloque));
        });
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaEntregas, adaptador, s);
            if (!(s instanceof UiState.Success)) return;
            entregas.clear();
            entregas.addAll(((UiState.Success<List<Entrega>>) s).data);
            resumen();
            mostrar();
        });
        viewModel.cargarEntregas(tareaId);
    }

    // El conteo coincide con el de la tarjeta de la tarea: entregadas incluye las ya calificadas
    private void resumen() {
        int entregadas = 0;
        for (Entrega e : entregas) {
            if (e.estado == Entrega.ESTADO_ENTREGADA || e.estado == Entrega.ESTADO_CALIFICADA) entregadas++;
        }
        int total = entregas.size();
        cifra(binding.cifraAlumnos, total, R.string.doc_alumnos, R.color.colorOnSurface);
        cifra(binding.cifraEntregadas, entregadas, R.string.doc_filtro_entregadas, R.color.colorLink);
        cifra(binding.cifraSinEntregar, total - entregadas, R.string.doc_filtro_sin_entregar, R.color.colorError);
        binding.barraAvance.setMax(Math.max(total, 1));
        binding.barraAvance.setProgress(entregadas);
        binding.tvAvance.setText(getString(R.string.fmt_entregas_de, entregadas, total));
    }

    private void cifra(ItemCifraBinding b, int valor, int etiqueta, @ColorRes int color) {
        b.tvCifra.setText(String.valueOf(valor));
        b.tvCifra.setTextColor(ContextCompat.getColor(requireContext(), color));
        b.tvEtiquetaCifra.setText(etiqueta);
        b.columnaCifra.setContentDescription(valor + " " + getString(etiqueta));
    }

    private void mostrar() {
        if (binding == null) return;
        List<Entrega> lista = new ArrayList<>();
        for (Entrega e : entregas) {
            boolean incluir;
            switch (chip) {
                case 1: incluir = e.estado == Entrega.ESTADO_ENTREGADA; break;
                case 2: incluir = e.estado == Entrega.ESTADO_ENTREGADA || e.estado == Entrega.ESTADO_CALIFICADA; break;
                case 3: incluir = e.estado == Entrega.ESTADO_CALIFICADA; break;
                case 4: incluir = e.estado == Entrega.ESTADO_SIN_ENTREGAR || e.estado == Entrega.ESTADO_BORRADOR; break;
                default: incluir = true; break;
            }
            if (incluir) lista.add(e);
        }
        adaptador.setDatos(lista);
        binding.tarjetaLista.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
        if (lista.isEmpty()) {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_entregas, getString(R.string.vacio_entregas),
                    null, null, null);
        } else {
            EstadoVacio.ocultar(binding.estadoVacio);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
