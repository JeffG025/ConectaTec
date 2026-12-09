package com.conectatec.ui.admin.alumno;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAlumnoDetalleBinding;
import com.conectatec.databinding.ItemCifraBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
import com.conectatec.ui.admin.DatosPruebaAdmin.Usuario;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.FilasDatos;
import com.conectatec.ui.common.componentes.Margenes;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-09 Perfil del alumno visto desde los miembros de un grupo (UX-A3, UX-C2).
@AndroidEntryPoint
public class AdminAlumnoDetalleFragment extends Fragment {

    private FragmentAlumnoDetalleBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAlumnoDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        Usuario alumno = DatosPruebaAdmin.usuario(args.getInt("usuarioId"));
        Grupo grupo = DatosPruebaAdmin.grupo(args.getInt("grupoId"));
        if (alumno == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        String subtitulo = grupo == null ? getString(R.string.adm_miembros)
                : getString(R.string.adm_miembros_subtitulo, getString(R.string.adm_miembros), grupo.nombre);
        Encabezado.interno(binding.encabezado, alumno.nombre, subtitulo,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollAlumno);

        Avatar.aplicar(binding.tvAvatar, alumno.nombre, alumno.id);
        binding.tvNombre.setText(alumno.nombre);
        binding.tvCorreo.setText(alumno.correo);
        EstilosChip.rol(binding.chipRol, alumno.rol);

        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_matricula), alumno.matricula);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_carrera), alumno.carrera);
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_semestre), alumno.semestre + "°");
        FilasDatos.agregar(binding.contenedorAcademico, getString(R.string.adm_inscrita_el), alumno.registro);

        // Resumen de entregas en el grupo de origen; sin grupo no se muestra
        if (grupo == null) {
            binding.tarjetaActividad.setVisibility(View.GONE);
            return;
        }
        int[] r = DatosPruebaAdmin.resumenAlumno(alumno, grupo);
        cifra(binding.cifraEntregadas, getString(R.string.adm_n_de_m, r[0], r[1]), R.string.adm_entregadas, R.color.colorLink);
        cifra(binding.cifraCalificadas, String.valueOf(r[2]), R.string.adm_calificadas, R.color.colorSuccess);
        cifra(binding.cifraPendientes, String.valueOf(r[3]), R.string.adm_pendientes, R.color.colorWarning);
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
