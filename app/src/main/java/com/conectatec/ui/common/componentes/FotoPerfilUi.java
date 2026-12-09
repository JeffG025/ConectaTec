package com.conectatec.ui.common.componentes;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.conectatec.R;
import com.conectatec.data.repository.FotoPerfilRepository;
import com.conectatec.ui.auth.registro.VerificadorRostro;
import com.conectatec.ui.common.Sesion;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Foto de perfil: se muestra en el avatar (con las iniciales como respaldo) y se cambia desde Perfil
 * con cámara o galería. Antes de subirla se comprueba el rostro en el teléfono y se reduce a 512 × 512.
 */
public final class FotoPerfilUi {

    private static final ExecutorService FONDO = Executors.newSingleThreadExecutor();
    private static final int LADO = 512;
    private static final int LADO_MAXIMO_LECTURA = 1536;

    private FotoPerfilUi() {}

    /** Pone la copia guardada al instante y, si falta, la pide al servidor en segundo plano. */
    public static void mostrar(Context ctx, ImageView foto, View iniciales) {
        FotoPerfilRepository repo = Sesion.fotoPerfil(ctx);
        aplicar(foto, iniciales, repo.enCache());
        if (repo.sincronizada()) return;
        FONDO.execute(() -> {
            try {
                File f = repo.actual();
                foto.post(() -> aplicar(foto, iniciales, f));
            } catch (Exception ignorada) {
                // Sin red se queda con lo que haya en caché; se reintenta la próxima vez
            }
        });
    }

    private static void aplicar(ImageView foto, View iniciales, @Nullable File archivo) {
        if (!foto.isAttachedToWindow() && foto.getWindowToken() == null && foto.getParent() == null) return;
        if (archivo == null) {
            foto.setVisibility(View.GONE);
            iniciales.setVisibility(View.VISIBLE);
            return;
        }
        Glide.with(foto).load(archivo).circleCrop().into(foto);
        foto.setVisibility(View.VISIBLE);
        iniciales.setVisibility(View.GONE);
    }

