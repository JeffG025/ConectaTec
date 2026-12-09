package com.conectatec.ui.docente.grupos;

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

import com.conectatec.R;
import com.conectatec.data.model.AlumnoPerfil;
import com.conectatec.databinding.FragmentDocenteAlumnoPerfilBinding;
import com.conectatec.databinding.ItemCifraBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.FilasDatos;
import com.conectatec.ui.common.componentes.Margenes;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-07 Perfil del alumno: información académica, actividad en el grupo y mensaje privado (UX-C2, UX-B11).
@AndroidEntryPoint
public class DocenteAlumnoPerfilFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.ChatRepository chatRepository;

    private FragmentDocenteAlumnoPerfilBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteAlumnoPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle a = getArguments() == null ? new Bundle() : getArguments();
        int alumnoId = a.getInt("alumnoId");
        String nombre = a.getString("nombre", "");
        String grupo = a.getString("nombreGrupo", "");

        String subtitulo = TextUtils.isEmpty(grupo) ? getString(R.string.adm_miembros)
                : getString(R.string.adm_miembros_subtitulo, getString(R.string.adm_miembros), grupo);
        Encabezado.interno(binding.encabezado, nombre, subtitulo, v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollAlumno);

        Avatar.aplicar(binding.tvAvatar, nombre, alumnoId);
        binding.tvNombre.setText(nombre);
        binding.tvCorreo.setText(a.getString("correo", ""));
        EstilosChip.rol(binding.chipRol, "ESTUDIANTE");
        binding.btnMensaje.setOnClickListener(v -> {
            com.conectatec.data.model.Sala[] sala = new com.conectatec.data.model.Sala[1];
            com.conectatec.ui.common.Envio.enviar(this, v, () -> sala[0] = chatRepository.abrirPrivado(alumnoId), () -> {
                Bundle args = new Bundle();
                args.putInt("salaId", sala[0].id);
                args.putString("nombreSala", nombre);
                Navigation.findNavController(v).navigate(R.id.action_perfil_alumno_to_conversacion, args);
            });
        });

        DocenteAlumnoPerfilViewModel viewModel = new ViewModelProvider(this).get(DocenteAlumnoPerfilViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            if (estado instanceof UiState.Success) mostrar(((UiState.Success<AlumnoPerfil>) estado).data);
        });
        viewModel.cargarPerfil(alumnoId, nombre, a.getString("iniciales", ""), a.getString("correo", ""),
                a.getString("matricula", ""));
    }

    private void mostrar(AlumnoPerfil p) {
        if (binding == null) return;
        binding.contenedorAcademico.removeViews(1, binding.contenedorAcademico.getChildCount() - 1);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_matricula), p.matricula);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_carrera), p.carrera);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_semestre), p.semestre);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_inscrita_el), p.fechaInscripcion);

        // Cada cifra lleva su etiqueta: Entregadas, Calificadas y Pendientes
        cifra(binding.cifraEntregadas, getString(R.string.adm_n_de_m, p.entregadas, p.totalActividades),
                R.string.adm_entregadas, R.color.colorLink);
        cifra(binding.cifraCalificadas, String.valueOf(p.calificadas), R.string.adm_calificadas, R.color.colorSuccess);
        cifra(binding.cifraPendientes, String.valueOf(p.pendientes), R.string.adm_pendientes, R.color.colorWarning);
    }

    private void cifra(ItemCifraBinding b, String valor, int etiqueta, @ColorRes int color) {
        b.tvCifra.setText(valor);
        b.tvCifra.setTextColor(ContextCompat.getColor(requireContext(), color));
        b.tvEtiquetaCifra.setText(etiqueta);
        b.columnaCifra.setContentDescription(valor + " " + getString(etiqueta));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
