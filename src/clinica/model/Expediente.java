package clinica.model;

import java.util.ArrayList;

/**
 *
 * @author Antony Arias C4C746
 *
 * Diagnósticos e historial de citas del paciente. Reglas: 
 * - `idPaciente` no puede ser nulo ni vacío. 
 * - `historial` no puede ser nulo; se permite listavacía. 
 * - Las entradas del historial no pueden ser nulas.
 * 
 */
public class Expediente {

    private String idPaciente;
    private ArrayList<Cita> historial;

    public Expediente(String idPaciente, ArrayList<Cita> historial) {
        setIdPaciente(idPaciente);
        setHistorial(historial);
    }

    //Setters===============================================
    public void setIdPaciente(String idPaciente) {
        if (idPaciente == null) {
            throw new NullPointerException("El identificador del paciente no puede ser nulo");
        }
        idPaciente = idPaciente.trim();
        if (idPaciente.isEmpty()) {
            throw new java.util.InputMismatchException("El identificador del paciente no puede estar vacío");
        }
        this.idPaciente = idPaciente;
    }

    public void setHistorial(ArrayList<Cita> historial) {
        if (historial == null) {
            // Lista vacía por defecto si no se provee
            this.historial = new ArrayList<>();
            return;
        }
        // Validar que no existan entradas nulas
        for (Cita c : historial) {
            if (c == null) {
                throw new NullPointerException("El historial no puede contener citas nulas");
            }
        }
        this.historial = historial;
    }

    //getters==============================================
    public String getIdPaciente() {
        return idPaciente;
    }

    public ArrayList<Cita> getHistorial() {
        return historial;
    }

}
