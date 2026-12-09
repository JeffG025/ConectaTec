package com.conectatec.ui.estudiante.grupos;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.DialogoAvisoBinding;
import com.conectatec.databinding.FragmentEstudianteEscanearQrBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.Margenes;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dagger.hilt.android.AndroidEntryPoint;

// EST-05 Escanear QR: lee el código del grupo con la cámara o permite escribirlo (UX-C5).
@AndroidEntryPoint
public class EstudianteEscanearQrFragment extends Fragment {

    private FragmentEstudianteEscanearQrBinding binding;
    private EstudianteGruposViewModel viewModel;
    private ExecutorService camara;
    private BarcodeScanner lector;
    private boolean detectado;
    private boolean esperando;

    private final ActivityResultLauncher<String> permisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) iniciarCamara();
                else permisoNegado();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteEscanearQrBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Margenes.bajoBarraEstado(binding.capaControles);
        viewModel = new ViewModelProvider(requireActivity()).get(EstudianteGruposViewModel.class);
        camara = Executors.newSingleThreadExecutor();
        lector = BarcodeScanning.getClient(new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE).build());

        binding.btnVolver.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.btnEscribirCodigo.setOnClickListener(v -> escribirCodigo());

        viewModel.getUnirseState().observe(getViewLifecycleOwner(), s -> {
            if (!esperando) return;
            if (s instanceof UiState.Success) {
                esperando = false;
                viewModel.cargarGrupos();
                Avisos.mostrar(requireActivity().findViewById(android.R.id.content), getString(R.string.est_te_uniste_grupo));
                NavHostFragment.findNavController(this).popBackStack();
            } else if (s instanceof UiState.Error) {
                esperando = false;
                detectado = false;
                Avisos.mostrar(binding.getRoot(), getString(R.string.est_codigo_invalido));
            }
        });

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara();
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA);
        }
    }

    private void unirse(String codigo) {
        esperando = true;
        // TODO: el servidor responde «Te uniste a {grupo}», «Este grupo ya no admite alumnos» o «Ya perteneces a este grupo»
        viewModel.unirseAGrupo(codigo);
    }

    // Diálogo con el campo «Código del grupo» en mayúsculas y los botones Cancelar y Unirme (UX-C5)
    private void escribirCodigo() {
        DialogoAvisoBinding campo = DialogoAvisoBinding.inflate(getLayoutInflater());
        campo.tilAviso.setHint(R.string.est_campo_codigo);
        campo.etAviso.setMinLines(1);
        campo.etAviso.setMaxLines(1);
        campo.etAviso.setFilters(new InputFilter[]{new InputFilter.AllCaps(), new InputFilter.LengthFilter(7)});
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.accion_unirme_grupo)
                .setView(campo.getRoot())
                .setNegativeButton(R.string.accion_cancelar, null)
                .setPositiveButton(R.string.est_unirme, (d, w) -> {
                    String codigo = Formulario.texto(campo.etAviso).toUpperCase(Locale.ROOT);
                    if (codigo.matches(EstudianteUnirseGrupoFragment.FORMATO_CODIGO)) unirse(codigo);
                    else Avisos.mostrar(binding.getRoot(), getString(R.string.est_codigo_invalido));
                })
                .show();
    }

    private void permisoNegado() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.aut_permiso_camara_titulo)
                .setMessage(R.string.est_permiso_camara_texto)
                .setNegativeButton(R.string.aut_ahora_no, null)
                .setPositiveButton(R.string.aut_abrir_ajustes, (d, w) -> startActivity(
                        new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", requireContext().getPackageName(), null))))
                .show();
    }

    private void iniciarCamara() {
        ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(requireContext());
        futuro.addListener(() -> {
            if (binding == null) return;
            try {
                ProcessCameraProvider proveedor = futuro.get();
                Preview vista = new Preview.Builder().build();
                vista.setSurfaceProvider(binding.previewCamara.getSurfaceProvider());
                ImageAnalysis analisis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
                analisis.setAnalyzer(camara, this::analizar);
                proveedor.unbindAll();
                proveedor.bindToLifecycle(getViewLifecycleOwner(), CameraSelector.DEFAULT_BACK_CAMERA, vista, analisis);
            } catch (Exception e) {
                Avisos.mostrar(binding.getRoot(), getString(R.string.est_camara_error));
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    @SuppressLint("UnsafeOptInUsageError")
    @ExperimentalGetImage
    private void analizar(@NonNull ImageProxy cuadro) {
        if (detectado || cuadro.getImage() == null) {
            cuadro.close();
            return;
        }
        InputImage imagen = InputImage.fromMediaImage(cuadro.getImage(), cuadro.getImageInfo().getRotationDegrees());
        lector.process(imagen)
                .addOnSuccessListener(codigos -> {
                    for (Barcode c : codigos) {
                        String valor = c.getRawValue();
                        if (valor == null || valor.isEmpty() || detectado || binding == null) continue;
                        detectado = true;
                        unirse(valor.trim().toUpperCase(Locale.ROOT));
                        break;
                    }
                })
                .addOnCompleteListener(t -> cuadro.close());
    }

    @Override
    public void onDestroyView() {
        if (camara != null) camara.shutdown();
        if (lector != null) lector.close();
        super.onDestroyView();
        binding = null;
    }
}
