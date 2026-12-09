package com.conectatec.ui.auth.registro;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.conectatec.ui.common.Sesion;
import com.conectatec.R;
import com.conectatec.databinding.FragmentRegistroExitosoBinding;
import com.conectatec.ui.auth.RegistroActivity;
import com.conectatec.ui.common.ThemePreferenceManager;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;

// AUT-06 Registro exitoso: resumen de la solicitud y siguiente paso (UX-C2, UX-C7, UX-D1).
public class RegistroExitosoFragment extends Fragment {

    private FragmentRegistroExitosoBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroExitosoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RegistroViewModel viewModel = new ViewModelProvider(requireActivity()).get(RegistroViewModel.class);
        Margenes.bajoBarraEstado(binding.raizExitoso);
        PasosRegistro.completado(binding.pasos);

        String nombre = viewModel.getNombre() == null ? "" : viewModel.getNombre();
        binding.tvNombreResumen.setText(nombre);
        binding.tvCorreoResumen.setText(viewModel.getCorreo());
        Avatar.aplicar(binding.tvAvatar, nombre);
        if (viewModel.getFotoUri() != null) {
            binding.ivFoto.setImageURI(viewModel.getFotoUri());
            binding.ivFoto.setVisibility(View.VISIBLE);
        }
        EstilosChip.estado(binding.chipEstado, "ACTIVO");
        binding.aviso.tvAviso.setText(R.string.aut_exitoso_alumno);

        binding.btnContinuar.setOnClickListener(v -> Sesion.abrirModulo(requireActivity(), "ESTUDIANTE"));
        // La cuenta ya existe: Atrás lleva al mismo destino que Continuar
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        Sesion.abrirModulo(requireActivity(), "ESTUDIANTE");
                    }
                });

        // Confeti una sola vez, o nada con Reducir animaciones (UX-C7, UX-E3)
        if (savedInstanceState == null && !ThemePreferenceManager.animacionesReducidas(requireContext())) {
            binding.confeti.setRepeatCount(0);
            binding.confeti.playAnimation();
        } else {
            binding.confeti.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
