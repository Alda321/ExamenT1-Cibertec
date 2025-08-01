package org.example;

import org.example.entiity.HibernateUtil;
import org.example.service.ReporteService;

import jakarta.persistence.EntityManager;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EntityManager em = null;
        Scanner scanner = new Scanner(System.in);
        ReporteService reporteService = new ReporteService();

        try {


            em = HibernateUtil.getEntityManager();
            System.out.println(" Conexión a la base de datos establecida con éxito.");

            int opcion;
            do {
                System.out.println("\n---- MENÚ DE REPORTES ----");
                System.out.println("1. Cursos con total de inscripciones y promedio de créditos (JOIN + agregación)");
                System.out.println("2. Estudiantes inscritos en más de 2 cursos (Subconsulta)");
                System.out.println("3. Buscar inscripciones por filtros");
                System.out.println("4. Profesores con carga académica total");
                System.out.println("5. Agregar datos manualmente");
                System.out.println("0. Salir");
                System.out.print("Ingrese una opción: ");
                opcion = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (opcion) {
                    case 1:
                    reporteService.reporteCursosConInscripciones(em);
                        break;
                    case 2:
                        reporteService.reporteEstudiantesConMasDeDosCursos(em);
                        break;
                    case 3:
                        System.out.print("Fecha inicio (yyyy-MM-dd): ");
                        String inicio = scanner.nextLine();
                        System.out.print("Fecha fin (yyyy-MM-dd): ");
                        String fin = scanner.nextLine();
                        System.out.print("Estado (opcional): ");
                        String estado = scanner.nextLine();
                        System.out.print("Nombre estudiante (opcional): ");
                        String estudiante = scanner.nextLine();
                        System.out.print("Código curso (opcional): ");
                        String codigo = scanner.nextLine();
                        reporteService.reporteInscripcionesPorFiltros(em, inicio, fin, estado, estudiante, codigo);
                        break;
                    case 4:
                        reporteService.reporteCargaAcademicaProfesores(em);
                        break;
                    case 5:
                        reporteService.agregarDatosManualmente(em, scanner);
                        break;
                    case 0:
                        System.out.println("Saliendo del la App...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }

            } while (opcion != 0);

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) em.close();
            HibernateUtil.shutdown();
            System.out.println(" Sesión y conexión cerradas correctamente.");
        }
    }
}
