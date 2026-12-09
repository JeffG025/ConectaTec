package com.conectatec.ui.docente.grupos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.FragmentDocenteCrearGrupoBinding;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.Envio;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-03 Nuevo grupo: vista previa en vivo y «Crear grupo» habilitado con nombre y materia (UX-F4, UX-A7).
@AndroidEntryPoint
public class DocenteCrearGrupoFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.GruposRepository repositorio;

    private FragmentDocenteCrearGrupoBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteCrearGrupoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Formulario.protegerSalida(this, binding.encabezado, getString(R.string.doc_nuevo_grupo),
                getString(R.string.nav_grupos), () -> !nombre().isEmpty() || !materia().isEmpty()
                        || !Formulario.texto(binding.etDescripcion).isEmpty());
        Margenes.sobreNavegacion(binding.scrollFormulario);

        TextoCambiado alEscribir = new TextoCambiado(this::actualizar);
        binding.etNombre.addTextChangedListener(alEscribir);
        binding.etMateria.addTextChangedListener(alEscribir);
        binding.etNombre.setOnFocusChangeListener((v, foco) -> { if (!foco) validar(); });
        binding.etMateria.setOnFocusChangeListener((v, foco) -> { if (!foco) validar(); });
        actualizar();

        binding.btnCrear.setOnClickListener(v -> {
            if (!validar()) return;
            String nombreGrupo = nombre();
            String materiaGrupo = materia();
            String descripcion = Formulario.texto(binding.etDescripcion);
            Envio.enviar(this, binding.btnCrear,
                    () -> repositorio.crear(nombreGrupo, materiaGrupo, descripcion), () -> {
                Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.doc_grupo_creado));
                NavHostFragment.findNavController(this).popBackStack();
            });
        });
    }

    // La vista previa muestra lo escrito; sin nombre no muestra «?» como inicial
    private void actualizar() {
        String n = nombre();
        binding.previa.tvInsignia.setText(n.isEmpty() ? "" : Avatar.iniciales(n));
        binding.previa.tvTituloPrevia.setText(n.isEmpty() ? getString(R.string.doc_campo_nombre_grupo) : n);
        binding.previa.tvDetallePrevia.setText(getString(R.string.doc_previa_grupo,
                materia().isEmpty() ? getString(R.string.doc_campo_materia) : materia()));
        binding.btnCrear.setEnabled(!n.isEmpty() && !materia().isEmpty());
        if (binding.tilNombre.getError() != null || binding.tilMateria.getError() != null) validar();
    }

    // Nombre y materia de 3 a 60 caracteres (UX-F4)
    private boolean validar() {
        boolean nombreOk = nombre().length() >= 3;
        boolean materiaOk = materia().length() >= 3;
        binding.tilNombre.setError(nombreOk || nombre().isEmpty() ? null : getString(R.string.doc_error_nombre_grupo));
        binding.tilMateria.setError(materiaOk || materia().isEmpty() ? null : getString(R.string.doc_error_materia));
        return nombreOk && materiaOk;
    }

    private String nombre() { return Formulario.texto(binding.etNombre); }

    private String materia() { return Formulario.texto(binding.etMateria); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
