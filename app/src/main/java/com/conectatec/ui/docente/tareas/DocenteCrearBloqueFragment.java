package com.conectatec.ui.docente.tareas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.FragmentDocenteCrearBloqueBinding;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.Envio;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-10 Nuevo bloque: el número se asigna en orden y la vista previa sigue al nombre (UX-B12, UX-F4, UX-A7).
@AndroidEntryPoint
public class DocenteCrearBloqueFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.TareasRepository repositorio;

    private FragmentDocenteCrearBloqueBinding binding;
    private int numero;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteCrearBloqueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        numero = Math.max(args.getInt("siguienteNumero", 1), 1);
        int grupoId = args.getInt("grupoId");

        Formulario.protegerSalida(this, binding.encabezado, getString(R.string.doc_nuevo_bloque),
                args.getString("nombreGrupo", ""), () -> !nombre().isEmpty());
        Margenes.sobreNavegacion(binding.scrollFormulario);

        binding.etNumero.setText(getString(R.string.doc_bloque_n, numero));
        binding.tilNumero.setEndIconContentDescription(R.string.doc_numero_ayuda);
        binding.previa.tvInsignia.setText(String.valueOf(numero));
        binding.previa.tvDetallePrevia.setText(R.string.doc_previa_bloque);
        binding.etNombre.addTextChangedListener(new TextoCambiado(this::actualizar));
        actualizar();

        binding.btnCrear.setOnClickListener(v -> {
            if (nombre().isEmpty()) {
                binding.tilNombre.setError(getString(R.string.doc_error_nombre_bloque));
                return;
            }
            String nombreBloque = nombre();
            Envio.enviar(this, binding.btnCrear,
                    () -> repositorio.crearBloque(grupoId, nombreBloque), () -> {
                Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.doc_bloque_creado));
                NavHostFragment.findNavController(this).popBackStack();
            });
        });
    }

    private void actualizar() {
        String n = nombre();
        binding.previa.tvTituloPrevia.setText(getString(R.string.doc_bloque_titulo, numero,
                n.isEmpty() ? getString(R.string.doc_previa_bloque_nombre) : n));
        binding.btnCrear.setEnabled(!n.isEmpty());
        if (!n.isEmpty()) binding.tilNombre.setError(null);
    }

    private String nombre() {
        return Formulario.texto(binding.etNombre);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
