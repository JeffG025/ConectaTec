package com.conectatec.ui.estudiante.grupos;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.FragmentEstudianteUnirseGrupoBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.BotonCarga;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;

import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// EST-04 Unirme a un grupo con QR o con el código TC-XXXX; «Unirme» se habilita con un código completo (UX-C5, UX-F4).
@AndroidEntryPoint
public class EstudianteUnirseGrupoFragment extends Fragment {

    static final String FORMATO_CODIGO = "TC-[A-Z0-9]{4}";

    private FragmentEstudianteUnirseGrupoBinding binding;
    private boolean esperando;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteUnirseGrupoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.interno(binding.encabezado, getString(R.string.accion_unirme_grupo), getString(R.string.nav_grupos),
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollUnirse);
        binding.btnEscanear.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_estudiante_unirse_to_escanear_qr));

        EstudianteGruposViewModel viewModel = new ViewModelProvider(requireActivity()).get(EstudianteGruposViewModel.class);
        BotonCarga.configurar(binding.botonUnirme, getString(R.string.est_unirme), v -> {
            esperando = true;
            viewModel.unirseAGrupo(codigo());
        });
        binding.botonUnirme.btnPrincipal.setEnabled(false);

        binding.etCodigo.setFilters(new InputFilter[]{new InputFilter.AllCaps(), new InputFilter.LengthFilter(7)});
        binding.etCodigo.addTextChangedListener(new TextoCambiado(() -> {
            binding.tilCodigo.setError(null);
            binding.botonUnirme.btnPrincipal.setEnabled(codigo().matches(FORMATO_CODIGO));
        }));

        // El estado vive en la actividad: solo se atiende la respuesta de un intento hecho aquí
        viewModel.getUnirseState().observe(getViewLifecycleOwner(), s -> {
            if (!esperando) return;
            BotonCarga.cargando(binding.botonUnirme, s instanceof UiState.Loading);
            if (s instanceof UiState.Success) {
                esperando = false;
                viewModel.cargarGrupos();
                Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.est_te_uniste_grupo));
                NavHostFragment.findNavController(this).popBackStack();
            } else if (s instanceof UiState.Error) {
                esperando = false;
                // TODO: el servidor distingue «Este grupo ya no admite alumnos» y «Ya perteneces a este grupo»
                binding.tilCodigo.setError(getString(R.string.est_codigo_invalido));
            }
        });
    }

    private String codigo() {
        return Formulario.texto(binding.etCodigo).toUpperCase(Locale.ROOT);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
