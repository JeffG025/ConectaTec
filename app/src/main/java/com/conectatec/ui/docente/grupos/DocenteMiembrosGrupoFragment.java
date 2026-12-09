package com.conectatec.ui.docente.grupos;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Miembro;
import com.conectatec.databinding.FragmentDocenteMiembrosGrupoBinding;
import com.conectatec.databinding.ItemPersonaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-06 Miembros del grupo con accesos directos a su perfil y a un mensaje privado (UX-B13, UX-F2).
@AndroidEntryPoint
public class DocenteMiembrosGrupoFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.ChatRepository chatRepository;

    private FragmentDocenteMiembrosGrupoBinding binding;
    private AdaptadorSimple<Miembro, ItemPersonaBinding> adaptador;
    private final List<Miembro> miembros = new ArrayList<>();
    private String nombreGrupo = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteMiembrosGrupoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int grupoId = getArguments() == null ? 0 : getArguments().getInt("grupoId");
        Encabezado.interno(binding.encabezado, getString(R.string.adm_miembros), null,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollMiembros);
        Buscador.configurar(binding.buscador, R.string.adm_buscar_alumno, texto -> mostrar());

        ColorStateList enlace = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.colorLink));
        adaptador = new AdaptadorSimple<>(ItemPersonaBinding::inflate, (b, m, pos, total) -> {
            Avatar.aplicar(b.tvAvatar, m.nombre, m.id);
            b.tvNombre.setText(m.nombre);
            b.tvDetalle.setText(getString(R.string.adm_matricula_n, m.matricula));
            b.divisor.setVisibility(pos == total - 1 ? View.GONE : View.VISIBLE);
            b.btnAccion1.setVisibility(View.VISIBLE);
            b.btnAccion1.setIconResource(R.drawable.ic_perfil);
            b.btnAccion1.setIconTint(enlace);
            b.btnAccion1.setContentDescription(getString(R.string.doc_cd_ver_perfil, m.nombre));
            b.btnAccion1.setOnClickListener(v -> abrirPerfil(m));
            b.btnAccion2.setVisibility(View.VISIBLE);
            b.btnAccion2.setIconResource(R.drawable.ic_chat);
            b.btnAccion2.setIconTint(enlace);
            b.btnAccion2.setContentDescription(getString(R.string.doc_cd_mensaje, m.nombre));
            b.btnAccion2.setOnClickListener(v -> {
                com.conectatec.data.model.Sala[] sala = new com.conectatec.data.model.Sala[1];
                com.conectatec.ui.common.Envio.enviar(this, v, () -> sala[0] = chatRepository.abrirPrivado(m.id), () -> {
                    Bundle args = new Bundle();
                    args.putInt("salaId", sala[0].id);
                    args.putString("nombreSala", m.nombre);
                    Navigation.findNavController(v).navigate(R.id.action_miembros_to_conversacion, args);
                });
            });
            b.filaPersona.setOnClickListener(v -> abrirPerfil(m));
        });
        binding.listaMiembros.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaMiembros.setAdapter(adaptador);

        DocenteGrupoDetalleViewModel grupoVm = new ViewModelProvider(this).get(DocenteGrupoDetalleViewModel.class);
        grupoVm.getState().observe(getViewLifecycleOwner(), estado -> {
            if (!(estado instanceof UiState.Success)) return;
            Grupo g = ((UiState.Success<Grupo>) estado).data;
            nombreGrupo = g.nombre;
            Encabezado.subtitulo(binding.encabezado, getString(R.string.adm_miembros_subtitulo, g.nombre,
                    getResources().getQuantityString(R.plurals.plural_alumnos, g.totalAlumnos, g.totalAlumnos)));
        });
        grupoVm.cargarDetalle(grupoId);

        DocenteMiembrosViewModel viewModel = new ViewModelProvider(this).get(DocenteMiembrosViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            Esqueleto.segun(binding.listaMiembros, adaptador, estado);
            if (!(estado instanceof UiState.Success)) return;
            miembros.clear();
            miembros.addAll(((UiState.Success<List<Miembro>>) estado).data);
            mostrar();
        });
        viewModel.cargarMiembros(grupoId);
    }

    private void abrirPerfil(Miembro m) {
        Bundle args = new Bundle();
        args.putInt("alumnoId", m.id);
        args.putString("nombre", m.nombre);
        args.putString("iniciales", m.iniciales);
        args.putString("correo", m.correo);
        args.putString("matricula", m.matricula);
        args.putString("nombreGrupo", nombreGrupo);
        Navigation.findNavController(requireView()).navigate(R.id.action_miembros_to_perfil_alumno, args);
    }

    private void mostrar() {
        if (binding == null) return;
        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Miembro> lista = new ArrayList<>();
        for (Miembro m : miembros) {
            if (texto.isEmpty() || m.nombre.toLowerCase(Locale.ROOT).contains(texto)
                    || m.matricula.toLowerCase(Locale.ROOT).contains(texto)) lista.add(m);
        }
        adaptador.setDatos(lista);
        binding.tarjetaLista.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
        if (!lista.isEmpty()) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else {
            // Sin alumnos: el QR está en el detalle del grupo, un nivel arriba
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_usuarios, getString(R.string.vacio_miembros),
                    null, getString(R.string.accion_ver_qr), v -> Navigation.findNavController(v).navigateUp());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
