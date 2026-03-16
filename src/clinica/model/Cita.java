package clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 *
 * @author Antony Arias C4C746
 *
 * Relación entre paciente y médico con fecha y hora. Validaciones clave: 
 * -`idCita` no nulo ni vacío. 
 * - `medico` y `paciente` no nulos. 
 * - Fecha` en formato válido DD/MM/AAAA (se valida con java.time). 
 * - `hora` en formato H:MM, minutos en `00`, y hora entre 8 y 17 (incluida). 
 *- `estaActiva` se mantiene como booleano según simplicidad requerida. 
 * - `diagnostico` y `observaciones` son opcionales; si se proveen, se recortan.
 *
 * Implementa  Identificable para evidenciar uso de interfaces. El
 * identificador lógico de la cita es su idCita.
 *
 * Además, incluye un Builder encadenado para demostrar encadenamiento de
 * 
 */
public class Cita implements Identificable {

    private String idCita;
    private Medico medico;
    private Paciente paciente;
    private String Fecha;
    private String hora;
    // Estado de la cita: null=PENDIENTE, true=ATENDIDA, false=CANCELADA
    private Boolean estaActiva;
    private String diagnostico;
    private String observaciones;

    public Cita(String idCita, Medico medico, Paciente paciente, String Fecha, String hora, Boolean estaActiva, String diagnostico, String observaciones) {
        setIdCita(idCita);
        setMedico(medico);
        setPaciente(paciente);
        setFecha(Fecha);
        setHora(hora);
        setEstaActiva(estaActiva);
        setDiagnostico(diagnostico);
        setObservaciones(observaciones);
    }

    //setter==============================================
    public void setIdCita(String idCita) {
        if (idCita == null) {
            throw new NullPointerException("El ID de la cita no puede ser nulo");
        }
        idCita = idCita.trim();
        if (idCita.isEmpty()) {
            throw new java.util.InputMismatchException("El ID de la cita no puede estar vacío");
        }
        this.idCita = idCita;
    }

    public void setMedico(Medico medico) {
        if (medico == null) {
            throw new NullPointerException("El médico de la cita no puede ser nulo");
        }
        this.medico = medico;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new NullPointerException("El paciente de la cita no puede ser nulo");
        }
        this.paciente = paciente;
    }

    public void setFecha(String Fecha) {
        if (Fecha == null) {
            throw new NullPointerException("La fecha de la cita no puede ser nula");
        }
        Fecha = Fecha.trim();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        try {
            LocalDate.parse(Fecha, fmt);
        } catch (DateTimeParseException ex) {
            throw new java.util.InputMismatchException("La fecha debe tener formato válido DD/MM/AAAA");
        }
        this.Fecha = Fecha;
    }

    public void setHora(String hora) {
        if (hora == null) {
            throw new NullPointerException("La hora de la cita no puede ser nula");
        }
        hora = hora.trim();
        DateTimeFormatter tfmt = DateTimeFormatter.ofPattern("H:mm");
        LocalTime t;
        try {
            t = LocalTime.parse(hora, tfmt);
        } catch (DateTimeParseException ex) {
            throw new java.util.InputMismatchException("La hora debe tener formato H:MM (ej. 8:00)");
        }
        if (t.getMinute() != 0 || t.getHour() < 8 || t.getHour() > 17) {
            throw new java.util.InputMismatchException("Fuera de horario laboral");
        }
        this.hora = hora;
    }

    public void setEstaActiva(Boolean estaActiva) {
        // Permitir null (Pendiente), true (Atendida), false (Cancelada)
        this.estaActiva = estaActiva;
    }

    // sin exceociones, puede ser null, y de hecho por defecto lo son
    public void setDiagnostico(String diagnostico) {
        if (diagnostico != null) {
            diagnostico = diagnostico.trim();
        }
        this.diagnostico = diagnostico;
    }

    public void setObservaciones(String observaciones) {
        if (observaciones != null) {
            observaciones = observaciones.trim();
        }
        this.observaciones = observaciones;
    }

    //getters===================================================
    public String getIdCita() {
        return idCita;
    }

    public Medico getMedico() {
        return medico;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public String getFecha() {
        return Fecha;
    }

    public String getHora() {
        return hora;
    }

    public Boolean getEstaActiva() {
        return estaActiva;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    @Override
    public String getIdentificador() {
        return idCita;
    }

    // ===== Builder encadenado =====
    /**
     * Patrón Builder para construir con encadenamiento de métodos.
     * Es aditivo y no sustituye los constructores existentes; se puede usar
     * cuando convenga (por ejemplo, en pruebas).
     */
    public static class Builder {

        private String idCita;
        private Medico medico;
        private Paciente paciente;
        private String fecha;
        private String hora;
        private Boolean estaActiva;
        private String diagnostico;
        private String observaciones;

        public Builder id(String id) {
            this.idCita = id;
            return this;
        }

        public Builder medico(Medico m) {
            this.medico = m;
            return this;
        }

        public Builder paciente(Paciente p) {
            this.paciente = p;
            return this;
        }

        public Builder fecha(String f) {
            this.fecha = f;
            return this;
        }

        public Builder hora(String h) {
            this.hora = h;
            return this;
        }

        public Builder estado(Boolean e) {
            this.estaActiva = e;
            return this;
        }

        public Builder diagnostico(String d) {
            this.diagnostico = d;
            return this;
        }

        public Builder observaciones(String o) {
            this.observaciones = o;
            return this;
        }

        public Cita build() {
            return new Cita(idCita, medico, paciente, fecha, hora, estaActiva, diagnostico, observaciones);
        }
    }

}
