package com.conectatec.ui.docente;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.fragment.NavHostFragment;

import com.conectatec.R;
import com.conectatec.databinding.ActivityMainDocenteBinding;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;
import com.conectatec.ui.common.componentes.NavegacionInferior.Pestana;

import dagger.hilt.android.AndroidEntryPoint;

// Contenedor del rol Docente con su barra de navegación (UX-A1).
// TODO: quitar el intent-filter del manifest cuando el login enrute por rol.
@AndroidEntryPoint
public class MainDocenteActivity extends AppCompatActivity {

    @javax.inject.Inject com.conectatec.data.repository.ChatRepository chatRepository;

    private static final int INDICE_CHAT = 3;

    private ActivityMainDocenteBinding binding;
    private NavegacionInferior navegacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainDocenteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        com.conectatec.ui.common.notificaciones.Notificaciones.activar(this);
        Margenes.contenedorPantallas(binding.navHostDocente);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostDocente);
        if (navHost == null) return;

        navegacion = NavegacionInferior.configurar(binding.navInferior, navHost.getNavController(), new Pestana[]{
                new Pestana(R.id.docenteDashboardFragment, R.drawable.ic_home, R.string.nav_inicio,
                        R.id.docentePorCalificarFragment),
                new Pestana(R.id.docenteGruposFragment, R.drawable.ic_school, R.string.nav_grupos,
                        R.id.docenteCrearGrupoFragment, R.id.docenteGrupoDetalleFragment,
                        R.id.docenteQrGrupoFragment, R.id.docenteMiembrosGrupoFragment,
                        R.id.docenteAlumnoPerfilFragment),
                new Pestana(R.id.docenteTareasFragment, R.drawable.ic_clipboard, R.string.nav_tareas,
                        R.id.docenteBloquesFragment, R.id.docenteCrearBloqueFragment,
                        R.id.docenteTareasBloqueFragment, R.id.docenteCrearTareaFragment,
                        R.id.docenteEntregasFragment, R.id.docenteCalificarEntregaFragment),
                new Pestana(R.id.docenteChatFragment, R.drawable.ic_chat, R.string.nav_chat,
                        R.id.docenteConversacionFragment),
                new Pestana(R.id.docentePerfilFragment, R.drawable.ic_perfil, R.string.nav_perfil,
                        R.id.ajustesFragment)
        }, R.id.docenteConversacionFragment);

    }

    @Override
    protected void onResume() {
        super.onResume();
        // Punto en la pestaña Chat si hay mensajes sin leer
        new Thread(() -> {
            try {
                boolean hay = chatRepository.noLeidos() > 0;
                runOnUiThread(() -> {
                    if (navegacion != null) navegacion.mostrarPunto(INDICE_CHAT, hay);
                });
            } catch (Exception ignorada) {
                // Sin conexión: se deja el estado anterior
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
