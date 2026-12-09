package com.conectatec.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.conectatec.data.SessionManager;
import com.conectatec.databinding.ActivitySplashBinding;
import com.conectatec.ui.auth.LoginActivity;
import com.conectatec.ui.common.Sesion;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// AUT-01: verifica la sesión guardada y abre el módulo del rol sin mostrar Login (UX-A2).
@AndroidEntryPoint
public class SplashActivity extends AppCompatActivity {

    // Tiempo mínimo en pantalla para que el logotipo no parpadee
    private static final int ESPERA_MINIMA_MS = 800;

    @Inject SessionManager sessionManager;

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        handler.postDelayed(this::decidirDestino, ESPERA_MINIMA_MS);
    }

    private void decidirDestino() {
        // TODO: llamar a AuthService.validarToken() y, si expiró, abrir Login con LoginActivity.EXTRA_SESION_EXPIRADA
        String jwt = sessionManager.getJwt();
        if (jwt != null && Sesion.abrirModulo(this, sessionManager.getRol())) return;

        startActivity(new Intent(this, LoginActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        binding = null;
    }
}