    /** Toque en el avatar del Perfil: hoja con cámara, galería y, si hay foto, eliminar. */
    public static void instalar(Fragment f, View marco, ImageView foto, TextView iniciales) {
        Context ctx = f.requireContext();
        String clave = "foto_perfil_" + f.getClass().getName();
        androidx.activity.result.ActivityResultRegistry registro = f.requireActivity().getActivityResultRegistry();
        Uri[] destinoCamara = new Uri[1];

        ActivityResultLauncher<String> galeria = registro.register(clave + "_galeria", f,
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) procesar(f, marco, foto, iniciales, uri);
                });
        ActivityResultLauncher<Uri> camara = registro.register(clave + "_camara", f,
                new ActivityResultContracts.TakePicture(), ok -> {
                    if (ok && destinoCamara[0] != null) procesar(f, marco, foto, iniciales, destinoCamara[0]);
                });
        ActivityResultLauncher<String> permiso = registro.register(clave + "_permiso", f,
                new ActivityResultContracts.RequestPermission(), concedido -> {
                    if (concedido) abrirCamara(ctx, destinoCamara, camara);
                    else Avisos.mostrar(marco, ctx.getString(R.string.aut_permiso_camara_texto));
                });

        marco.setOnClickListener(v -> {
            boolean tiene = Sesion.fotoPerfil(ctx).enCache() != null;
            List<HojaOpciones.Opcion> opciones = new ArrayList<>();
            opciones.add(new HojaOpciones.Opcion(R.drawable.ic_camara, ctx.getString(R.string.perfil_tomar_foto)));
            opciones.add(new HojaOpciones.Opcion(R.drawable.ic_galeria, ctx.getString(R.string.perfil_elegir_galeria)));
            if (tiene) {
                opciones.add(new HojaOpciones.Opcion(R.drawable.ic_eliminar,
                        ctx.getString(R.string.perfil_eliminar_foto), true));
            }
            HojaOpciones.mostrar(ctx, ctx.getString(R.string.perfil_cambiar_foto), opciones, -1, i -> {
                if (i == 0) {
                    if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA)
                            == PackageManager.PERMISSION_GRANTED) {
                        abrirCamara(ctx, destinoCamara, camara);
                    } else {
                        permiso.launch(Manifest.permission.CAMERA);
                    }
                } else if (i == 1) {
                    galeria.launch("image/*");
                } else {
                    quitar(ctx, marco, foto, iniciales);
                }
            });
        });
    }

    private static void abrirCamara(Context ctx, Uri[] destino, ActivityResultLauncher<Uri> camara) {
        File archivo = new File(ctx.getExternalFilesDir("Pictures"), "foto_perfil.jpg");
        destino[0] = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", archivo);
        camara.launch(destino[0]);
    }

    private static void procesar(Fragment f, View marco, ImageView foto, TextView iniciales, Uri uri) {
        Context ctx = f.requireContext().getApplicationContext();
        Avisos.mostrar(marco, ctx.getString(R.string.aut_foto_revisando));
        VerificadorRostro.verificar(ctx, uri, error -> {
            if (error != 0) {
                Avisos.mostrar(marco, ctx.getString(error));
                return;
            }
            Avisos.mostrar(marco, ctx.getString(R.string.perfil_foto_subiendo));
            FONDO.execute(() -> {
                int mensaje;
                File nueva = null;
                try {
                    File reducida = reducir(ctx, uri);
                    nueva = Sesion.fotoPerfil(ctx).cambiar(reducida);
                    mensaje = R.string.perfil_foto_lista;
                } catch (Exception e) {
                    mensaje = R.string.perfil_foto_error;
                }
                File resultado = nueva;
                int texto = mensaje;
                marco.post(() -> {
                    if (resultado != null) aplicar(foto, iniciales, resultado);
                    Avisos.mostrar(marco, ctx.getString(texto));
                });
            });
        });
    }

    private static void quitar(Context ctx, View marco, ImageView foto, TextView iniciales) {
        FONDO.execute(() -> {
            boolean ok;
            try {
                Sesion.fotoPerfil(ctx).quitar();
                ok = true;
            } catch (Exception e) {
                ok = false;
            }
            boolean listo = ok;
            marco.post(() -> {
                if (listo) aplicar(foto, iniciales, null);
                Avisos.mostrar(marco, ctx.getString(listo ? R.string.perfil_foto_quitada : R.string.perfil_foto_error));
            });
        });
    }

    /** Recorta al centro en cuadrado, respeta la orientación de la cámara y deja 512 × 512 en JPEG 85. */
    private static File reducir(Context ctx, Uri uri) throws Exception {
        BitmapFactory.Options medida = new BitmapFactory.Options();
        medida.inJustDecodeBounds = true;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, medida);
        }
        int muestra = 1;
        while (Math.max(medida.outWidth, medida.outHeight) / muestra > LADO_MAXIMO_LECTURA) muestra *= 2;
        BitmapFactory.Options op = new BitmapFactory.Options();
        op.inSampleSize = muestra;
        Bitmap original;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            original = BitmapFactory.decodeStream(in, null, op);
        }
        if (original == null) throw new java.io.IOException("Imagen no válida");

        int grados = 0;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            if (in != null) {
                int o = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL);
                grados = o == ExifInterface.ORIENTATION_ROTATE_90 ? 90
                        : o == ExifInterface.ORIENTATION_ROTATE_180 ? 180
                        : o == ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0;
            }
        } catch (Exception ignorada) {
            // Sin datos de orientación se deja como viene
        }
        Matrix m = new Matrix();
        m.postRotate(grados);
        int lado = Math.min(original.getWidth(), original.getHeight());
        int x = (original.getWidth() - lado) / 2;
        int y = (original.getHeight() - lado) / 2;
        // Se recorta en el ancho/alto originales y después se gira: el cuadrado centrado no cambia
        Bitmap cuadrada = Bitmap.createBitmap(original, x, y, lado, lado, m, true);
        Bitmap final512 = Bitmap.createScaledBitmap(cuadrada, LADO, LADO, true);

        File salida = new File(ctx.getCacheDir(), "foto_para_subir.jpg");
        try (FileOutputStream out = new FileOutputStream(salida)) {
            final512.compress(Bitmap.CompressFormat.JPEG, 85, out);
        }
        return salida;
    }
}
