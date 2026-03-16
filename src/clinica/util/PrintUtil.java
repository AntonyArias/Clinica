package clinica.util;

import clinica.model.Cita;
import clinica.model.Medico;
import clinica.model.Paciente;
import java.awt.*;
import java.awt.print.Printable;
import java.awt.print.PrinterException;  
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.JobName;
import javax.swing.JTable;
import javax.swing.JTextArea;

/**
 * @author Antony Arias C4C746
 * 
 * Utilidades de impresión para la clínica. Mantiene la lógica separada de la
 *
 */
public final class PrintUtil {

    private PrintUtil() {
    }

    /**
     *
     * table JTable a imprimir titulo Título de cabecera para el documento
     *
     * @return true si se envió a impresión, false si hubo error o el usuario
     * canceló
     */
    public static boolean printTable(JTable table, String titulo) {
        return printTable(table, titulo, titulo);
    }

    /**
     * Variante extendida que permite definir un nombre de trabajo de
     * no funciona, porque necesitaba una librería externa 😭😭😭
     */
    public static boolean printTable(JTable table, String titulo, String jobName) {
        if (table == null) {
            return false;
        }
        try {
            JTable tableToPrint = table;
            if (table.isShowing()) {
                tableToPrint = new JTable(table.getModel());
            }

            if (tableToPrint.getRowCount() == 0) {
                return false;
            }
                prepareTableForPrint(tableToPrint);

                MessageFormat header = new MessageFormat(titulo == null ? "" : titulo);
                MessageFormat footer = new MessageFormat("Página {0}");

                PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
                String effectiveName = (jobName != null && !jobName.isBlank())
                    ? jobName
                    : (titulo != null && !titulo.isBlank() ? titulo : "Reporte");
                attrs.add(new JobName(effectiveName, java.util.Locale.getDefault()));


                return tableToPrint.print(JTable.PrintMode.FIT_WIDTH, header, footer,
                    true,  // mostrar diálogo de impresión
                    attrs,
                    true); // modo interactivo
        } catch (PrinterException ex) {
            return false;
        }
    }

    /**
     * Imprime los detalles de una cita específica usando PrinterJob.
     *
     * cita Cita a imprimir owner Componente padre para contexto 
     *
     * @return true si se imprimió, false si se canceló o falló
     */
    public static boolean printCita(Cita cita, Component owner) {
        if (cita == null) {
            return false;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Detalles de cita " + cita.getIdCita());

        Printable printable = (graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            int x = 20;
            int y = 20;
            int maxWidth = (int) pageFormat.getImageableWidth() - 40; 

            Font titleFont = new Font("Arial", Font.BOLD, 16);
            Font labelFont = new Font("Arial", Font.PLAIN, 12);
            FontMetrics metrics;

            g2d.setFont(titleFont);
            g2d.drawString("Clínica - Detalles de Cita", x, y);
            y += 24;

            Paciente p = cita.getPaciente();
            Medico m = cita.getMedico();

            g2d.setFont(labelFont);
            metrics = g2d.getFontMetrics();

            y = drawLabelValue(g2d, metrics, "ID cita:", cita.getIdCita(), x, y, maxWidth);
            y = drawLabelValue(g2d, metrics, "Paciente:", (p != null ? p.getNombre() + " (" + p.getCedula() + ")" : ""), x, y, maxWidth);
            y = drawLabelValue(g2d, metrics, "Medico:", (m != null ? m.getNombre() + " (" + m.getCodigoMedico() + ")" : ""), x, y, maxWidth);
            y = drawLabelValue(g2d, metrics, "Fecha y hora:", cita.getFecha() + " " + cita.getHora(), x, y, maxWidth);
            String estado = (cita.getEstaActiva() == null) ? "Pendiente" : (cita.getEstaActiva() ? "Atendida" : "Cancelada");
            y = drawLabelValue(g2d, metrics, "Estado:", estado, x, y, maxWidth);

            y += 10;
            g2d.drawString("Diagnóstico:", x, y);
            y += 16;
            y = drawParagraph(g2d, metrics, cita.getDiagnostico(), x, y, maxWidth, 16);

            y += 10;
            g2d.drawString("Observaciones:", x, y);
            y += 16;
            y = drawParagraph(g2d, metrics, cita.getObservaciones(), x, y, maxWidth, 16);

            return Printable.PAGE_EXISTS;
        };

        job.setPrintable(printable);
        PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
        boolean accepted = job.printDialog(attrs);
        if (!accepted) {
            return false;
        }
        try {
            job.print(attrs);
            return true;
        } catch (PrinterException e) {
            return false;
        }
    }

    // ===== Helpers =====
    private static int drawLabelValue(Graphics2D g2d, FontMetrics metrics, String label, String value, int x, int y, int maxWidth) {
        String lv = (label == null ? "" : label) + " " + (value == null ? "" : value);
        if (metrics.stringWidth(lv) <= maxWidth) {
            g2d.drawString(lv, x, y);
            return y + metrics.getHeight();
        }
        g2d.drawString(label, x, y);
        y += metrics.getHeight();
        return drawParagraph(g2d, metrics, value, x, y, maxWidth, metrics.getHeight());
    }

    private static int drawParagraph(Graphics2D g2d, FontMetrics metrics, String text, int x, int y, int maxWidth, int lineHeight) {
        if (text == null) {
            return y;
        }
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            String candidate = (line.length() == 0) ? w : (line.toString() + " " + w);
            if (metrics.stringWidth(candidate) > maxWidth) {
                g2d.drawString(line.toString(), x, y);
                y += lineHeight;
                line.setLength(0);
                line.append(w);
            } else {
                line.setLength(0);
                line.append(candidate);
            }
        }
        if (line.length() > 0) {
            g2d.drawString(line.toString(), x, y);
            y += lineHeight;
        }
        return y;
    }

