package clinica.model;

/**
 * @author Antony Arias C4C746
 * 
 * Interfaz de identificación común para entidades del dominio.
 *
 * Permite evidenciar el uso de interfaces
 *  las clases implementan un método simple para retornar su clave
 * primaria (cédula, código, id, etc.).
 */
public interface Identificable {
    /**
     * Retorna el identificador único lógico de la entidad.
     * Ejemplos: cédula del paciente, código del médico, id de la cita.
     */
    String getIdentificador();
}
