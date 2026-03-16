package clinica.model;

/**
 *
 * @author Antony Arias C4C746
 *
 * Clase de dominio para el personal médico. 
 * Reglas importantes: 
 * - `codigoMedico` y `especialidad` no pueden ser nulos ni vacíos. 
 * - `horario` debe ser una matriz 10x6 (filas: 8:00–17:00, columnas: Lunes–Sábado). Solo se
 * valida la estructura
 *
 */

public class Medico extends Persona implements Identificable {//hereda de persona

    private String codigoMedico;
    private String especialidad;
    private String[][] horario;

    public Medico(String codigoMedico, String especialidad, String[][] horario, String nombre, String cedula, String correo, String telefono) {
        super(nombre, cedula, correo, telefono);
        setCodigoMedico(codigoMedico);
        setEspecialidad(especialidad);
        setHorario(horario);
    }

    //Setters=============================================
    public void setCodigoMedico(String codigoMedico) {
        if (codigoMedico == null) {
            throw new NullPointerException("El codigo medíco no puede ser nulo");
        }
        codigoMedico = codigoMedico.trim().toUpperCase();
        if (codigoMedico.isEmpty()) {
            throw new java.util.InputMismatchException("El código médico no puede estar vacío");
        }
        // Formato requerido: AAA111 (3 letras mayúsculas + 3 dígitos)
        if (!codigoMedico.matches("^[A-Z]{3}[0-9]{3}$")) {
            throw new java.util.InputMismatchException("El código médico debe tener formato AAA111 (3 letras mayúsculas seguidas de 3 dígitos)");
        }
        this.codigoMedico = codigoMedico;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null) {
            throw new NullPointerException("La especialidad medíco no puede ser nulo");
        }
        especialidad = especialidad.trim();
        if (especialidad.isEmpty()) {
            throw new java.util.InputMismatchException("La especialidad médico no puede estar vacío");
        }
        this.especialidad = especialidad;
    }

    public void setHorario(String[][] horario) {
        if (horario == null) {
            throw new NullPointerException("El horario no puede ser nulo");
        }
        // Validar matriz 10x6 (10 horas de 8:00 a 17:00; 6 días Lunes–Sábado)
        if (horario.length != 10) {
            throw new java.util.InputMismatchException("El horario debe tener 10 filas (8:00–17:00)");
        }
        for (int i = 0; i < horario.length; i++) {
            String[] fila = horario[i];
            if (fila == null || fila.length != 6) {
                throw new java.util.InputMismatchException("Cada fila del horario debe tener 6 columnas (Lunes–Sábado)");
            }
        }
        this.horario = horario;
    }

    //Getters=============================================
    public String getCodigoMedico() {
        return codigoMedico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String[][] getHorario() {
        return horario;
    }

    @Override
    public String getIdentificador() {
        return getCodigoMedico();
    }

}
