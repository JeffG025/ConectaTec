package com.conectatec.ui.common.componentes;

import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.TextView;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.bumptech.glide.signature.ObjectKey;
import com.conectatec.BuildConfig;
import com.conectatec.R;
import com.conectatec.ui.common.Sesion;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import java.util.Locale;

// Avatar sin foto: iniciales en blanco sobre círculo primario, texto al 40 % del diámetro (UX-C2).
public final class Avatar {

    private Avatar() {}

    // Nombre y primer apellido: "Luis Miguel Ramírez" → LR, "Ian Jeffrey González Rosas" → IG
    public static String iniciales(String nombre) {
        if (nombre == null) return "";
        // Los títulos como «Prof.» o «Ing.» no cuentan como nombre
        String[] partes = nombre.trim().replaceAll("^(\\p{L}+\\.\\s+)+", "").split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return "";
        String primera = partes[0].substring(0, 1);
        if (partes.length == 1) return primera.toUpperCase(Locale.ROOT);
        int apellido = partes.length >= 4 ? partes.length - 2 : partes.length - 1;
        return (primera + partes[apellido].charAt(0)).toUpperCase(Locale.ROOT);
    }

    public static void aplicar(TextView avatar, String nombre) {
        avatar.setText(iniciales(nombre));
        avatar.setContentDescription(avatar.getContext().getString(R.string.cd_foto_de, nombre));
        ViewGroup.LayoutParams lp = avatar.getLayoutParams();
        if (lp != null && lp.width > 0) {
            avatar.setTextSize(TypedValue.COMPLEX_UNIT_PX, lp.width * 0.4f);
        }
    }

    private static final long VIGENCIA_MS = 5 * 60 * 1000L;
    // Usuarios que no tienen foto (o no se puede ver), para no preguntar de nuevo en cada fila
    private static final Map<Integer, Long> SIN_FOTO = new ConcurrentHashMap<>();

    /** Iniciales y, si el usuario tiene foto y se puede ver, la foto sobre el mismo círculo. */
    public static void aplicar(TextView avatar, String nombre, int usuarioId) {
        Object original = avatar.getTag(R.id.tag_avatar_fondo);
        if (original == null) {
            original = avatar.getBackground();
            avatar.setTag(R.id.tag_avatar_fondo, original);
        }
        avatar.setBackground((Drawable) original);
        aplicar(avatar, nombre);
        avatar.setTag(R.id.tag_avatar_usuario, usuarioId);
        Long marca = SIN_FOTO.get(usuarioId);
        if (usuarioId <= 0 || (marca != null && System.currentTimeMillis() - marca < VIGENCIA_MS)) return;

        Context app = avatar.getContext().getApplicationContext();
        String jwt = Sesion.manager(app).getJwt();
        if (jwt == null) return;
        GlideUrl url = new GlideUrl(BuildConfig.BASE_URL + "api/archivos/foto-perfil/" + usuarioId,
                new LazyHeaders.Builder().addHeader("Authorization", "Bearer " + jwt).build());
        int lado = Math.max(avatar.getLayoutParams() != null ? avatar.getLayoutParams().width : 0, 120);
        Glide.with(app).load(url).signature(new ObjectKey(System.currentTimeMillis() / VIGENCIA_MS))
                .circleCrop().into(new CustomTarget<Drawable>(lado, lado) {
                    @Override public void onResourceReady(@NonNull Drawable foto, @Nullable Transition<? super Drawable> t) {
                        Object actual = avatar.getTag(R.id.tag_avatar_usuario);
                        if (actual instanceof Integer && (Integer) actual == usuarioId) {
                            avatar.setBackground(foto);
                            avatar.setText("");
                        }
                    }
                    @Override public void onLoadCleared(@Nullable Drawable placeholder) { }
                    @Override public void onLoadFailed(@Nullable Drawable error) {
                        SIN_FOTO.put(usuarioId, System.currentTimeMillis());
                    }
                });
    }

    /** Al cambiar de cuenta o de foto se olvida lo que se sabía de los demás. */
    public static void olvidarFotos() {
        SIN_FOTO.clear();
    }
}