    /**
     * Ajusta tamaño y anchos de columnas para que el contenido y los encabezados
     * se vean correctamente al imprimir.
     */
    private static void prepareTableForPrint(JTable table) {
        Font bodyFont = new Font("Arial", Font.PLAIN, 9);
        table.setFont(bodyFont);
        table.setRowHeight(16);
        if (table.getTableHeader() != null) {
            table.getTableHeader().setFont(bodyFont.deriveFont(Font.BOLD));
        }

        if (table.getWidth() <= 0 || table.getHeight() <= 0) {
            Dimension pref = table.getPreferredSize();
            if (pref == null || pref.width <= 0 || pref.height <= 0) {
                pref = new Dimension(800, 400);
            }
            table.setSize(pref);
        }

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        javax.swing.table.TableColumnModel columnModel = table.getColumnModel();
        for (int col = 0; col < columnModel.getColumnCount(); col++) {
            javax.swing.table.TableColumn column = columnModel.getColumn(col);
            int width = 50; // mínimo

            // Tamaño del encabezado
            java.awt.Component compHeader = table.getTableHeader() != null
                    ? table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(table,
                            column.getHeaderValue(), false, false, -1, col)
                    : null;
            if (compHeader != null) {
                width = Math.max(width, compHeader.getPreferredSize().width);
            }

            // Tamaño de celdas
            for (int row = 0; row < table.getRowCount(); row++) {
                java.awt.Component comp = table.prepareRenderer(table.getCellRenderer(row, col), row, col);
                width = Math.max(width, comp.getPreferredSize().width);
            }
            width += 16; // margen
            column.setPreferredWidth(width);
        }

        table.doLayout();
    }


    public static boolean printCitaSimple(Cita cita) {
        if (cita == null) {
            return false;
        }
        Paciente p = cita.getPaciente();
        Medico m = cita.getMedico();

        StringBuilder sb = new StringBuilder();
        sb.append("Clínica - Detalles de Cita\n\n");
        sb.append("ID cita: ").append(cita.getIdCita()).append('\n');
        sb.append("Paciente: ").append(p != null ? p.getNombre() + " (" + p.getCedula() + ")" : "").append('\n');
        sb.append("Medico: ").append(m != null ? m.getNombre() + " (" + m.getCodigoMedico() + ")" : "").append('\n');
        sb.append("Fecha y hora: ").append(cita.getFecha()).append(' ').append(cita.getHora()).append('\n');
        String estado = (cita.getEstaActiva() == null) ? "Pendiente" : (cita.getEstaActiva() ? "Atendida" : "Cancelada");
        sb.append("Estado: ").append(estado).append("\n\n");
        sb.append("Diagnóstico:\n");
        sb.append(cita.getDiagnostico() == null ? "" : cita.getDiagnostico()).append("\n\n");
        sb.append("Observaciones:\n");
        sb.append(cita.getObservaciones() == null ? "" : cita.getObservaciones()).append('\n');

        JTextArea area = new JTextArea(sb.toString());
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        try {
            return area.print();
        } catch (PrinterException e) {
            return false;
        }
    }
}
