package clinica.controller;

import clinica.data.MedicoRepository;
import clinica.model.Medico;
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
public class MedicoController { //controlador del CRUD del medico

    private final List<Medico> medicos = new ArrayList<>();
    private final MedicoRepository repository = new MedicoRepository();

    public MedicoController() {
        try {
            medicos.addAll(repository.loadAll());
        } catch (IOException ignored) {
        }
    }

    // Crear
    public void crear(Medico medico) {
        if (medico == null) {
            throw new NullPointerException("El médico no puede ser nulo");
        }
        // Evitar duplicidad por código médico
        if (buscarPorCodigo(medico.getCodigoMedico()) != null) {
            throw new IllegalStateException("Ya existe un médico con ese código");
        }
       // Evitar duplicidad por cédula
        if (buscarPorCedula(medico.getCedula()) != null) {
            throw new IllegalStateException("Ya existe un médico con esa cédula");
        }
        medicos.add(medico);
        persist();
    }

    // Actualizar
    public void actualizar(Medico medicoActualizado) {
        if (medicoActualizado == null) {
            throw new NullPointerException("El médico no puede ser nulo");
        }
        // Mantener compatibilidad: se asume que el código no cambia
        actualizarCodigoYCedula(medicoActualizado.getCodigoMedico(), medicoActualizado);
    }

    /**
     * Actualiza un médico identificándolo por su código original.
     * Permite cambiar el código y/o la cédula verificando unicidad.
     * Se actualiza el objeto en sitio para conservar referencias (citas, vistas en memoria).
     */
    public void actualizarCodigoYCedula(String codigoOriginal, Medico medicoActualizado) {
        if (medicoActualizado == null) {
            throw new NullPointerException("El médico no puede ser nulo");
        }
        Medico existente = buscarPorCodigo(codigoOriginal);
        if (existente == null) {
            throw new IllegalStateException("No existe un médico con el código original indicado");
        }

        String nuevoCodigo = medicoActualizado.getCodigoMedico();
        String nuevaCedula = medicoActualizado.getCedula();

        // Validar cambio de código
        if (!codigoOriginal.equals(nuevoCodigo)) {
            Medico conflictoCodigo = buscarPorCodigo(nuevoCodigo);
            if (conflictoCodigo != null && conflictoCodigo != existente) {
                throw new IllegalStateException("Ya existe un médico con el nuevo código");
            }
        }

        // Validar cambio de cédula
        String cedulaOriginal = existente.getCedula();
        if (cedulaOriginal != null && !cedulaOriginal.equals(nuevaCedula)) {
            Medico conflictoCedula = buscarPorCedula(nuevaCedula);
            if (conflictoCedula != null && conflictoCedula != existente) {
                throw new IllegalStateException("Ya existe un médico con la nueva cédula");
            }
        }

        // Actualizar en sitio para mantener referencias
        existente.setNombre(medicoActualizado.getNombre());
        existente.setCorreo(medicoActualizado.getCorreo());
        existente.setTelefono(medicoActualizado.getTelefono());
        existente.setCedula(nuevaCedula);
        existente.setCodigoMedico(nuevoCodigo);
        existente.setEspecialidad(medicoActualizado.getEspecialidad());
        existente.setHorario(medicoActualizado.getHorario());

        persist();
    }

    // Eliminar
    public void eliminarPorCodigo(String codigoMedico) {
        Medico m = buscarPorCodigo(codigoMedico);
        if (m == null) {
            throw new IllegalStateException("No existe un médico con ese código");
        }
        medicos.remove(m);
        persist();
    }

    // Buscar por código
    public Medico buscarPorCodigo(String codigoMedico) {
        if (codigoMedico == null) {
            return null;
        }
        for (Medico m : medicos) {
            if (m.getCodigoMedico().equals(codigoMedico)) {
                return m;
            }
        }
        return null;
    }

    // Buscar por cédula
    public Medico buscarPorCedula(String cedula) {
        if (cedula == null) {
            return null;
        }
        for (Medico m : medicos) {
            if (cedula.equals(m.getCedula())) {
                return m;
            }
        }
        return null;
    }

    // Listar todos
    public List<Medico> listar() {
        return Collections.unmodifiableList(medicos);
    }

    // Listar por especialidad (filtrado)
    public List<Medico> listarPorEspecialidad(String especialidad) {
        List<Medico> out = new ArrayList<>();
        for (Medico m : medicos) {
            if (m.getEspecialidad().equalsIgnoreCase(especialidad)) {
                out.add(m);
            }
        }
        return out;
    }

    // Ordenar por nombre (alfabético)
    public List<Medico> listarOrdenadosPorNombre() {
        List<Medico> copia = new ArrayList<>(medicos);
        copia.sort(Comparator.comparing(Medico::getNombre, String.CASE_INSENSITIVE_ORDER));
        return copia;
    }

    // Gestionar horario del médico
    public void actualizarHorario(String codigoMedico, String[][] horario) {
        Medico m = buscarPorCodigo(codigoMedico);
        if (m == null) {
            throw new IllegalStateException("No existe un médico con ese código");
        }
        m.setHorario(horario); // Validación de estructura 10x6 ocurre en el modelo
        persist();
    }

    private void persist() {
        try {
            repository.saveAll(medicos);
        } catch (IOException ignored) {
        }
    }
}
