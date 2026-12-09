package com.conectatec.ui.docente.grupos;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentDocenteQrGrupoBinding;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.Portapapeles;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.OutputStream;
import java.util.EnumMap;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-05 Código QR del grupo: se comparte, se copia el código o se guarda en Galería (UX-C5).
@AndroidEntryPoint
public class DocenteQrGrupoFragment extends Fragment {

    private static final int LADO_PNG = 1024;

    private FragmentDocenteQrGrupoBinding binding;
    private String codigo;
    private String nombreGrupo;

    // Antes de Android 10 guardar en Galería requiere el permiso de escritura
    private final ActivityResultLauncher<String> permisoEscritura =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) guardar();
                else Avisos.mostrar(binding.getRoot(), getString(R.string.doc_qr_error));
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteQrGrupoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        codigo = args.getString("codigoUnion", "");
        nombreGrupo = args.getString("nombreGrupo", "");

        Encabezado.interno(binding.encabezado, getString(R.string.doc_codigo_qr), nombreGrupo,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollQr);

        binding.tvNombreGrupo.setText(nombreGrupo);
        binding.tvCodigo.setText(codigo);
        binding.ivQr.setImageBitmap(qr(codigo, LADO_PNG));
        binding.ivQr.setContentDescription(getString(R.string.doc_cd_qr, nombreGrupo));
        binding.btnCopiar.setOnClickListener(v ->
                Portapapeles.copiar(binding.getRoot(), codigo, getString(R.string.snack_codigo_copiado)));
        binding.btnDescargar.setOnClickListener(v -> {
            boolean pedirPermiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                    && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED;
            if (pedirPermiso) permisoEscritura.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            else guardar();
        });
    }

    // QR negro con margen blanco; el contenido es el código de unión
    @Nullable
    private static Bitmap qr(String contenido, int lado) {
        if (contenido.isEmpty()) return null;
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 2);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            BitMatrix m = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, lado, lado, hints);
            int[] pixeles = new int[lado * lado];
            for (int y = 0; y < lado; y++) {
                for (int x = 0; x < lado; x++) pixeles[y * lado + x] = m.get(x, y) ? Color.BLACK : Color.WHITE;
            }
            return Bitmap.createBitmap(pixeles, lado, lado, Bitmap.Config.ARGB_8888);
        } catch (Exception e) {
            return null;
        }
    }

    // PNG de 1024 × 1024 con el nombre «QR_{grupo}.png» en la carpeta de imágenes
    private void guardar() {
        Bitmap imagen = qr(codigo, LADO_PNG);
        boolean ok = false;
        if (imagen != null) {
            ContentValues valores = new ContentValues();
            valores.put(MediaStore.Images.Media.DISPLAY_NAME, "QR_" + nombreGrupo.replaceAll("[^A-Za-z0-9áéíóúÁÉÍÓÚñÑ]+", "_") + ".png");
            valores.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                valores.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ConectaTec");
            }
            try {
                Uri uri = requireContext().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
                if (uri != null) {
                    try (OutputStream salida = requireContext().getContentResolver().openOutputStream(uri)) {
                        ok = salida != null && imagen.compress(Bitmap.CompressFormat.PNG, 100, salida);
                    }
                }
            } catch (Exception ignorada) {
                ok = false;
            }
        }
        Avisos.mostrar(binding.getRoot(), getString(ok ? R.string.doc_qr_guardado : R.string.doc_qr_error));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
