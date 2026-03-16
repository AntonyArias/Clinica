package clinica.data;

import clinica.model.Expediente;
import clinica.model.Paciente;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Antony Arias C4C746
 * 
 * Persistencia TSV para Paciente. Formato:
 * cedula\tnombre\tedad\ttelefono\tcorreo
 */
public class PacienteRepository {

    private final Path filePath;

    public PacienteRepository() {
        this("txt/pacientes.tsv");
    }

    public PacienteRepository(String relativePath) {
        this.filePath = Paths.get(relativePath);
    }

    public List<Paciente> loadAll() throws IOException {
        ensureParent();
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<Paciente> out = new ArrayList<>();
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 5) {
                continue; // línea inválida
            }
            String cedula = parts[0];
            String nombre = parts[1];
            int edad = parseIntSafe(parts[2], 0);
            String telefono = parts[3];
            String correo = parts[4];
            Expediente expediente = new Expediente(cedula, new ArrayList<>());
            Paciente p = new Paciente(edad, nombre, cedula, correo, telefono, expediente);
            out.add(p);
        }
        return out;
    }

    public void saveAll(List<Paciente> pacientes) throws IOException {
        ensureParent();
        List<String> lines = new ArrayList<>();
        if (pacientes != null) {
            for (Paciente p : pacientes) {
                String line = String.join("\t",
                        p.getCedula(),
                        nullSafe(p.getNombre()),
                        String.valueOf(p.getEdad()),
                        nullSafe(p.getTelefono()),
                        nullSafe(p.getCorreo())
                );
                lines.add(line);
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

    private static int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
