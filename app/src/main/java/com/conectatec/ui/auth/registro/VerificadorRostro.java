package com.conectatec.ui.auth.registro;

import android.content.Context;
import android.graphics.Rect;
import android.net.Uri;

import androidx.annotation.StringRes;

import com.conectatec.R;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.List;

/**
 * Comprueba en el teléfono (ML Kit, sin internet ni costo) que la foto tenga un solo rostro,
 * de frente, con tamaño suficiente y ojos abiertos. La foto no sale del dispositivo.
 */
public final class VerificadorRostro {

    public interface Resultado {
        /** 0 si la foto sirve; si no, el texto con el motivo del rechazo. */
        void alTerminar(@StringRes int error);
    }

    private static final float PROPORCION_MINIMA = 0.20f;
    private static final float ANGULO_MAXIMO = 25f;
    private static final float OJO_CERRADO = 0.25f;

    private VerificadorRostro() {}

    public static void verificar(Context ctx, Uri uri, Resultado resultado) {
        InputImage imagen;
        try {
            imagen = InputImage.fromFilePath(ctx, uri);
        } catch (Exception e) {
            resultado.alTerminar(R.string.aut_foto_error);
            return;
        }
        FaceDetector detector = FaceDetection.getClient(new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build());
        detector.process(imagen)
                .addOnSuccessListener(rostros -> {
                    detector.close();
                    resultado.alTerminar(evaluar(rostros, imagen.getWidth(), imagen.getHeight()));
                })
                .addOnFailureListener(e -> {
                    detector.close();
                    resultado.alTerminar(R.string.aut_foto_error);
                });
    }

    @StringRes
    private static int evaluar(List<Face> rostros, int ancho, int alto) {
        if (rostros.isEmpty()) return R.string.aut_foto_sin_rostro;
        if (rostros.size() > 1) return R.string.aut_foto_varios;
        Face cara = rostros.get(0);
        Rect caja = cara.getBoundingBox();
        if (caja.width() < ancho * PROPORCION_MINIMA && caja.height() < alto * PROPORCION_MINIMA) {
            return R.string.aut_foto_lejos;
        }
        if (Math.abs(cara.getHeadEulerAngleY()) > ANGULO_MAXIMO || Math.abs(cara.getHeadEulerAngleZ()) > ANGULO_MAXIMO) {
            return R.string.aut_foto_ladeada;
        }
        Float izq = cara.getLeftEyeOpenProbability();
        Float der = cara.getRightEyeOpenProbability();
        if (izq != null && der != null && izq < OJO_CERRADO && der < OJO_CERRADO) return R.string.aut_foto_ojos;
        return 0;
    }
}
