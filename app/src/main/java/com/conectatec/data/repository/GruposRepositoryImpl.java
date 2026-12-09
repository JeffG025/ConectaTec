package com.conectatec.data.repository;

import com.conectatec.data.model.AlumnoPerfil;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Miembro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class GruposRepositoryImpl implements GruposRepository {

    private static final Miembro[][] MIEMBROS_POR_GRUPO = {
            {
                new Miembro(101, "Ana García",     "AG", "ana.garcia@tecnm.mx",     "L20010001"),
                new Miembro(102, "Luis Martínez",  "LM", "luis.martinez@tecnm.mx",  "L20010002"),
                new Miembro(103, "Sofía López",    "SL", "sofia.lopez@tecnm.mx",    "L20010003"),
                new Miembro(104, "Carlos Ramírez", "CR", "carlos.ramirez@tecnm.mx", "L20010004"),
                new Miembro(105, "María Torres",   "MT", "maria.torres@tecnm.mx",   "L20010005"),
                new Miembro(106, "Pedro Sánchez",  "PS", "pedro.sanchez@tecnm.mx",  "L20010006"),
            },
            {
                new Miembro(201, "Laura Mendoza",  "LM", "laura.mendoza@tecnm.mx",  "L20020001"),
                new Miembro(202, "Jorge Herrera",  "JH", "jorge.herrera@tecnm.mx",  "L20020002"),
                new Miembro(203, "Elena Castro",   "EC", "elena.castro@tecnm.mx",   "L20020003"),
                new Miembro(204, "Andrés Ruiz",    "AR", "andres.ruiz@tecnm.mx",    "L20020004"),
                new Miembro(205, "Valeria Díaz",   "VD", "valeria.diaz@tecnm.mx",   "L20020005"),
                new Miembro(206, "Roberto Vargas", "RV", "roberto.vargas@tecnm.mx", "L20020006"),
            },
            {
                new Miembro(301, "Daniela Flores", "DF", "daniela.flores@tecnm.mx", "L20030001"),
                new Miembro(302, "Miguel Ortega",  "MO", "miguel.ortega@tecnm.mx",  "L20030002"),
                new Miembro(303, "Paola Reyes",    "PR", "paola.reyes@tecnm.mx",    "L20030003"),
                new Miembro(304, "Iván Morales",   "IM", "ivan.morales@tecnm.mx",   "L20030004"),
                new Miembro(305, "Alejandra Gil",  "AG", "alejandra.gil@tecnm.mx",  "L20030005"),
                new Miembro(306, "Fernando Cruz",  "FC", "fernando.cruz@tecnm.mx",  "L20030006"),
            }
    };

    private static final String[] SEMESTRES = {
            "6° Semestre", "6° Semestre", "6° Semestre",
            "6° Semestre", "6° Semestre", "6° Semestre",
            "4° Semestre", "4° Semestre", "4° Semestre",
            "4° Semestre", "4° Semestre", "4° Semestre",
            "2° Semestre", "2° Semestre", "2° Semestre",
            "2° Semestre", "2° Semestre", "2° Semestre"
    };

    private static final String[] CARRERAS = {
            "Ing. en Sistemas Computacionales",
            "Ing. en Software",
            "Ing. en Tecnologías de la Información",
            "Ing. en Sistemas Computacionales",
            "Ing. en Software",
            "Ing. en Tecnologías de la Información"
    };

    private static final String[] FECHAS_INSCRIPCION = {
            "01/02/2026", "15/01/2026", "20/01/2026",
            "01/02/2026", "15/01/2026", "20/01/2026"
    };

    @Inject
    public GruposRepositoryImpl() {}

    @Override
    public List<Grupo> getGrupos() throws Exception {
        Thread.sleep(300);
        return grupos();
    }

    @Override
    public Grupo getGrupoDetalle(int grupoId) throws Exception {
        Thread.sleep(200);
        for (Grupo g : grupos()) {
            if (g.id == grupoId) return g;
        }
        throw new Exception("Grupo no encontrado");
    }

    @Override
    public List<Miembro> getMiembros(int grupoId) throws Exception {
        Thread.sleep(300);
        return miembrosDe(grupoId);
    }

    @Override
    public AlumnoPerfil getAlumnoPerfil(int alumnoId, String nombre, String iniciales,
                                         String correo, String matricula) throws Exception {
        Thread.sleep(200);
        String semestre       = SEMESTRES[alumnoId % SEMESTRES.length];
        String carrera        = CARRERAS[alumnoId % CARRERAS.length];
        String fechaInscrito  = FECHAS_INSCRIPCION[alumnoId % FECHAS_INSCRIPCION.length];
        // Entregas del alumno en las tareas de su grupo (los ids de miembro empiezan con el número de grupo)
        int total = 0, entregadas = 0, calificadas = 0;
        for (com.conectatec.data.model.Tarea t : TareasRepositoryImpl.todas()) {
            if (t.grupoId != alumnoId / 100) continue;
            total++;
            for (com.conectatec.data.model.Entrega e : TareasRepositoryImpl.entregasDe(t)) {
                if (e.alumnoId != alumnoId) continue;
                if (e.estado != com.conectatec.data.model.Entrega.ESTADO_SIN_ENTREGAR) entregadas++;
                if (e.estado == com.conectatec.data.model.Entrega.ESTADO_CALIFICADA) calificadas++;
            }
        }
        int pendientes = total - entregadas;
        return new AlumnoPerfil(alumnoId, nombre, iniciales, correo, matricula,
                semestre, carrera, fechaInscrito, total, entregadas, calificadas, pendientes);
    }
    // ── helpers ──────────────────────────────────────────────────────
    // El número de alumnos sale de la lista de miembros para que coincida en todas las pantallas
    private static List<Grupo> grupos() {
        List<Grupo> lista = new ArrayList<>();
        lista.add(grupo(1, "Programación Móvil 6A", "Programación Móvil", "01/02/2026", "TC-9X4P"));
        lista.add(grupo(2, "Bases de Datos 4B",     "Bases de Datos",     "15/01/2026", "TC-K3M2"));
        lista.add(grupo(3, "Cálculo Integral 2A",   "Cálculo Integral",   "20/01/2026", "TC-7Z8R"));
        return lista;
    }

    private static Grupo grupo(int id, String nombre, String materia, String fecha, String codigo) {
        Grupo g = new Grupo(id, nombre, materia, miembrosDe(id).size(), fecha, codigo, true);
        g.totalTareas = TareasRepositoryImpl.contarTareas(id);
        g.porCalificar = TareasRepositoryImpl.porCalificar(id);
        return g;
    }

    public static List<Miembro> miembrosDe(int grupoId) {
        if (grupoId < 1 || grupoId > MIEMBROS_POR_GRUPO.length) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(MIEMBROS_POR_GRUPO[grupoId - 1]));
    }

    public static List<Grupo> todos() {
        return grupos();
    }
}
