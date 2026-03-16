package clinica.util;

import java.awt.Color;
import javax.swing.JLabel;

/**
 * @author Antony Arias C4C746
 * 
 * Utilidad para mostrar mensajes en la UI con codificación por color. No
 * depende de NetBeans Form; solo manipula el JLabel recibido.
 */
public final class UIMessageUtil {

    private UIMessageUtil() {
    }

    public enum MessageType {
        SUCCESS,
        WARNING,
        ERROR
    }

    public static void applyLabelMessage(JLabel label, String text, MessageType type) {
        if (label == null) {
            return;
        }
        label.setText(text != null ? text : "");
        label.setOpaque(true);
        switch (type) {
            case SUCCESS -> {
                label.setBackground(new Color(46, 125, 50)); // verde
                label.setForeground(Color.WHITE);
            }
            case WARNING -> {
                label.setBackground(new Color(255, 204, 51)); // amarillo
                label.setForeground(Color.BLACK);
            }
            case ERROR -> {
                label.setBackground(new Color(204, 51, 51)); // rojo
                label.setForeground(Color.WHITE);
            }
            default -> {
                label.setBackground(Color.LIGHT_GRAY);
                label.setForeground(Color.BLACK);
            }
        }
    }
}
