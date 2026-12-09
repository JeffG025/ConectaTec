package com.conectatec.ui.admin.grupos;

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
import com.conectatec.databinding.FragmentAdminMiembrosGrupoBinding;
import com.conectatec.databinding.ItemPersonaBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
import com.conectatec.ui.admin.DatosPruebaAdmin.Usuario;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-08 Miembros del grupo con buscador (UX-A3, UX-A5).
@AndroidEntryPoint
public class AdminMiembrosGrupoFragment extends Fragment {

    private FragmentAdminMiembrosGrupoBinding binding;
    private AdaptadorSimple<Usuario, ItemPersonaBinding> adaptador;
    private Grupo grupo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminMiembrosGrupoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        grupo = DatosPruebaAdmin.grupo(getArguments() == null ? 0 : getArguments().getInt("grupoId"));
        if (grupo == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        int total = grupo.alumnos.size();
        Encabezado.interno(binding.encabezado, getString(R.string.adm_miembros),
                getString(R.string.adm_miembros_subtitulo, grupo.nombre,
                        getResources().getQuantityString(R.plurals.plural_alumnos, total, total)),
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollMiembros);
        Buscador.configurar(binding.buscador, R.string.adm_buscar_alumno, texto -> mostrar());

        adaptador = new AdaptadorSimple<>(ItemPersonaBinding::inflate, (b, u, pos, n) -> {
            Avatar.aplicar(b.tvAvatar, u.nombre, u.id);
            b.tvNombre.setText(u.nombre);
            b.tvDetalle.setText(getString(R.string.adm_matricula_n, u.matricula));
            b.chipRol.setVisibility(View.VISIBLE);
            EstilosChip.rol(b.chipRol, u.rol);
            b.divisor.setVisibility(pos == n - 1 ? View.GONE : View.VISIBLE);
            b.filaPersona.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("usuarioId", u.id);
                args.putInt("grupoId", grupo.id);
                Navigation.findNavController(v).navigate(R.id.action_miembros_to_alumno_detalle, args);
            });
        });
        binding.listaMiembros.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaMiembros.setAdapter(adaptador);
        mostrar();
    }

    private void mostrar() {
        if (binding == null) return;
        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Usuario> lista = new ArrayList<>();
        for (Usuario u : DatosPruebaAdmin.alumnosDe(grupo)) {
            if (texto.isEmpty() || u.nombre.toLowerCase(Locale.ROOT).contains(texto)
                    || u.matricula.toLowerCase(Locale.ROOT).contains(texto)) lista.add(u);
        }
        adaptador.setDatos(lista);
        binding.tarjetaLista.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_usuarios,
                    getString(R.string.vacio_miembros), null, null, null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
