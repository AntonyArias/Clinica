package clinica.model;

/**
 *
 * @author Antony Arias C4C746
 *
 * Clase que hereda de `Persona` y almacena los datos de un paciente.
 * Validaciones clave: - `edad` debe estar entre 0 y 110.
 * - `expediente` no puede ser nulo.
 *
 *
 */

public class Paciente extends Persona implements Identificable {

    private int edad;
    private Expediente expediente;

    public Paciente(int edad, String nombre, String cedula, String correo, String telefono, Expediente expediente) {
        super(nombre, cedula, correo, telefono);
        setEdad(edad);
        setExpediente(expediente);

    }

    //Setters================================================
    public void setEdad(int edad) {
        if (edad < 0 || edad > 110) { //110 por ejemplo
            throw new java.util.InputMismatchException("La edad debe estar entre 0 y 110");
        }
        this.edad = edad;
    }

    public void setExpediente(Expediente expediente) {
        if (expediente == null) {
            throw new NullPointerException("El expediente no puede ser nulo");
        }
        this.expediente = expediente;
    }

    //Getters===============================================
    public int getEdad() {
        return edad;
    }

    public Expediente getExpediente() {
        return expediente;
    }

    @Override
    public String getIdentificador() {
        return getCedula();
    }

}
