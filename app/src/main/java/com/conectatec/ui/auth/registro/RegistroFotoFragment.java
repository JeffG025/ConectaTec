package com.conectatec.ui.auth.registro;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentRegistroFotoBinding;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

// AUT-04 Foto de perfil: paso 2 de 3; «Continuar» se habilita hasta tener foto (UX-C1, UX-C2).
public class RegistroFotoFragment extends Fragment {

    private static final List<String> FORMATOS = Arrays.asList("image/jpeg", "image/png", "image/webp");
    private static final long PESO_MAXIMO = 5L * 1024 * 1024;
    private static final int LADO_MINIMO_PX = 256;

    private FragmentRegistroFotoBinding binding;
    private RegistroViewModel viewModel;
    private Uri fotoCamara;

    private final ActivityResultLauncher<String> galeria =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) aceptarSiEsValida(uri);
            });

    private final ActivityResultLauncher<Uri> camara =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
                if (ok && fotoCamara != null) aceptarSiEsValida(fotoCamara);
            });

    private final ActivityResultLauncher<String> permisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) abrirCamara();
                else mostrarPermisoNegado();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroFotoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(RegistroViewModel.class);

        Encabezado.interno(binding.encabezado, getString(R.string.aut_foto_titulo),
                getString(R.string.aut_registro), v -> Navigation.findNavController(v).navigateUp());
        PasosRegistro.mostrar(binding.pasos, 2);

        if (viewModel.getFotoUri() != null) mostrarFoto(viewModel.getFotoUri());

        binding.btnTomarFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                abrirCamara();
            } else {
                permisoCamara.launch(Manifest.permission.CAMERA);
            }
        });
        binding.btnGaleria.setOnClickListener(v -> galeria.launch("image/*"));
        binding.btnContinuar.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_foto_to_verificando));
    }

    private void abrirCamara() {
        File archivo = new File(requireContext().getExternalFilesDir("Pictures"), "foto_perfil.jpg");
        fotoCamara = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", archivo);
        camara.launch(fotoCamara);
    }

    private void mostrarPermisoNegado() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.aut_permiso_camara_titulo)
                .setMessage(R.string.aut_permiso_camara_texto)
                .setNegativeButton(R.string.aut_ahora_no, null)
                .setPositiveButton(R.string.aut_abrir_ajustes, (d, w) -> startActivity(
                        new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", requireContext().getPackageName(), null))))
                .show();
    }

    // Formato JPG, PNG o WebP, hasta 5 MB y al menos 256 × 256 px (UX-C2)
    private void aceptarSiEsValida(Uri uri) {
        ContentResolver cr = requireContext().getContentResolver();
        String tipo = cr.getType(uri);
        @StringRes int error = 0;
        if (tipo != null && !FORMATOS.contains(tipo)) {
            error = R.string.aut_foto_formato;
        } else if (peso(cr, uri) > PESO_MAXIMO) {
            error = R.string.aut_foto_pesada;
        } else if (!tamanoSuficiente(cr, uri)) {
            error = R.string.aut_foto_chica;
        }
        if (error != 0) {
            Avisos.mostrar(binding.getRoot(), getString(error));
            return;
        }
        // TODO: recortar 1:1, redimensionar a 512 × 512 y comprimir en JPEG 85 antes de subirla
        verificarRostro(uri);
    }

    // Detección de rostro en el teléfono; mientras revisa no se puede continuar
    private void verificarRostro(Uri uri) {
        binding.btnContinuar.setEnabled(false);
        binding.btnTomarFoto.setEnabled(false);
        binding.btnGaleria.setEnabled(false);
        Avisos.mostrar(binding.getRoot(), getString(R.string.aut_foto_revisando));
        VerificadorRostro.verificar(requireContext(), uri, error -> {
            if (binding == null) return;
            binding.btnTomarFoto.setEnabled(true);
            binding.btnGaleria.setEnabled(true);
            if (error != 0) {
                binding.btnContinuar.setEnabled(viewModel.getFotoUri() != null);
                Avisos.mostrar(binding.getRoot(), getString(error));
                return;
            }
            viewModel.setFotoUri(uri);
            mostrarFoto(uri);
        });
    }

    private static long peso(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[]{OpenableColumns.SIZE}, null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) return c.getLong(0);
        } catch (Exception ignorada) {
            // Sin tamaño conocido se acepta y lo valida el servidor
        }
        return 0;
    }

    private static boolean tamanoSuficiente(ContentResolver cr, Uri uri) {
        BitmapFactory.Options op = new BitmapFactory.Options();
        op.inJustDecodeBounds = true;
        try (InputStream in = cr.openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, op);
        } catch (Exception e) {
            return true;
        }
        return op.outWidth <= 0 || Math.min(op.outWidth, op.outHeight) >= LADO_MINIMO_PX;
    }

    private void mostrarFoto(Uri uri) {
        binding.ivFotoPreview.setImageURI(null);
        binding.ivFotoPreview.setImageURI(uri);
        binding.ivFotoPreview.setVisibility(View.VISIBLE);
        binding.ivFotoPlaceholder.setVisibility(View.GONE);
        binding.btnContinuar.setEnabled(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
