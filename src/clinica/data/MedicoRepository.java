package clinica.data;

import clinica.model.Medico;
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
 * Persistencia TSV para Medico. Formato:
 * cedula\tnombre\tcodigo\tespecialidad\tcorreo\ttelefono\t[60 columnas de
 * horario 0/1]
 */
public class MedicoRepository {

    private final Path filePath;

    public MedicoRepository() {
        this("txt/medicos.tsv");
    }

    public MedicoRepository(String relativePath) {
        this.filePath = Paths.get(relativePath);
    }

    public List<Medico> loadAll() throws IOException {
        ensureParent();
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<Medico> out = new ArrayList<>();
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 6) {
                continue; // inválida
            }
            String cedula = parts[0];
            String nombre = parts[1];
            String codigo = parts[2];
            String especialidad = parts[3];
            String correo = parts[4];
            String telefono = parts[5];
            String[][] horario = new String[10][6];
            int idx = 6;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 6; j++) {
                    String flag = (idx < parts.length) ? parts[idx++] : "0";
                    horario[i][j] = "1".equals(flag) ? "1" : ""; // contenido no importa, solo presencia
                }
            }
            Medico m = new Medico(codigo, especialidad, horario, nombre, cedula, correo, telefono);
            out.add(m);
        }
        return out;
    }

    public void saveAll(List<Medico> medicos) throws IOException {
        ensureParent();
        List<String> lines = new ArrayList<>();
        if (medicos != null) {
            for (Medico m : medicos) {
                List<String> cols = new ArrayList<>();
                cols.add(nullSafe(m.getCedula()));
                cols.add(nullSafe(m.getNombre()));
                cols.add(nullSafe(m.getCodigoMedico()));
                cols.add(nullSafe(m.getEspecialidad()));
                cols.add(nullSafe(m.getCorreo()));
                cols.add(nullSafe(m.getTelefono()));
                // horario 60 columnas 0/1
                String[][] h = m.getHorario();
                for (int i = 0; i < 10; i++) {
                    for (int j = 0; j < 6; j++) {
                        String v = (h != null && i < h.length && h[i] != null && j < h[i].length && h[i][j] != null && !h[i][j].isEmpty()) ? "1" : "0";
                        cols.add(v);
                    }
                }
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

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
