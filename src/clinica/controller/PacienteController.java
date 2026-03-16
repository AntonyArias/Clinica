package clinica.controller;

import clinica.data.PacienteRepository;
import clinica.model.Paciente;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Antony Arias C4C746
 *
 */
public class PacienteController {

    private final List<Paciente> pacientes = new ArrayList<>();
    private final PacienteRepository repository = new PacienteRepository();

    public PacienteController() {
        // Cargar desde TSV si existe
        try {
            pacientes.addAll(repository.loadAll());
        } catch (IOException ignored) {
        }
    }

    // Crear
    public void crear(Paciente paciente) {
        if (paciente == null) {
            throw new NullPointerException("El paciente no puede ser nulo");
        }
        if (buscarPorCedula(paciente.getCedula()) != null) {
            throw new IllegalStateException("Ya existe un paciente con esa cédula");
        }
        pacientes.add(paciente);
        persist();
    }

    // Actualizar
    public void actualizar(Paciente pacienteActualizado) {
        if (pacienteActualizado == null) {
            throw new NullPointerException("El paciente no puede ser nulo");
        }
        Paciente existente = buscarPorCedula(pacienteActualizado.getCedula());
        if (existente == null) {
            throw new IllegalStateException("No existe un paciente con esa cédula");
        }
        pacientes.set(pacientes.indexOf(existente), pacienteActualizado);
        persist();
    }

    /**
     * Actualiza un paciente identificándolo por su cédula original. Permite
     * cambiar la cédula (clave) de forma segura verificando unicidad. Se
     * actualiza en sitio para conservar referencias (expediente, citas en
     * memoria).
     */
    public void actualizarCedula(String cedulaOriginal, Paciente pacienteActualizado) {
        if (pacienteActualizado == null) {
            throw new NullPointerException("El paciente no puede ser nulo");
        }
        Paciente existente = buscarPorCedula(cedulaOriginal);
        if (existente == null) {
            throw new IllegalStateException("No existe un paciente con la cédula original indicada");
        }
        String nuevaCedula = pacienteActualizado.getCedula();
        // Si la cédula cambia, validar unicidad
        if (!cedulaOriginal.equals(nuevaCedula)) {
            Paciente conflicto = buscarPorCedula(nuevaCedula);
            if (conflicto != null && conflicto != existente) {
                throw new IllegalStateException("Ya existe un paciente con la nueva cédula");
            }
        }
        // Actualizar en sitio para mantener referencias
        existente.setNombre(pacienteActualizado.getNombre());
        existente.setCorreo(pacienteActualizado.getCorreo());
        existente.setTelefono(pacienteActualizado.getTelefono());
        existente.setEdad(pacienteActualizado.getEdad());
        // Actualizar cédula y expediente
        existente.setCedula(nuevaCedula);
        if (existente.getExpediente() != null) {
            existente.getExpediente().setIdPaciente(nuevaCedula);
        }
        persist();
    }

    // Eliminar
    public void eliminarPorCedula(String cedula) {
        Paciente p = buscarPorCedula(cedula);
        if (p == null) {
            throw new IllegalStateException("No existe un paciente con esa cédula");
        }
        pacientes.remove(p);
        persist();
    }

    // Buscar por cédula
    public Paciente buscarPorCedula(String cedula) {
        if (cedula == null) {
            return null;
        }
        for (Paciente p : pacientes) {
            if (p.getCedula().equals(cedula)) {
                return p;
            }
        }
        return null;
    }

    // Listar todos
    public List<Paciente> listar() {
        return Collections.unmodifiableList(pacientes);
    }

    // Ordenar por nombre (alfabético)
    public List<Paciente> listarOrdenadosPorNombre() {
        List<Paciente> copia = new ArrayList<>(pacientes);
        copia.sort(Comparator.comparing(Paciente::getNombre, String.CASE_INSENSITIVE_ORDER));
        return copia;
    }

    private void persist() {
        try {
            repository.saveAll(pacientes);
        } catch (IOException ignored) {
        }
    }
}
