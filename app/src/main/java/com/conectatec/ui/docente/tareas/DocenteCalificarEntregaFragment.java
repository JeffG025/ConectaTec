package com.conectatec.ui.docente.tareas;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.data.model.Entrega;
import com.conectatec.databinding.FragmentDocenteCalificarEntregaBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.ArchivosAdjuntos;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.Envio;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-14 Calificar entrega: calificación de 0 a 100 y retroalimentación opcional (UX-F4, UX-C3, UX-A7).
@AndroidEntryPoint
public class DocenteCalificarEntregaFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.TareasRepository repositorio;
    @javax.inject.Inject com.conectatec.data.repository.ArchivosRepository archivosRepo;

    private FragmentDocenteCalificarEntregaBinding binding;
    private String calificacionInicial = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteCalificarEntregaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        String tituloTarea = args.getString("tituloTarea", "");

        Formulario.protegerSalida(this, binding.encabezado, getString(R.string.doc_calificar_entrega), tituloTarea,
                () -> !Formulario.texto(binding.etCalificacion).equals(calificacionInicial)
                        || !Formulario.texto(binding.etRetro).isEmpty());
        Margenes.sobreNavegacion(binding.scrollFormulario);

        binding.etCalificacion.addTextChangedListener(new TextoCambiado(() -> {
            binding.btnGuardar.setEnabled(!Formulario.texto(binding.etCalificacion).isEmpty());
            if (binding.tilCalificacion.getError() != null) calificacionValida();
        }));
        binding.etCalificacion.setOnFocusChangeListener((v, foco) -> {
            if (!foco && !Formulario.texto(binding.etCalificacion).isEmpty()) calificacionValida();
        });
        binding.btnGuardar.setOnClickListener(v -> guardar());

        DocenteCalificarEntregaViewModel viewModel = new ViewModelProvider(this).get(DocenteCalificarEntregaViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            if (s instanceof UiState.Success) mostrar(((UiState.Success<Entrega>) s).data, tituloTarea);
        });
        viewModel.cargarEntrega(args.getInt("tareaId"), args.getInt("alumnoId"));
    }

    private void mostrar(Entrega e, String tituloTarea) {
        if (binding == null) return;
        // El nombre del alumno va en el subtítulo junto con la tarea (UX-A3)
        Encabezado.subtitulo(binding.encabezado, TextUtils.isEmpty(tituloTarea) ? e.alumnoNombre
                : getString(R.string.adm_grupo_docente, e.alumnoNombre, tituloTarea));
        Avatar.aplicar(binding.tvAvatar, e.alumnoNombre, e.alumnoId);
        binding.tvNombre.setText(e.alumnoNombre);
        binding.tvFecha.setText(getString(R.string.doc_entregada_a_tiempo, e.fechaEntrega));
        EstilosChip.estado(binding.chipEstado, e.estado == Entrega.ESTADO_CALIFICADA ? "CALIFICADA" : "ENTREGADA");
        binding.tvComentario.setVisibility(TextUtils.isEmpty(e.comentario) ? View.GONE : View.VISIBLE);
        binding.tvComentario.setText(getString(R.string.doc_comentario, e.comentario));

        com.conectatec.ui.common.componentes.ArchivosAdjuntos.mostrarAdjuntos(binding.contenedorArchivos, e.archivos,
                a -> com.conectatec.ui.common.Descargas.abrir(this, archivosRepo, a));

        if (e.calificacion != null) {
            calificacionInicial = String.valueOf(e.calificacion);
            binding.etCalificacion.setText(calificacionInicial);
        }
    }

    private boolean calificacionValida() {
        String texto = Formulario.texto(binding.etCalificacion);
        boolean valida = !texto.isEmpty() && Integer.parseInt(texto) <= 100;
        binding.tilCalificacion.setError(valida ? null : getString(R.string.doc_error_calificacion));
        return valida;
    }

    private void guardar() {
        if (!calificacionValida()) return;
        int tareaId = requireArguments().getInt("tareaId");
        int alumnoId = requireArguments().getInt("alumnoId");
        int nota = Integer.parseInt(Formulario.texto(binding.etCalificacion));
        String retro = Formulario.texto(binding.etRetro);
        Envio.enviar(this, binding.btnGuardar,
                () -> repositorio.calificar(tareaId, alumnoId, nota, retro), () -> {
            Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.doc_calificacion_guardada));
            NavHostFragment.findNavController(this).popBackStack();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
