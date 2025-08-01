package org.example.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.example.entiity.Curso;
import org.example.entiity.Estudiante;
import org.example.entiity.Inscripcion;
import org.example.entiity.Profesor;


import javax.validation.constraints.Email;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ReporteService {

    //A: Cursos con total de inscripciones y promedio de créditos
    public void reporteCursosConInscripciones(EntityManager em) {
        System.out.println("\n📚 Reporte 1: Cursos con total de inscripciones y promedio de créditos");

        String jpql = """
            SELECT c.nombre, COUNT(i.id), AVG(c.creditos)
            FROM Curso c
            JOIN c.inscripciones i
            GROUP BY c.nombre
        """;

        List<Object[]> resultados = em.createQuery(jpql, Object[].class).getResultList();

        for (Object[] fila : resultados) {
            System.out.println("Curso: " + fila[0]
                    + " | Total inscripciones: " + fila[1]
                    + " | Promedio créditos: " + fila[2]);
        }
    }

    //B: Estudiantes inscritos en más de 2 cursos (Subconsulta)
    public void reporteEstudiantesConMasDeDosCursos(EntityManager em) {
        String hql = """
        SELECT e.nombre, e.email, COUNT(i.id)
        FROM Estudiante e
        JOIN e.inscripciones i
        GROUP BY e.id, e.nombre, e.email
        HAVING COUNT(i.id) > 2
    """;

        List<Object[]> resultados = em.createQuery(hql, Object[].class).getResultList();

        if (resultados.isEmpty()) {
            System.out.println("⚠️ No hay estudiantes inscritos en más de 2 cursos.");
        } else {
            for (Object[] fila : resultados) {
                String nombre = (String) fila[0];
                String email = (String) fila[1];
                Long cantidad = (Long) fila[2];
                System.out.println("👤 " + nombre + " | 📧 " + email + " | Cursos inscritos: " + cantidad);
            }
        }
    }



    //C: Inscripciones por filtros (fecha, estado, estudiante, código curso)
    public void reporteInscripcionesPorFiltros(EntityManager em, String fechaInicio, String fechaFin, String estado, String nombreEstudiante, String codigoCurso) {
        System.out.println("\n📝 Reporte 3: Inscripciones por filtros");

        StringBuilder jpql = new StringBuilder("""
        SELECT i
        FROM Inscripcion i
        WHERE i.fechaInscripcion BETWEEN :inicio AND :fin
    """);

        if (estado != null && !estado.isBlank()) {
            jpql.append(" AND i.estado = :estado");
        }
        if (nombreEstudiante != null && !nombreEstudiante.isBlank()) {
            jpql.append(" AND LOWER(i.estudiante.nombre) LIKE :nombre");
        }
        if (codigoCurso != null && !codigoCurso.isBlank()) {
            jpql.append(" AND i.curso.codigo = :codigo");
        }

        Query query = em.createQuery(jpql.toString());

        query.setParameter("inicio", java.time.LocalDate.parse(fechaInicio));
        query.setParameter("fin", java.time.LocalDate.parse(fechaFin));

        if (estado != null && !estado.isBlank()) {
            query.setParameter("estado", Inscripcion.EstadoInscripcion.valueOf(estado));
        }
        if (nombreEstudiante != null && !nombreEstudiante.isBlank()) {
            query.setParameter("nombre", "%" + nombreEstudiante.toLowerCase() + "%");
        }
        if (codigoCurso != null && !codigoCurso.isBlank()) {
            query.setParameter("codigo", codigoCurso);
        }

        List<?> resultados = query.getResultList();

        if (resultados.isEmpty()) {
            System.out.println("⚠️ No se encontraron inscripciones con los filtros proporcionados.");
        } else {
            for (Object obj : resultados) {
                System.out.println(obj);
            }
        }
    }

    //D: Profesores con carga académica total
    public void reporteCargaAcademicaProfesores(EntityManager em) {
        System.out.println("\n👨‍🏫 Reporte 4: Profesores con carga académica total (suma créditos)");

        String jpql = """
            SELECT p.nombre, SUM(c.creditos)
            FROM Profesor p
            JOIN p.cursos c
            GROUP BY p.nombre
        """;

        List<Object[]> resultados = em.createQuery(jpql, Object[].class).getResultList();

        for (Object[] fila : resultados) {
            System.out.println("Profesor: " + fila[0] + " | Total créditos: " + fila[1]);
        }
    }

    // PRUEBA: Agregar datos manualmente
    public void agregarDatosManualmente(EntityManager em, Scanner scanner) {
        em.getTransaction().begin();
        try {
            System.out.println("¿Qué desea agregar?");
            System.out.println("1. Curso");
            System.out.println("2. Profesor");
            System.out.println("3. Estudiante");
            System.out.print("Opción: ");
            int tipo = scanner.nextInt();
            scanner.nextLine(); // limpiar buffer

            switch (tipo) {
                case 1 -> {
                    System.out.print("Código del curso: ");
                    String codigo = scanner.nextLine();
                    System.out.print("Nombre del curso: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Créditos: ");
                    int creditos = scanner.nextInt();
                    scanner.nextLine();

                    Curso curso = new Curso();
                    curso.setCodigo(codigo);
                    curso.setNombre(nombre);
                    curso.setCreditos(creditos);

                    em.persist(curso);
                    System.out.println(" Curso agregado correctamente.");
                }

                case 2 -> {
                    System.out.print("Nombre del profesor: ");
                    String nombre = scanner.nextLine();

                    System.out.print("Especialidad del profesor: ");
                    String especialidad = scanner.nextLine();

                    // Mostrar cursos disponibles
                    System.out.println("Cursos disponibles:");
                    List<Curso> listaCursos = em.createQuery("SELECT c FROM Curso c", Curso.class).getResultList();
                    for (Curso c : listaCursos) {
                        System.out.println(c.getId() + ": " + c.getNombre());
                    }

                    System.out.print("Ingresa los IDs de los cursos separados por coma (ej: 1,2,3): ");
                    String ids = scanner.nextLine();
                    String[] idArray = ids.split(",");

                    List<Curso> cursosSeleccionados = new ArrayList<>();
                    for (String idStr : idArray) {
                        try {
                            int idCurso = Integer.parseInt(idStr.trim());
                            Curso curso = em.find(Curso.class, idCurso);
                            if (curso != null) {
                                cursosSeleccionados.add(curso);
                            } else {
                                System.out.println("⚠ Curso con ID " + idCurso + " no encontrado.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println(" ID inválido: " + idStr);
                        }
                    }

                    Profesor profesor = new Profesor();
                    profesor.setNombre(nombre);
                    profesor.setEspecialidad(especialidad);
                    profesor.setCursos(cursosSeleccionados);

                    em.persist(profesor);
                    System.out.println(" Profesor registrado correctamente.");
                }


                case 3 -> {
                    System.out.print("Nombre del estudiante: ");
                    String nombre = scanner.nextLine();

                    System.out.println("Ingrese Correo: ");
                    String Correo = scanner.nextLine();

                    System.out.println("Ingrese Matricula: ");
                    String Matriculas = scanner.nextLine();

                    Estudiante estudiante = new Estudiante();
                    estudiante.setNombre(nombre);
                    estudiante.setEmail(Correo);
                    estudiante.setMatricula(Matriculas);

                    em.persist(estudiante);
                    System.out.println(" Estudiante agregado correctamente.");
                }

                default -> System.out.println(" Opción inválida.");
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            em.getTransaction().rollback();
            System.err.println("❌ Error al agregar datos: " + e.getMessage());
        }
    }
}
