package org.example.entiity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "inscripcion")
public class Inscripcion {

    public enum EstadoInscripcion {
        PENDIENTE,
        CONFIRMADA,
        CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @ManyToOne
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    @Column(name = "fechaInscripcion", nullable = false)
    private LocalDate fechaInscripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoInscripcion estado;

    // === GETTERS ===
    public int getId() {
        return id;
    }

    public Curso getCurso() {
        return curso;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    // === SETTERS ===
    public void setId(int id) {
        this.id = id;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public void setEstado(EstadoInscripcion estado) {
        this.estado = estado;
    }

    // === TO STRING (para mostrar bien el reporte) ===
    @Override
    public String toString() {
        return "Inscripcion{" +
                "id=" + id +
                ", curso=" + (curso != null ? curso.getNombre() : "null") +
                ", estudiante=" + (estudiante != null ? estudiante.getNombre() : "null") +
                ", fechaInscripcion=" + fechaInscripcion +
                ", estado=" + estado +
                '}';
    }
}
