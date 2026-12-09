package com.conectatec.ui.admin.actividades;

import com.conectatec.ui.common.componentes.Esqueleto;
import com.conectatec.ui.admin.AdminDatos;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminActividadesBinding;
import com.conectatec.databinding.ItemTareaBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Actividad;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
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

// ADM-10 Actividades: tareas de todos los grupos con búsqueda y filtro por estado (UX-A5, UX-B7).
@AndroidEntryPoint
public class AdminActividadesFragment extends Fragment {

    // Chips del documento: Todas · En curso · Vencidas · Completadas
    private static final String[] ESTADO_DE_CHIP = {null, "EN_CURSO", "VENCIDA", "COMPLETADA"};

    private FragmentAdminActividadesBinding binding;
    private AdaptadorSimple<Actividad, ItemTareaBinding> adaptador;
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminActividadesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_actividades),
                getString(R.string.adm_actividades_resumen, DatosPruebaAdmin.ACTIVIDADES.size()));
        Margenes.sobreNavegacion(binding.listaActividades);
        Buscador.configurar(binding.buscador, R.string.buscar_tarea, texto -> mostrar());
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todas),
                getString(R.string.adm_filtro_en_curso), getString(R.string.adm_filtro_vencidas),
                getString(R.string.adm_filtro_completadas)}, 0, i -> {
            chip = i;
            mostrar();
        });

        adaptador = new AdaptadorSimple<>(ItemTareaBinding::inflate, (b, a, pos, total) -> {
            Grupo g = DatosPruebaAdmin.grupo(a.grupoId);
            int alumnos = g == null ? 0 : g.alumnos.size();
            TarjetaTarea.enlazar(b, a.tipo, a.titulo, fecha(a), a.estado, a.entregadas(), alumnos, null);
            TarjetaTarea.subtitulo(b, g == null ? null
                    : getString(R.string.adm_grupo_docente, g.nombre, DatosPruebaAdmin.docenteDe(g)));
            b.tarjetaTarea.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("actividadId", a.id);
                Navigation.findNavController(v).navigate(R.id.action_actividades_to_detalle, args);
            });
        });
        binding.listaActividades.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaActividades.setAdapter(adaptador);
        if (AdminDatos.cargado) mostrar();
        if (!AdminDatos.cargado) Esqueleto.mostrar(binding.listaActividades, adaptador);
        AdminDatos.refrescar(this, () -> {
            Esqueleto.ocultar(binding.listaActividades, adaptador);
            mostrar();
        });
    }

    // «Venció el» para las tareas cerradas y «Vence el» para las que siguen abiertas
    static String fecha(Fragment f, Actividad a) {
        return f.getString(a.estado.equals("EN_CURSO") ? R.string.fmt_vence_el : R.string.fmt_vencio_el, a.fecha);
    }

    private String fecha(Actividad a) {
        return fecha(this, a);
    }

    private void mostrar() {
        if (binding == null) return;
        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Actividad> lista = new ArrayList<>();
        for (Actividad a : DatosPruebaAdmin.ACTIVIDADES) {
            if (ESTADO_DE_CHIP[chip] != null && !a.estado.equals(ESTADO_DE_CHIP[chip])) continue;
            if (!texto.isEmpty() && !a.titulo.toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(a);
        }
        adaptador.setDatos(lista);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_tareas,
                    getString(R.string.vacio_tareas), null, null, null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
