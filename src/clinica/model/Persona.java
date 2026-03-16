package clinica.model;

/**
 *
 * @author Antony Arias C4C746
 *
 * Clase base para heredar a médico y paciente. Invariantes: 
 * - `nombre`, `cedula`, `correo`, `telefono` no pueden ser nulos ni vacíos. 
 * - `correo` debe cumplir un formato básico válido. 
 * - `telefono` debe ser exactamente de 8 dígitos.
 *
 *
 */

public abstract class Persona {

    private String nombre;
    private String cedula;
    private String correo;
    private String telefono;

    public Persona(String nombre, String cedula, String correo, String telefono) {
        setNombre(nombre);
        setCedula(cedula);
        setCorreo(correo);
        setTelefono(telefono);
    }

    //Setter======================================================
    public void setNombre(String nombre) {
        if (nombre == null) {
            throw new NullPointerException("El nombre no puede ser nulo");
        }
        nombre = nombre.trim();
        if (nombre.isEmpty()) {
            throw new java.util.InputMismatchException("El nombre no puede estar vacío");
        }
        this.nombre = nombre;
    }

    public void setCedula(String cedula) {
        if (cedula == null) {
            throw new NullPointerException("La cédula no puede ser nula");
        }
        cedula = cedula.trim();
        if (cedula.isEmpty()) {
            throw new java.util.InputMismatchException("La cédula no puede estar vacía");
        }
        this.cedula = cedula;
    }

    public void setCorreo(String correo) {
        if (correo == null) {
            throw new NullPointerException("El correo no puede ser nulo");
        }
        correo = correo.trim();
        if (correo.isEmpty()) {
            throw new java.util.InputMismatchException("El correo no puede estar vacío");
        }
        // Validación básica de formato de correo: algo@dominio.com
        // Permite letras, números y símbolos comunes antes del @
        String patronCorreo = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!correo.matches(patronCorreo)) {
            throw new java.util.InputMismatchException("Formato de correo inválido (ej: ejemplo@gmail.com)");
        }
        this.correo = correo;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new NullPointerException("El teléfono no puede ser nulo");
        }
        telefono = telefono.trim();
        // Validación: exactamente 8 dígitos (ej. 89276625)
        if (!telefono.matches("\\d{8}")) {
            throw new java.util.InputMismatchException("El teléfono debe tener 8 dígitos");
        }
        this.telefono = telefono;
    }

    //getters=====================================================
    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

}
