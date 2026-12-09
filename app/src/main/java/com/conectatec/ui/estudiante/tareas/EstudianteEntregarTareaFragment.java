package com.conectatec.ui.estudiante.tareas;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.data.repository.EstudianteRepository;
import com.conectatec.databinding.FragmentEstudianteEntregarTareaBinding;
import com.conectatec.ui.common.CargaViewModel;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.ArchivosAdjuntos;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.BotonCarga;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TextoCambiado;
import com.conectatec.ui.estudiante.TareaAlumno;

import java.io.File;
import java.util.Collections;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// EST-08 Entregar tarea: «Confirmar entrega» se habilita con respuesta o archivo (UX-F4, UX-C3, UX-A7).
@AndroidEntryPoint
public class EstudianteEntregarTareaFragment extends Fragment {

    @Inject EstudianteRepository repositorio;
    @Inject com.conectatec.data.repository.ArchivosRepository archivosRepo;

    private FragmentEstudianteEntregarTareaBinding binding;
    private ArchivosAdjuntos adjuntos;
    private Uri foto;

    private final ActivityResultLauncher<String> elegirArchivos =
            registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
                if (uris != null && !uris.isEmpty()) adjuntos.agregar(uris);
            });

    private final ActivityResultLauncher<Uri> tomarFoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
                if (ok && foto != null) adjuntos.agregar(Collections.singletonList(foto));
            });

    private final ActivityResultLauncher<String> permisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) abrirCamara();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteEntregarTareaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        int tareaId = args.getInt("tareaId");
        String titulo = args.getString("tituloTarea", "");
        String fecha = args.getString("fechaVence", "");

        Formulario.protegerSalida(this, binding.encabezado, getString(R.string.est_entregar_tarea), titulo,
                () -> !respuesta().isEmpty() || !adjuntos.lista().isEmpty());
        Margenes.sobreNavegacion(binding.scrollFormulario);

        binding.tvTituloTarea.setText(titulo);
        binding.lineaFecha.ivIconoLinea.setImageResource(R.drawable.ic_calendario);
        binding.lineaFecha.tvLinea.setText(getString(R.string.est_vence_el_hora, fecha, "23:59"));
        Integer dias = TareaAlumno.diasHasta(fecha);
        if (dias != null && dias >= 0 && dias <= 3) {
            int naranja = ContextCompat.getColor(requireContext(), R.color.colorWarning);
            binding.lineaFecha.tvLinea.setTextColor(naranja);
            binding.lineaFecha.ivIconoLinea.setImageTintList(ColorStateList.valueOf(naranja));
        }

        adjuntos = new ArchivosAdjuntos(binding.contenedorArchivos, this::actualizar);
        binding.etRespuesta.addTextChangedListener(new TextoCambiado(this::actualizar));
        binding.btnAdjuntar.setOnClickListener(v -> elegirArchivos.launch("*/*"));
        binding.btnFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) abrirCamara();
            else permisoCamara.launch(Manifest.permission.CAMERA);
        });

        CargaViewModel<Boolean> envio = new ViewModelProvider(this).get(CargaViewModel.class);
        BotonCarga.configurar(binding.botonConfirmar, getString(R.string.est_confirmar_entrega), v ->
                envio.recargar(() -> {
                    java.util.List<Integer> ids = new java.util.ArrayList<>();
                    for (ArchivosAdjuntos.Archivo a : adjuntos.lista()) ids.add(archivosRepo.subir(a.uri).id);
                    repositorio.entregarTarea(tareaId, respuesta(), ids);
                    return true;
                }));
        binding.botonConfirmar.btnPrincipal.setIconResource(R.drawable.ic_enviar);
        envio.getEstado().observe(getViewLifecycleOwner(), s -> {
            BotonCarga.cargando(binding.botonConfirmar, s instanceof UiState.Loading);
            if (s instanceof UiState.Success) {
                Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.est_tarea_entregada));
                // Se regresa a donde se abrió la tarea, sin pasar por su detalle desactualizado
                NavHostFragment.findNavController(this).popBackStack(R.id.estudianteTareaDetalleFragment, true);
            } else if (s instanceof UiState.Error) {
                Avisos.mostrar(binding.getRoot(), getString(R.string.error_servidor_titulo));
            }
        });
        actualizar();
    }

    private void abrirCamara() {
        File archivo = new File(requireContext().getExternalFilesDir("Pictures"), "entrega_" + System.currentTimeMillis() + ".jpg");
        foto = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".fileprovider", archivo);
        tomarFoto.launch(foto);
    }

    private void actualizar() {
        if (binding == null || adjuntos == null) return;
        binding.tvArchivos.setText(getString(R.string.est_archivos_n, adjuntos.lista().size(), ArchivosAdjuntos.MAXIMO));
        binding.botonConfirmar.btnPrincipal.setEnabled(!respuesta().isEmpty() || !adjuntos.lista().isEmpty());
    }

    private String respuesta() {
        return Formulario.texto(binding.etRespuesta);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
