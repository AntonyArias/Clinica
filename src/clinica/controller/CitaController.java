package clinica.controller;

import clinica.data.CitaRepository;
import clinica.model.Cita;
import clinica.model.Medico;
import clinica.model.Paciente;
import clinica.util.DateTimeUtil;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Antony Arias C4C746
 *
 */
public class CitaController { //controlador de cita, contendra logica de validaciones y evitará duplicidad entre horarios

    private final List<Cita> citas = new ArrayList<>();
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("H:mm");
    private final CitaRepository repository = new CitaRepository();
    private final MedicoController medicoController;
    private final PacienteController pacienteController;

    public CitaController() {
        this(null, null);
    }

    public CitaController(MedicoController medicoController, PacienteController pacienteController) {
        this.medicoController = medicoController;
        this.pacienteController = pacienteController;
        // Cargar desde TSV si se proporcionan resolutores
        if (medicoController != null && pacienteController != null) {
            try {
                citas.addAll(repository.loadAll(
                        codigo -> medicoController.buscarPorCodigo(codigo),
                        cedula -> pacienteController.buscarPorCedula(cedula)
                ));
            } catch (IOException ignored) {
            }
        }
    }

    // Crear cita con validaciones de duplicidad (medico/paciente en misma fecha y hora)
    public Cita crearCita(Medico medico, Paciente paciente, String fecha, String hora) {
        if (medico == null || paciente == null) {
            throw new NullPointerException("Médico y paciente no pueden ser nulos");
        }

        // Validaciones con parseo estricto para evitar fechas inexistentes
        LocalDate f = DateTimeUtil.parseFecha(fecha);
        LocalTime t = DateTimeUtil.parseHora(hora);

        // No permitir agendar citas en fechas pasadas
        //no me quería complicar haciendo tambien la validación de la hora
        if (f.isBefore(DateTimeUtil.hoy())) {
            throw new IllegalArgumentException("No se puede angendar una cita en una fecha pasada");
        }

        // Validar que no sea domingo
        if (DateTimeUtil.esDomingo(f)) {
            throw new IllegalArgumentException("No se puede agendar cita un domingo");
        }

        // Evitar duplicidad (mismo médico en esa fecha y hora)
        if (existeCitaDeMedicoEn(medico, f, t)) {
            throw new IllegalStateException("El médico ya tiene una cita en esa fecha y hora");
        }
        // Evitar duplicidad (mismo paciente en esa fecha y hora)
        if (existeCitaDePacienteEn(paciente, f, t)) {
            throw new IllegalStateException("El paciente ya tiene una cita en esa fecha y hora");
        }

        String id = generarIdCita(f, t);
        // Estado por defecto: null (Pendiente)
        Cita nueva = new Cita(id, medico, paciente, fecha, hora, null, null, null);
        citas.add(nueva);
        // Agregar al historial del expediente del paciente para consultas en la vista
        try {
            if (paciente.getExpediente() != null && paciente.getExpediente().getHistorial() != null) {
                paciente.getExpediente().getHistorial().add(nueva);
            }
        } catch (Exception ignored) {
        }
        persist();
        return nueva;
    }

    // Modificar cita (cambiar fecha/hora/estado/diagnóstico/observaciones)
    public void modificarCita(String idCita, String nuevaFecha, String nuevaHora, Boolean nuevaActiva, String diagnostico, String observaciones) {
        Cita c = buscarPorId(idCita);
        if (c == null) {
            throw new IllegalStateException("No existe una cita con ese ID");
        }
        // Si la cita está cancelada, no se permite ninguna modificación ni reactivación
        if (c.getEstaActiva() != null && !c.getEstaActiva()) {
            throw new IllegalStateException("La cita está cancelada y no se puede editar ni reactivar");
        }
        // Si cambia fecha/hora, verificar duplicidades
        if (nuevaFecha != null || nuevaHora != null) {
            String fStr = (nuevaFecha != null) ? nuevaFecha : c.getFecha();
            String hStr = (nuevaHora != null) ? nuevaHora : c.getHora();
            LocalDate f = DateTimeUtil.parseFecha(fStr);
            LocalTime t = DateTimeUtil.parseHora(hStr);

            // Validar que no sea domingo
            if (DateTimeUtil.esDomingo(f)) {
                throw new IllegalArgumentException("No se puede agendar cita un domingo");
            }

            // Validar contra otras citas del mismo médico y paciente
            for (Cita otra : citas) {
                if (otra == c) {
                    continue;
                }
                boolean mismoMedico = otra.getMedico().getCodigoMedico().equals(c.getMedico().getCodigoMedico());
                boolean mismoPaciente = otra.getPaciente().getCedula().equals(c.getPaciente().getCedula());
                LocalDate fo = LocalDate.parse(otra.getFecha(), FMT_FECHA);
                LocalTime ho = LocalTime.parse(otra.getHora(), FMT_HORA);
                if (fo.equals(f) && ho.equals(t) && (mismoMedico || mismoPaciente)) {
                    throw new IllegalStateException("Ya existe una cita con esa fecha y hora para el médico o paciente");
                }
            }
            c.setFecha(fStr);
            c.setHora(hStr);
        }
        if (nuevaActiva != null) {
            // Si se marca como cancelada (false), será irreversible. Si es true, se marca atendida.
            // Si es null, se mantiene/establece pendiente.
            c.setEstaActiva(nuevaActiva);
        }
        if (diagnostico != null) {
            c.setDiagnostico(diagnostico);
        }
        if (observaciones != null) {
            c.setObservaciones(observaciones);
        }
        persist();
    }

