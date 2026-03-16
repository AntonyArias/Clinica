package clinica.view;

import clinica.controller.MedicoController;
import clinica.model.Medico;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;

/**
 *
 * @author Antony Arias C4C746
 *
 * clase exclusiva para mostrar el horario de un médico
 *
 */
public class JD_HorarioMedico extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(JD_HorarioMedico.class.getName());

    private Medico medico;
    private MedicoController medicoController;
    private boolean[][] seleccion; // 10x6: filas horas 8-17, columnas L-S

    public JD_HorarioMedico(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        TablaHorarioMedico.setDefaultRenderer(Object.class, new HorarioCellRenderer());
    }

    public JD_HorarioMedico(java.awt.Frame parent, boolean modal, Medico medico, MedicoController controller) {
        super(parent, modal);
        this.medico = medico;
        this.medicoController = controller;
        initComponents();
        // Mostrar nombre del médico en el encabezado
        if (this.medico != null && this.medico.getNombre() != null) {
            lblHorarioDe.setText("Horario de: " + this.medico.getNombre());
        }
        // Renderizador para pintar celdas según selección
        TablaHorarioMedico.setDefaultRenderer(Object.class, new HorarioCellRenderer());
        inicializarSeleccionDesdeMedico();
        instalarInteraccionesTabla();
        TablaHorarioMedico.repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TablaHorarioMedico = new javax.swing.JTable();
        lblHorarioDe = new javax.swing.JLabel();
        btnGuardarHorario = new javax.swing.JButton();
        btnCancelarHorario = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(242, 248, 252));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 2, new java.awt.Color(0, 0, 0)));

        TablaHorarioMedico.setBackground(new java.awt.Color(255, 255, 255));
        TablaHorarioMedico.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        TablaHorarioMedico.setForeground(new java.awt.Color(0, 0, 0));
        TablaHorarioMedico.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"8:00", "8:00", "8:00", "8:00", "8:00", "8:00"},
                {"9:00", "9:00", "9:00", "9:00", "9:00", "9:00"},
                {"10:00", "10:00", "10:00", "10:00", "10:00", "10:00"},
                {"11:00", "11:00", "11:00", "11:00", "11:00", "11:00"},
                {"12:00", "12:00", "12:00", "12:00", "12:00", "12:00"},
                {"13:00", "13:00", "13:00", "13:00", "13:00", "13:00"},
                {"14:00", "14:00", "14:00", "14:00", "14:00", "14:00"},
                {"15:00", "15:00", "15:00", "15:00", "15:00", "15:00"},
                {"16:00", "16:00", "16:00", "16:00", "16:00", "16:00"},
                {"17:00", "17:00", "17:00", "17:00", "17:00", "17:00"}
            },
            new String [] {
                "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sábado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TablaHorarioMedico.setColumnSelectionAllowed(true);
        TablaHorarioMedico.setShowGrid(true);
        jScrollPane1.setViewportView(TablaHorarioMedico);

        lblHorarioDe.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblHorarioDe.setForeground(new java.awt.Color(0, 0, 102));
        lblHorarioDe.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHorarioDe.setText("Horario de: ");

        btnGuardarHorario.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardarHorario.setText("Guardar");
        btnGuardarHorario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarHorarioActionPerformed(evt);
            }
        });

        btnCancelarHorario.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCancelarHorario.setText("Cancelar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblHorarioDe, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(50, 50, 50))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(152, 152, 152)
                .addComponent(btnGuardarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(btnCancelarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(151, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblHorarioDe)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(48, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarHorarioActionPerformed
        try {
            String[][] nuevoHorario = construirHorarioDesdeSeleccion();
            if (medico != null && medicoController != null) {
                medicoController.actualizarHorario(medico.getCodigoMedico(), nuevoHorario);
            }
            dispose();
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Error guardando horario", ex);
        }
    }//GEN-LAST:event_btnGuardarHorarioActionPerformed

    /**
     * @param args the command line arguments
     */
//    public static void main(String args[]) {
//        /* Set the Nimbus look and feel */
//        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
//        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
//         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
//         */
//        try {
//            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
//                if ("Nimbus".equals(info.getName())) {
//                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
//                    break;
//                }
//            }
//        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
//            logger.log(java.util.logging.Level.SEVERE, null, ex);
//        }
//        //</editor-fold>
//
//        /* Create and display the dialog */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            @Override
//            public void run() {
//                JD_HorarioMedico dialog = new JD_HorarioMedico(new javax.swing.JFrame(), true);
//                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
//                    @Override
//                    public void windowClosing(java.awt.event.WindowEvent e) {
//                        System.exit(0);
//                    }
//                });
//                dialog.setVisible(true);
//            }
//        });
//    }

    // ===== Métodos auxiliares =====
    private void inicializarSeleccionDesdeMedico() {
        seleccion = new boolean[10][6];
        if (medico != null && medico.getHorario() != null) {
            String[][] h = medico.getHorario();
            for (int i = 0; i < Math.min(h.length, 10); i++) {
                for (int j = 0; j < Math.min(h[i].length, 6); j++) {
                    seleccion[i][j] = h[i][j] != null && !h[i][j].trim().isEmpty();
                }
            }
        }
    }

    private String[][] construirHorarioDesdeSeleccion() {
        TableModel model = TablaHorarioMedico.getModel();
        String[][] horario = new String[10][6];
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 6; j++) {
                String horaStr = (String) model.getValueAt(i, j);
                horario[i][j] = seleccion[i][j] ? horaStr : "";
            }
        }
        return horario;
    }

    private void instalarInteraccionesTabla() {
        TablaHorarioMedico.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = TablaHorarioMedico.rowAtPoint(e.getPoint());
                int col = TablaHorarioMedico.columnAtPoint(e.getPoint());
                if (row >= 0 && row < 10 && col >= 0 && col < 6) {
                    seleccion[row][col] = !seleccion[row][col];
                    TablaHorarioMedico.repaint();
                }
            }
        });
    }

    private class HorarioCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (seleccion != null && row < seleccion.length && column < seleccion[row].length) {
                if (seleccion[row][column]) {
                    c.setBackground(new Color(204, 255, 204)); // verde claro
                } else {
                    c.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TablaHorarioMedico;
    private javax.swing.JButton btnCancelarHorario;
    private javax.swing.JButton btnGuardarHorario;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHorarioDe;
    // End of variables declaration//GEN-END:variables
}
