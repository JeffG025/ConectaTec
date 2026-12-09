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
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentRegistroFallidoBinding;
import com.conectatec.ui.common.componentes.Margenes;

// AUT-07 Registro fallido: muestra el motivo real del rechazo de la foto (UX-C1).
public class RegistroFallidoFragment extends Fragment {

    private FragmentRegistroFallidoBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroFallidoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RegistroViewModel viewModel = new ViewModelProvider(requireActivity()).get(RegistroViewModel.class);
        Margenes.bajoBarraEstado(binding.raizFallido);

        int motivo = viewModel.getMotivoRechazo();
        binding.tvMotivoError.setText(motivo != 0 ? motivo : R.string.aut_motivo_sin_rostro);
        if (viewModel.getMensajeError() != null) binding.tvMotivoError.setText(viewModel.getMensajeError());

        // Los datos ya se guardaron: intentar de nuevo solo regresa a la foto
        binding.btnIntentarDeNuevo.setOnClickListener(v -> volverAFoto());
        binding.btnVolverLogin.setOnClickListener(v -> requireActivity().finish());
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        volverAFoto();
                    }
                });
    }

    private void volverAFoto() {
        Navigation.findNavController(requireView()).navigate(R.id.action_fallido_to_foto);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
