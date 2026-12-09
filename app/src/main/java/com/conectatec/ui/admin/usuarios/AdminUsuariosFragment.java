package com.conectatec.ui.admin.usuarios;

import com.conectatec.ui.common.componentes.Esqueleto;
import com.conectatec.ui.admin.AdminDatos;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminUsuariosBinding;
import com.conectatec.databinding.ItemPersonaBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Usuario;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Buscador;
import com.conectatec.ui.common.componentes.ChipsFiltro;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-02 Usuarios y ADM-03 Pendientes: lista con buscador, filtro por rol y aprobación desde la lista.
@AndroidEntryPoint
public class AdminUsuariosFragment extends Fragment {

    public static final String ARG_PESTANA = "pestana";
    public static final int PESTANA_TODOS = 0;
    public static final int PESTANA_PENDIENTES = 1;

    // Chips en el orden del documento: Todos · Pendiente · Docente · Estudiante · Admin
    private static final String[] ROL_DE_CHIP = {null, "PENDIENTE", "DOCENTE", "ESTUDIANTE", "ADMIN"};

    private FragmentAdminUsuariosBinding binding;
    private AdaptadorSimple<Usuario, ItemPersonaBinding> adaptador;
    private int pestana = PESTANA_TODOS;
    private int chip = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUsuariosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) pestana = getArguments().getInt(ARG_PESTANA, PESTANA_TODOS);

        Encabezado.principal(binding.encabezado, getString(R.string.nav_usuarios), null);
        Margenes.sobreNavegacion(binding.scrollUsuarios);
        Buscador.configurar(binding.buscador, R.string.buscar_usuarios, texto -> mostrar());
        ChipsFiltro.llenar(binding.chipsRol.grupoChips, new String[]{
                getString(R.string.adm_filtro_todos), getString(R.string.rol_pendiente),
                getString(R.string.rol_docente), getString(R.string.rol_estudiante),
                getString(R.string.rol_admin)}, 0, i -> {
            chip = i;
            mostrar();
        });

        binding.pestanas.addTab(binding.pestanas.newTab().setText(R.string.adm_pestana_todos));
        binding.pestanas.addTab(binding.pestanas.newTab());
        TabLayout.Tab inicial = binding.pestanas.getTabAt(pestana);
        if (inicial != null) inicial.select();
        binding.pestanas.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                pestana = tab.getPosition();
                mostrar();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        adaptador = new AdaptadorSimple<>(ItemPersonaBinding::inflate, this::enlazar);
        binding.listaUsuarios.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaUsuarios.setAdapter(adaptador);
        if (AdminDatos.cargado) mostrar();
        if (!AdminDatos.cargado) Esqueleto.mostrar(binding.listaUsuarios, adaptador);
        AdminDatos.refrescar(this, () -> {
            Esqueleto.ocultar(binding.listaUsuarios, adaptador);
            mostrar();
        });
    }

    private void enlazar(ItemPersonaBinding b, Usuario u, int pos, int total) {
        Avatar.aplicar(b.tvAvatar, u.nombre, u.id);
        b.tvNombre.setText(u.nombre);
        b.divisor.setVisibility(pos == total - 1 ? View.GONE : View.VISIBLE);
        b.getRoot().setAlpha(u.activo ? 1f : 0.6f);
        b.filaPersona.setOnClickListener(v -> abrirDetalle(u));

        boolean pendientes = pestana == PESTANA_PENDIENTES;
        b.tvDetalle.setText(pendientes ? getString(R.string.adm_registrado_el, u.registroTexto) : u.correo);
        b.chipRol.setVisibility(pendientes ? View.GONE : View.VISIBLE);
        b.btnTexto.setVisibility(pendientes ? View.VISIBLE : View.GONE);
        if (pendientes) {
            b.btnTexto.setText(R.string.adm_asignar_rol);
            b.btnTexto.setOnClickListener(v -> AsignarRolBottomSheet.mostrar(requireContext(), u, rol -> {
                com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.cambiarRol(requireContext(), u.id, rol), () -> {
                    u.rol = rol;
                    Avisos.mostrar(binding.getRoot(), getString(R.string.adm_rol_cambiado,
                            AsignarRolBottomSheet.nombreRol(requireContext(), rol)));
                    mostrar();
                });
            }));
        } else {
            EstilosChip.rol(b.chipRol, u.rol);
        }
    }

    // Aplica pestaña, búsqueda y chip; muestra el estado vacío que corresponda (UX-A6)
    private void mostrar() {
        if (binding == null) return;
        int nPendientes = DatosPruebaAdmin.contarRol("PENDIENTE");
        Encabezado.subtitulo(binding.encabezado,
                getString(R.string.adm_usuarios_resumen, DatosPruebaAdmin.USUARIOS.size(), nPendientes));
        TabLayout.Tab tabPendientes = binding.pestanas.getTabAt(PESTANA_PENDIENTES);
        if (tabPendientes != null) tabPendientes.setText(getString(R.string.adm_pestana_pendientes_n, nPendientes));

        boolean pendientes = pestana == PESTANA_PENDIENTES;
        binding.chipsRol.getRoot().setVisibility(pendientes ? View.GONE : View.VISIBLE);

        String texto = Buscador.texto(binding.buscador).toLowerCase(Locale.ROOT);
        List<Usuario> lista = new ArrayList<>();
        for (Usuario u : pendientes ? DatosPruebaAdmin.pendientes() : DatosPruebaAdmin.USUARIOS) {
            if (!pendientes && ROL_DE_CHIP[chip] != null && !u.rol.equals(ROL_DE_CHIP[chip])) continue;
            if (!texto.isEmpty() && !u.nombre.toLowerCase(Locale.ROOT).contains(texto)
                    && !u.correo.toLowerCase(Locale.ROOT).contains(texto)) continue;
            lista.add(u);
        }
        adaptador.setDatos(lista);

        boolean vacia = lista.isEmpty();
        binding.tarjetaLista.setVisibility(vacia ? View.GONE : View.VISIBLE);
        binding.tvNotaPendientes.setVisibility(pendientes && !vacia ? View.VISIBLE : View.GONE);
        if (!vacia) {
            EstadoVacio.ocultar(binding.estadoVacio);
        } else if (!texto.isEmpty()) {
            EstadoVacio.sinResultados(binding.estadoVacio, Buscador.texto(binding.buscador));
        } else if (pendientes) {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_pendientes,
                    getString(R.string.vacio_pendientes), getString(R.string.vacio_pendientes_detalle), null, null);
        } else {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_usuarios, getString(R.string.vacio_usuarios),
                    null, getString(R.string.accion_quitar_filtros), v -> {
                        binding.buscador.etBuscar.setText("");
                        ChipsFiltro.seleccionar(binding.chipsRol.grupoChips, 0);
                    });
        }
    }

    private void abrirDetalle(Usuario u) {
        Bundle args = new Bundle();
        args.putInt("usuarioId", u.id);
        Navigation.findNavController(requireView()).navigate(R.id.action_usuarios_to_detalle, args);
    }

    @Override
    public void onResume() {
        super.onResume();
        mostrar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