    // Cancelar cita (estado activa = false)
    public void cancelarCita(String idCita) {
        Cita c = buscarPorId(idCita);
        if (c == null) {
            throw new IllegalStateException("No existe una cita con ese ID");
        }
        // Cancelación irreversible
        c.setEstaActiva(false);
        persist();
    }

    // Eliminar cita definitivamente
    public void eliminarCita(String idCita) {
        Cita c = buscarPorId(idCita);
        if (c == null) {
            throw new IllegalStateException("No existe una cita con ese ID");
        }
        citas.remove(c);
        try {
            if (c.getPaciente() != null && c.getPaciente().getExpediente() != null && c.getPaciente().getExpediente().getHistorial() != null) {
                c.getPaciente().getExpediente().getHistorial().remove(c);
            }
        } catch (Exception ignored) {
        }
        persist();
    }

    // Búsquedas y listados
    public Cita buscarPorId(String idCita) {
        for (Cita c : citas) {
            if (c.getIdCita().equals(idCita)) {
                return c;
            }
        }
        return null;
    }

    public List<Cita> listar() {
        return Collections.unmodifiableList(citas);
    }

    public List<Cita> listarPorFecha(LocalDate fecha) {
        List<Cita> out = new ArrayList<>();
        for (Cita c : citas) {
            if (LocalDate.parse(c.getFecha(), FMT_FECHA).equals(fecha)) {
                out.add(c);
            }
        }
        ordenarPorHora(out);
        return out;
    }

    /**
     * Sobrecarga para conveniencia y cumplir con el enunciado+++
     */
    public List<Cita> listarPorFecha(String fecha) {
        LocalDate f = LocalDate.parse(fecha, FMT_FECHA);
        return listarPorFecha(f);
    }

    public List<Cita> listarPorMedico(String codigoMedico) {
        List<Cita> out = new ArrayList<>();
        for (Cita c : citas) {
            if (c.getMedico().getCodigoMedico().equals(codigoMedico)) {
                out.add(c);
            }
        }
        ordenarPorFechaHora(out);
        return out;
    }

    // Helpers
    private boolean existeCitaDeMedicoEn(Medico medico, LocalDate fecha, LocalTime hora) {
        for (Cita c : citas) {
            // Las citas canceladas (estaActiva == false) no bloquean el horario
            if (Boolean.FALSE.equals(c.getEstaActiva())) {
                continue;
            }
            if (c.getMedico().getCodigoMedico().equals(medico.getCodigoMedico())) {
                LocalDate f = LocalDate.parse(c.getFecha(), FMT_FECHA);
                LocalTime h = LocalTime.parse(c.getHora(), FMT_HORA);
                if (f.equals(fecha) && h.equals(hora)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean existeCitaDePacienteEn(Paciente paciente, LocalDate fecha, LocalTime hora) {
        for (Cita c : citas) {
            // Las citas canceladas (estaActiva == false) no bloquean el horario
            if (Boolean.FALSE.equals(c.getEstaActiva())) {
                continue;
            }
            if (c.getPaciente().getCedula().equals(paciente.getCedula())) {
                LocalDate f = LocalDate.parse(c.getFecha(), FMT_FECHA);
                LocalTime h = LocalTime.parse(c.getHora(), FMT_HORA);
                if (f.equals(fecha) && h.equals(hora)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String generarIdCita(LocalDate fecha, LocalTime hora) {
        // Formato: A-HHDDMMYYYY-SEQ (SEQ incrementa por combinación fecha+hora)
        String base = String.format("A-%02d%02d%02d%04d", hora.getHour(), fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear());
        int seq = 1;
        for (Cita c : citas) {
            LocalDate f = LocalDate.parse(c.getFecha(), FMT_FECHA);
            LocalTime h = LocalTime.parse(c.getHora(), FMT_HORA);
            if (f.equals(fecha) && h.equals(hora)) {
                seq++;
            }
        }
        return base + "-" + seq;
    }

    private void ordenarPorHora(List<Cita> list) {
        list.sort(Comparator.comparing(c -> LocalTime.parse(c.getHora(), FMT_HORA)));
    }

    private void ordenarPorFechaHora(List<Cita> list) {
        list.sort(Comparator.comparing((Cita c) -> LocalDate.parse(c.getFecha(), FMT_FECHA))
                .thenComparing(c -> LocalTime.parse(c.getHora(), FMT_HORA)));
    }

    private void persist() {
        try {
            repository.saveAll(citas);
        } catch (IOException ignored) {
        }
    }

    /**
     * Sobrecarga para modificar únicamente el estado de la cita. (cumplir con el enunciado)
     */
    public void modificarCita(String idCita, Boolean nuevaActiva) {
        modificarCita(idCita, null, null, nuevaActiva, null, null);
    }
}
