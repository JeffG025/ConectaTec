package com.conectatec.ui.admin.perfil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.conectatec.R;
import com.conectatec.data.SessionManager;
import com.conectatec.databinding.FragmentAdminPerfilBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.PerfilComun;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-12 Perfil del Administrativo: Tema, Reducir animaciones y Cerrar sesión (UX-E1).
@AndroidEntryPoint
public class AdminPerfilFragment extends Fragment {

    private FragmentAdminPerfilBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.principal(binding.encabezado, getString(R.string.nav_perfil), null);
        Margenes.sobreNavegacion(binding.scrollPerfil);

        // TODO: llamar a UsuariosService.miPerfil() para el nombre, el correo y la foto
        SessionManager sesion = Sesion.manager(requireContext());
        String nombre = sesion.getNombre() == null ? "Luis Miguel Ramírez" : sesion.getNombre();
        String correo = sesion.getCorreo() == null ? "luis.ramirez@tecnm.mx" : sesion.getCorreo();
        PerfilComun.configurar(this, binding.perfil, nombre, correo, "ADMIN", null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
