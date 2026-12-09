package com.conectatec.ui.admin.grupos;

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
import com.conectatec.databinding.FragmentAdminGruposBinding;
import com.conectatec.databinding.ItemGrupoBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-06 Grupos: todos los grupos del sistema con búsqueda y filtro por estado (UX-A5).
@AndroidEntryPoint
public class AdminGruposFragment extends Fragment {

    private FragmentAdminGruposBinding binding;
    private AdaptadorSimple<Grupo, ItemGrupoBinding> adaptador;
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminGruposBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_grupos), null);
        Margenes.sobreNavegacion(binding.listaGrupos);
        Buscador.configurar(binding.buscador, R.string.buscar_grupos, texto -> mostrar());
        ChipsFiltro.llenar(binding.chips.grupoChips, new String[]{getString(R.string.adm_filtro_todos),
                getString(R.string.adm_filtro_activos), getString(R.string.adm_filtro_desactivados)}, 0, i -> {
            chip = i;
            mostrar();
        });

        adaptador = new AdaptadorSimple<>(ItemGrupoBinding::inflate, (b, g, pos, total) -> {
            b.tvNombre.setText(g.nombre);
            b.tvMateria.setText(g.materia);
            b.tvAlumnos.setText(getString(R.string.adm_alumnos_docente, getResources().getQuantityString(
                    R.plurals.plural_alumnos, g.alumnos.size(), g.alumnos.size()), DatosPruebaAdmin.docenteDe(g)));
            EstilosChip.estado(b.chipEstado, g.activo ? "ACTIVO" : "INACTIVO");
            b.tarjetaGrupo.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("grupoId", g.id);
                Navigation.findNavController(v).navigate(R.id.action_grupos_to_detalle, args);
            });
        });
        binding.listaGrupos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaGrupos.setAdapter(adaptador);
        if (AdminDatos.cargado) mostrar();
        if (!AdminDatos.cargado) Esqueleto.mostrar(binding.listaGrupos, adaptador);
        AdminDatos.refrescar(this, () -> {
            Esqueleto.ocultar(binding.listaGrupos, adaptador);
            mostrar();
        });
    }

    // Busca por grupo, materia o docente y filtra por estado
    private void mostrar() {
        if (binding == null) return;
        Encabezado.subtitulo(binding.encabezado, getString(R.string.adm_grupos_resumen,
                DatosPruebaAdmin.GRUPOS.size(), DatosPruebaAdmin.gruposActivos()));
        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Grupo> lista = new ArrayList<>();
        for (Grupo g : DatosPruebaAdmin.GRUPOS) {
            if (chip == 1 && !g.activo || chip == 2 && g.activo) continue;
            String busqueda = (g.nombre + " " + g.materia + " " + DatosPruebaAdmin.docenteDe(g)).toLowerCase(Locale.ROOT);
            if (!texto.isEmpty() && !busqueda.contains(texto)) continue;
            lista.add(g);
        }
        adaptador.setDatos(lista);

        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_grupos,
                    getString(R.string.vacio_grupos_admin), null, null, null);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mostrar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
