package clinica.data;

import clinica.model.Cita;
import clinica.model.Medico;
import clinica.model.Paciente;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author Antony Arias C4C746
 * 
 * Persistencia TSV para Cita. Formato:
 * id\tpacienteCedula\tmedicoCodigo\tfecha\thora\tactiva(0/1)\tdiagnostico\tobservaciones
 */
public class CitaRepository {

    private final Path filePath;

    public CitaRepository() {
        this("txt/citas.tsv");
    }

    public CitaRepository(String relativePath) {
        this.filePath = Paths.get(relativePath);
    }

        public List<Cita> loadAll(Function<String, Medico> medicoFinder,
            Function<String, Paciente> pacienteFinder) throws IOException {
        ensureParent();
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<Cita> out = new ArrayList<>();
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 8) {
                continue;
            }
            String id = parts[0];
            String pacCedula = parts[1];
            String medCodigo = parts[2];
            String fecha = parts[3];
            String hora = parts[4];
            // Estado: "" (pendiente) -> null, "1" -> true (atendida), "0" -> false (cancelada)
            Boolean activa = null;
            if (parts[5] != null && !parts[5].isEmpty()) {
                activa = "1".equals(parts[5]) ? Boolean.TRUE : Boolean.FALSE;
            }
            String diagnostico = emptyToNull(parts[6]);
            String observaciones = emptyToNull(parts[7]);
            Medico m = medicoFinder.apply(medCodigo);
            Paciente p = pacienteFinder.apply(pacCedula);
            if (m == null || p == null) {
                continue; // inconsistente
            }
            Cita c = new Cita(id, m, p, fecha, hora, activa, diagnostico, observaciones);
            out.add(c);
        }
        return out;
    }

    public void saveAll(List<Cita> citas) throws IOException {
        ensureParent();
        List<String> lines = new ArrayList<>();
        if (citas != null) {
            for (Cita c : citas) {
                List<String> cols = new ArrayList<>();
                cols.add(nullSafe(c.getIdCita()));
                cols.add(nullSafe(c.getPaciente().getCedula()));
                cols.add(nullSafe(c.getMedico().getCodigoMedico()));
                cols.add(nullSafe(c.getFecha()));
                cols.add(nullSafe(c.getHora()));
                // Guardar estado tri-valor: null -> "" (pendiente), true -> "1" (atendida), false -> "0" (cancelada)
                Boolean estado = c.getEstaActiva();
                cols.add(estado == null ? "" : (estado ? "1" : "0"));
                cols.add(nullSafe(c.getDiagnostico()));
                cols.add(nullSafe(c.getObservaciones()));
                lines.add(String.join("\t", cols));
            }
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private void ensureParent() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
