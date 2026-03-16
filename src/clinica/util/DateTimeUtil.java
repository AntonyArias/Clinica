package clinica.util;

import clinica.model.Medico;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * @author Antony Arias C4C746
 * 
 * Utilidades de fecha y hora para la vista/controlador. Mantiene formato
 * consistente con el resto del sistema.
 */
public final class DateTimeUtil {

        private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        private static final DateTimeFormatter FMT_FECHA_STRICT = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
        private static final DateTimeFormatter FMT_HORA_STRICT = DateTimeFormatter
            .ofPattern("H:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateTimeUtil() {
    }

    public static LocalDate hoy() {
        return LocalDate.now();
    }

    public static String formatearFecha(LocalDate fecha) {
        return fecha.format(FMT_FECHA);
    }

    /**
     * Parsea una fecha en formato dd/MM/aaaa con validación estricta.
     */
    public static LocalDate parseFecha(String fecha) {
        try {
            return LocalDate.parse(fecha, FMT_FECHA_STRICT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Fecha inválida. Use formato dd/MM/aaaa y una fecha existente");
        }
    }

    /**
     * Parsea una hora en formato H:mm con validación estricta.
     */
    public static LocalTime parseHora(String hora) {
        try {
            return LocalTime.parse(hora, FMT_HORA_STRICT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Hora inválida. Use formato H:mm");
        }
    }

    /**
     * Devuelve el índice de día para la matriz de horario (0=Lunes 
     * 5=Sábado). Retorna -1 para Domingo (fuera de rango).
     */
    public static int indiceDiaHorario(LocalDate fecha) {
        DayOfWeek dow = fecha.getDayOfWeek();
        switch (dow) {
            case MONDAY:
                return 0;
            case TUESDAY:
                return 1;
            case WEDNESDAY:
                return 2;
            case THURSDAY:
                return 3;
            case FRIDAY:
                return 4;
            case SATURDAY:
                return 5;
            default:
                return -1; // Domingo
        }
    }

    /**
     * Devuelve el índice de hora (0..9) para la matriz de horario
     * (8:00..17:00). Retorna -1 si la hora actual está fuera de ese rango.
     */
    public static int indiceHoraHorario(LocalTime hora) {
        int h = hora.getHour();
        if (h < 8 || h > 17) {
            return -1;
        }
        return h - 8; 
    }

    /**
     * Indica si la fecha proporcionada cae en domingo.
     */
    public static boolean esDomingo(LocalDate fecha) {
        return fecha != null && fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    /**
     * Indica si el médico está activo en este momento según su horario 10x6.
     * Considera día local (Lunes-Sábado) y franja de hora exacta.
     */
    public static boolean medicoActivoAhora(Medico m) {
        if (m == null || m.getHorario() == null) {
            return false;
        }
        LocalDate hoy = hoy();
        LocalTime ahora = LocalTime.now();
        int d = indiceDiaHorario(hoy);
        int r = indiceHoraHorario(ahora);
        if (d < 0 || r < 0) {
            return false;
        }
        String[][] h = m.getHorario();
        if (r >= h.length || d >= h[r].length) {
            return false;
        }
        String celda = h[r][d];
        return celda != null && !celda.trim().isEmpty();
    }
}
