package clinica.view;

import clinica.controller.PacienteController;
import clinica.controller.MedicoController;
import clinica.controller.CitaController;
import clinica.model.Expediente;
import clinica.model.Paciente;
import clinica.model.Medico;
import clinica.model.Cita;
import clinica.util.UIMessageUtil;
import clinica.util.PrintUtil;
import clinica.util.UIMessageUtil.MessageType;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Antony Arias C4C746
 *
 * Clase exclusivamente encargada de la vista, contiene la mayor parte de esta
 * maneja tanto los medicos, pacientes, citas y expedientes
 * 23
 *
 */
public class GUIMain extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(GUIMain.class.getName());
    private PacienteController pacienteController;
    private MedicoController medicoController;
    private CitaController citaController;
    private String cedulaPacienteSeleccionada;
    private String codigoMedicoSeleccionado;

    /**
     * Creates new form GUIMain
     */
    public GUIMain() {
        initComponents();
        setLocationRelativeTo(null);
        initControllersAndWiring();
    }

    // ====== Métodos auxiliares ======
    private void initControllersAndWiring() {
        pacienteController = new PacienteController();
        medicoController = new MedicoController();
        citaController = new CitaController(medicoController, pacienteController);
        refrescarTablaPacientes();
        refrescarTablaMedicos();
        refrescarTablaCitas();
        refrescarCombos();
        instalarBindingsSeleccionTablas();
        refrescarDashboard();
        lblMensaje.setText(" ");
        lblMensaje.setOpaque(false);
        try {
            boolean tieneSeleccionar = false;
            for (int i = 0; i < cboEspecialidadMedico.getItemCount(); i++) {
                String it = cboEspecialidadMedico.getItemAt(i);
                if ("--Seleccionar--".equals(it)) {
                    tieneSeleccionar = true;
                    break;
                }
            }
            if (!tieneSeleccionar) {
                cboEspecialidadMedico.insertItemAt("--Seleccionar--", 0);
            }
            cboEspecialidadMedico.setSelectedIndex(0);
        } catch (Exception ignored) {
        }
    }



    //==metodo para mostrar temporalmente el throw o mensaje de exito==
    private void showStatusMessage(String text, MessageType type) {
        UIMessageUtil.applyLabelMessage(lblMensaje, text, type);
        javax.swing.Timer t = new javax.swing.Timer(3000, evt -> {
            lblMensaje.setText(" ");
            lblMensaje.setOpaque(false);
        });
        t.setRepeats(false);
        t.start();
    }

    //========metodos para refrescar tablas y demás componentes==========
    private void refrescarTablaPacientes() {
        String[] cols = {"Cédula", "Nombre", "Edad", "Télefono", "Correo"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Paciente p : pacienteController.listar()) {
            model.addRow(new Object[]{p.getCedula(), p.getNombre(), p.getEdad(), p.getTelefono(), p.getCorreo()});
        }
        tablaPaciente.setModel(model);
    }

    private void refrescarTablaMedicos() {
        String[] cols = {"Cédula", "Código", "Nombre", "Especialidad", "Correo", "Telefono", "Horario"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Medico m : medicoController.listar()) {
            String horarioResumen = (m.getHorario() != null) ? "Definido" : "Sin definir";
            model.addRow(new Object[]{m.getCedula(), m.getCodigoMedico(), m.getNombre(), m.getEspecialidad(), m.getCorreo(), m.getTelefono(), horarioResumen});
        }
        tablaMedico.setModel(model);
    }

    private void refrescarTablaCitas() {
        String[] cols = {"ID Cita", "Paciente", "Médico", "Fecha", "Hora", "Estado"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Cita c : citaController.listar()) {
            String estado = (c.getEstaActiva() == null) ? "Pendiente" : (c.getEstaActiva() ? "Atendida" : "Cancelada");
            model.addRow(new Object[]{
                c.getIdCita(),
                c.getPaciente().getNombre(),
                c.getMedico().getNombre(),
                c.getFecha(),
                c.getHora(),
                estado
            });
        }
        tablaCitas.setModel(model);
    }

    private void refrescarCombos() {
        jComboListaPacientes.removeAllItems();
        jComboListaPacientes.addItem("--Seleccionar--");
        for (Paciente p : pacienteController.listarOrdenadosPorNombre()) {
            jComboListaPacientes.addItem(p.getNombre() + " (" + p.getCedula() + ")");
        }
        jComboListaPacientes.setSelectedIndex(0);
        jComboListaMedicos.removeAllItems();
        jComboListaMedicos.addItem("--Seleccionar--");
        for (Medico m : medicoController.listarOrdenadosPorNombre()) {
            jComboListaMedicos.addItem(m.getNombre() + " (" + m.getCodigoMedico() + ")");
        }
        jComboListaMedicos.setSelectedIndex(0);
        jComboListaExpedientesPacientes.removeAllItems();
        jComboListaExpedientesPacientes.addItem("--Seleccionar--");
        for (Paciente p : pacienteController.listarOrdenadosPorNombre()) {
            jComboListaExpedientesPacientes.addItem(p.getNombre() + " (" + p.getCedula() + ")");
        }
        jComboListaExpedientesPacientes.setSelectedIndex(0);
    }

    private void refrescarDashboard() {
        try {
            // Citas de hoy
            java.time.LocalDate hoy = clinica.util.DateTimeUtil.hoy();
            int citasHoy = citaController.listarPorFecha(hoy).size();
            lblNumerosCitasHoy.setText(String.valueOf(citasHoy));
            // Pacientes totales
            int totalPacientes = pacienteController.listar().size();
            lblNumerosPacientesTotales.setText(String.valueOf(totalPacientes));
            // Médicos activos ahora
            int activos = 0;
            for (Medico m : medicoController.listar()) {
                if (clinica.util.DateTimeUtil.medicoActivoAhora(m)) {
                    activos++;
                }
            }
            lblMedicosActivos.setText(String.valueOf(activos));
        } catch (Exception ignored) {
        }
    }

    //===========================================================
    //====metodo para interactuar con las tablas, seleccionar y demás=========
    private void instalarBindingsSeleccionTablas() {
        // Pacientes: clic en fila rellena el formulario
        tablaPaciente.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tablaPaciente.getSelectedRow();
            if (row >= 0) {
                String cedula = String.valueOf(tablaPaciente.getValueAt(row, 0));
                Paciente p = pacienteController.buscarPorCedula(cedula);
                if (p != null) {
                    cedulaPacienteSeleccionada = p.getCedula();
                    textCedulaPaciente.setText(p.getCedula());
                    textNombrePaciente.setText(p.getNombre());
                    textCorreoPaciente.setText(p.getCorreo());
                    textTelefonoPaciente.setText(p.getTelefono());
                    jSpinnerEdadPaciente.setValue(p.getEdad());
                }
            }
        });

        tablaMedico.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tablaMedico.getSelectedRow();
            if (row >= 0) {
                String codigo = String.valueOf(tablaMedico.getValueAt(row, 1)); // columna Código
                Medico m = medicoController.buscarPorCodigo(codigo);
                if (m != null) {
                    codigoMedicoSeleccionado = m.getCodigoMedico();
                    textCedulaMedico.setText(m.getCedula());
                    textNombreMedico.setText(m.getNombre());
                    textCodigoMedico.setText(m.getCodigoMedico());
                    seleccionarItemCombo(cboEspecialidadMedico, m.getEspecialidad());
                    textCorreoMedico.setText(m.getCorreo());
                    textTelefonoMedico.setText(m.getTelefono());
                }
            }
        });

        tablaCitas.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tablaCitas.getSelectedRow();
            if (row >= 0) {
                String id = String.valueOf(tablaCitas.getValueAt(row, 0));
                Cita c = citaController.buscarPorId(id);
                if (c != null) {
                    textIdCita.setText(c.getIdCita());
                    String labelPac = c.getPaciente().getNombre() + " (" + c.getPaciente().getCedula() + ")";
                    String labelMed = c.getMedico().getNombre() + " (" + c.getMedico().getCodigoMedico() + ")";
                    seleccionarItemCombo(jComboListaPacientes, labelPac);
                    seleccionarItemCombo(jComboListaMedicos, labelMed);
                    jFormattedTextField1.setText(c.getFecha());
                    jComboHoraCita.setSelectedItem(c.getHora());
                    jCheckCitaActiva.setSelected(Boolean.TRUE.equals(c.getEstaActiva()));
                    if (Boolean.FALSE.equals(c.getEstaActiva())) {
                        jCheckCitaActiva.setEnabled(false);
                        jComboListaPacientes.setEnabled(false);
                        jComboListaMedicos.setEnabled(false);
                        jFormattedTextField1.setEnabled(false);
                        jComboHoraCita.setEnabled(false);
                        textDiagnostico.setEnabled(false);
                        textObservaciones.setEnabled(false);
                        btnGuardarCita.setEnabled(false);
                        showStatusMessage("Cita cancelada: no se puede editar ni reactivar", MessageType.WARNING);
                    } else {
                        jCheckCitaActiva.setEnabled(true);
                        jComboListaPacientes.setEnabled(true);
                        jComboListaMedicos.setEnabled(true);
                        jFormattedTextField1.setEnabled(true);
                        jComboHoraCita.setEnabled(true);
                        textDiagnostico.setEnabled(true);
                        textObservaciones.setEnabled(true);
                        btnGuardarCita.setEnabled(true);
                    }
                    textDiagnostico.setText(c.getDiagnostico() == null ? "" : c.getDiagnostico());
                    textObservaciones.setText(c.getObservaciones() == null ? "" : c.getObservaciones());
                }
            }
        });
    }

    private void seleccionarItemCombo(javax.swing.JComboBox<String> combo, String label) {
        // Selección robusta: si no existe el item exacto, lo agrega y selecciona.
        // Evita fallos por diferencias de acentos/espacios o listas de especialidad no sincronizadas.
        String normalized = (label == null) ? "" : label.trim();
        if (normalized.isEmpty()) {
            if (combo.getItemCount() > 0) {
                combo.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            String it = combo.getItemAt(i);
            if (normalized.equals(it)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        // No encontrado: agregar dinámicamente y seleccionar
        combo.addItem(normalized);
        combo.setSelectedItem(normalized);
    }

    private String obtenerEspecialidadSeleccionada() {
        String sel = null;
        try {
            sel = (cboEspecialidadMedico != null) ? (String) cboEspecialidadMedico.getSelectedItem() : null;
        } catch (Exception ignored) {
        }
        return (sel != null) ? sel.trim() : "";
    }

    private void crearPacienteDesdeFormulario() {
        try {
            String cedula = textCedulaPaciente.getText();
            String nombre = textNombrePaciente.getText();
            String correo = textCorreoPaciente.getText();
            String telefono = textTelefonoPaciente.getText();
            int edad = (Integer) jSpinnerEdadPaciente.getValue();
            Expediente expediente = new Expediente(cedula, new java.util.ArrayList<>());
            Paciente p = new Paciente(edad, nombre, cedula, correo, telefono, expediente);
            pacienteController.crear(p);
            refrescarTablaPacientes();
            refrescarCombos();
            showStatusMessage("Paciente creado", MessageType.SUCCESS);
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jMenuItem1 = new javax.swing.JMenuItem();
        jPanel1 = new javax.swing.JPanel();
        bandaAzul = new javax.swing.JLabel();
        tabbedPrincipal = new javax.swing.JTabbedPane();
        panelIncio = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        lblNumerosCitasHoy = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        lblNumerosPacientesTotales = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        lblMedicosActivos = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        panelPaciente = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaPaciente = new javax.swing.JTable();
        jPanel8 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        textNombrePaciente = new javax.swing.JTextField();
        textCorreoPaciente = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jSpinnerEdadPaciente = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        btnCrearPaciente = new javax.swing.JButton();
        btnGuardarPaciente = new javax.swing.JButton();
        btnEliminarPaciente = new javax.swing.JButton();
        textCedulaPaciente = new javax.swing.JFormattedTextField();
        textTelefonoPaciente = new javax.swing.JFormattedTextField();
        imprimirReportePacientesEnOrdenAlfabetico = new javax.swing.JButton();
        panelMedico = new javax.swing.JPanel();
        jSeparator3 = new javax.swing.JSeparator();
        jPanel14 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        textNombreMedico = new javax.swing.JTextField();
        textCodigoMedico = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        btnCrearMedico = new javax.swing.JButton();
        btnGuardarMedico = new javax.swing.JButton();
        btnEliminarMedico = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        textCorreoMedico = new javax.swing.JTextField();
        btnGestionarHorarioMedico = new javax.swing.JButton();
        textCedulaMedico = new javax.swing.JFormattedTextField();
        textTelefonoMedico = new javax.swing.JFormattedTextField();
        cboEspecialidadMedico = new javax.swing.JComboBox<>();
        jScrollPane4 = new javax.swing.JScrollPane();
        tablaMedico = new javax.swing.JTable();
        imprimirMedicosPorEspecialidad = new javax.swing.JButton();
        panelCitas = new javax.swing.JPanel();
        jSeparator4 = new javax.swing.JSeparator();
        jPanel15 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        btnCrearCita = new javax.swing.JButton();
        btnGuardarCita = new javax.swing.JButton();
        btnEliminarCita = new javax.swing.JButton();
        jComboListaMedicos = new javax.swing.JComboBox<>();
        jComboListaPacientes = new javax.swing.JComboBox<>();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jLabel29 = new javax.swing.JLabel();
        jComboHoraCita = new javax.swing.JComboBox<>();
        jCheckCitaActiva = new javax.swing.JCheckBox();
        textIdCita = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        textObservaciones = new javax.swing.JTextArea();
        jScrollPane6 = new javax.swing.JScrollPane();
        textDiagnostico = new javax.swing.JTextArea();
        jScrollPane5 = new javax.swing.JScrollPane();
        tablaCitas = new javax.swing.JTable();
        ImprimirReportePorMedico = new javax.swing.JButton();
        imprimirReportePorFecha = new javax.swing.JButton();
        imprimirReportePorEstado = new javax.swing.JButton();
        panelCitas1 = new javax.swing.JPanel();
        jSeparator5 = new javax.swing.JSeparator();
        jPanel16 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jComboListaExpedientesPacientes = new javax.swing.JComboBox<>();
        textICedulaExpedientePaciente = new javax.swing.JTextField();
        btnVerHistorialExpedientePaciente = new javax.swing.JButton();
        jScrollPane9 = new javax.swing.JScrollPane();
        tablaExpediente = new javax.swing.JTable();
        verDetalleCita = new javax.swing.JButton();
        btnImprimirHistorial = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        lblMensaje = new javax.swing.JLabel();

        jLabel6.setText("jLabel6");

        jMenuItem1.setText("jMenuItem1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        bandaAzul.setBackground(new java.awt.Color(13, 71, 161));
        bandaAzul.setOpaque(true);

        tabbedPrincipal.setBackground(new java.awt.Color(30, 136, 229));
        tabbedPrincipal.setFont(new java.awt.Font("Segoe UI Emoji", 0, 14)); // NOI18N
        tabbedPrincipal.setOpaque(true);

        panelIncio.setBackground(new java.awt.Color(242, 248, 252));

        jPanel9.setBackground(new java.awt.Color(244, 246, 248));
        jPanel9.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true), "Estado de hoy", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Arial", 1, 14), new java.awt.Color(0, 0, 102))); // NOI18N
        jPanel9.setForeground(new java.awt.Color(0, 0, 102));

        lblNumerosCitasHoy.setFont(new java.awt.Font("Arial", 0, 36)); // NOI18N
        lblNumerosCitasHoy.setForeground(new java.awt.Color(0, 0, 102));
        lblNumerosCitasHoy.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNumerosCitasHoy.setText("20");

        jLabel7.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Citas programadas");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblNumerosCitasHoy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 224, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(57, 57, 57)
                .addComponent(lblNumerosCitasHoy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(77, 77, 77))
        );

        jPanel10.setBackground(new java.awt.Color(244, 246, 248));
        jPanel10.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true), "Pacientes", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Arial", 1, 14), new java.awt.Color(0, 0, 102))); // NOI18N
        jPanel10.setForeground(new java.awt.Color(0, 0, 102));

        lblNumerosPacientesTotales.setFont(new java.awt.Font("Arial", 0, 36)); // NOI18N
        lblNumerosPacientesTotales.setForeground(new java.awt.Color(0, 0, 102));
        lblNumerosPacientesTotales.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNumerosPacientesTotales.setText("654");

        jLabel8.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Registros totales");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblNumerosPacientesTotales, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE)
            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(lblNumerosPacientesTotales, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(73, 73, 73))
        );

        jPanel11.setBackground(new java.awt.Color(244, 246, 248));
        jPanel11.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true), "Médicos", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Arial", 1, 14), new java.awt.Color(0, 0, 102))); // NOI18N
        jPanel11.setForeground(new java.awt.Color(0, 0, 102));

        lblMedicosActivos.setFont(new java.awt.Font("Arial", 0, 36)); // NOI18N
        lblMedicosActivos.setForeground(new java.awt.Color(0, 0, 102));
        lblMedicosActivos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMedicosActivos.setText("12");

        jLabel9.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Disponibles");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblMedicosActivos, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE)
            .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(lblMedicosActivos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(73, 73, 73))
        );

        jLabel11.setFont(new java.awt.Font("Monotype Corsiva", 0, 48)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 153, 255));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/simbolo.png"))); // NOI18N

        jLabel12.setFont(new java.awt.Font("Monotype Corsiva", 1, 48)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(212, 175, 55));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("BioCare Center");

        javax.swing.GroupLayout panelIncioLayout = new javax.swing.GroupLayout(panelIncio);
        panelIncio.setLayout(panelIncioLayout);
        panelIncioLayout.setHorizontalGroup(
            panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIncioLayout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(50, 50, 50)
                .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(54, 54, 54)
                .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(43, 43, 43))
            .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelIncioLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        panelIncioLayout.setVerticalGroup(
            panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIncioLayout.createSequentialGroup()
                .addGroup(panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelIncioLayout.createSequentialGroup()
                        .addGap(135, 135, 135)
                        .addGroup(panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelIncioLayout.createSequentialGroup()
                        .addGap(134, 134, 134)
                        .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(26, 26, 26)
                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(15, 15, 15))
            .addGroup(panelIncioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelIncioLayout.createSequentialGroup()
                    .addGap(48, 48, 48)
                    .addComponent(jLabel12)
                    .addContainerGap(382, Short.MAX_VALUE)))
        );

        tabbedPrincipal.addTab(" Inicio", new javax.swing.ImageIcon(getClass().getResource("/resources/inicio.png")), panelIncio); // NOI18N

        panelPaciente.setBackground(new java.awt.Color(242, 248, 252));

        jSeparator1.setBackground(new java.awt.Color(204, 204, 204));
        jSeparator1.setOpaque(true);

        tablaPaciente.setAutoCreateRowSorter(true);
        tablaPaciente.setBorder(new javax.swing.border.MatteBorder(null));
        tablaPaciente.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tablaPaciente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Cédula", "Nombre", "Edad", "Télefono", "Correo"
            }
        ));
        tablaPaciente.setFillsViewportHeight(true);
        tablaPaciente.setShowGrid(false);
        jScrollPane2.setViewportView(tablaPaciente);

        jPanel8.setBackground(new java.awt.Color(244, 246, 248));
        jPanel8.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true))));

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Cédula");

        jLabel2.setBackground(new java.awt.Color(0, 0, 0));
        jLabel2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Nombre");

        jLabel3.setBackground(new java.awt.Color(0, 0, 0));
        jLabel3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Correo");

        jLabel4.setBackground(new java.awt.Color(0, 0, 0));
        jLabel4.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Teléfono");

        jSpinnerEdadPaciente.setModel(new javax.swing.SpinnerNumberModel(0, 0, 110, 1));

        jLabel5.setBackground(new java.awt.Color(0, 0, 0));
        jLabel5.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Edad");

        btnCrearPaciente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCrearPaciente.setText("Crear");
        btnCrearPaciente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearPacienteActionPerformed(evt);
            }
        });

        btnGuardarPaciente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardarPaciente.setText("Guardar");
        btnGuardarPaciente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarPacienteActionPerformed(evt);
            }
        });

        btnEliminarPaciente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarPaciente.setText("Eliminar");
        btnEliminarPaciente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarPacienteActionPerformed(evt);
            }
        });

        try {
            textCedulaPaciente.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("#0###0###")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        try {
            textTelefonoPaciente.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("########")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(50, 50, 50))
                                .addGroup(jPanel8Layout.createSequentialGroup()
                                    .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(21, 21, 21)))
                            .addGroup(jPanel8Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(21, 21, 21)))
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(textTelefonoPaciente)
                            .addComponent(textCorreoPaciente)
                            .addComponent(textNombrePaciente, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(textCedulaPaciente, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnCrearPaciente, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE))
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel8Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 13, Short.MAX_VALUE)
                                .addComponent(btnGuardarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnEliminarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel8Layout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(jSpinnerEdadPaciente)))))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(textCedulaPaciente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(textNombrePaciente)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(textCorreoPaciente)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(textTelefonoPaciente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jSpinnerEdadPaciente)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCrearPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(209, 209, 209))
        );

        imprimirReportePacientesEnOrdenAlfabetico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        imprimirReportePacientesEnOrdenAlfabetico.setText("Reporte general de pacientes en orden alfabético");
        imprimirReportePacientesEnOrdenAlfabetico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                imprimirReportePacientesEnOrdenAlfabeticoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelPacienteLayout = new javax.swing.GroupLayout(panelPaciente);
        panelPaciente.setLayout(panelPacienteLayout);
        panelPacienteLayout.setHorizontalGroup(
            panelPacienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPacienteLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelPacienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 505, Short.MAX_VALUE)
                    .addComponent(imprimirReportePacientesEnOrdenAlfabetico, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelPacienteLayout.setVerticalGroup(
            panelPacienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(panelPacienteLayout.createSequentialGroup()
                .addGroup(panelPacienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPacienteLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelPacienteLayout.createSequentialGroup()
                        .addComponent(jScrollPane2)
                        .addGap(18, 18, 18)
                        .addComponent(imprimirReportePacientesEnOrdenAlfabetico)))
                .addGap(20, 20, 20))
        );

        tabbedPrincipal.addTab(" Pacientes", new javax.swing.ImageIcon(getClass().getResource("/resources/paciente.png")), panelPaciente); // NOI18N

        panelMedico.setBackground(new java.awt.Color(242, 248, 252));

        jSeparator3.setBackground(new java.awt.Color(204, 204, 204));
        jSeparator3.setOpaque(true);

        jPanel14.setBackground(new java.awt.Color(244, 246, 248));
        jPanel14.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true))));
        jPanel14.setPreferredSize(new java.awt.Dimension(314, 311));

        jLabel13.setBackground(new java.awt.Color(0, 0, 0));
        jLabel13.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Cédula");

        jLabel14.setBackground(new java.awt.Color(0, 0, 0));
        jLabel14.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Nombre");

        jLabel21.setBackground(new java.awt.Color(0, 0, 0));
        jLabel21.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("Codigo");

        jLabel22.setBackground(new java.awt.Color(0, 0, 0));
        jLabel22.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(0, 0, 0));
        jLabel22.setText("Especialidad");

        jLabel23.setBackground(new java.awt.Color(0, 0, 0));
        jLabel23.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(0, 0, 0));
        jLabel23.setText("Correo");

        btnCrearMedico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCrearMedico.setText("Crear");
        btnCrearMedico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearMedicoActionPerformed(evt);
            }
        });

        btnGuardarMedico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardarMedico.setText("Guardar");
        btnGuardarMedico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarMedicoActionPerformed(evt);
            }
        });

        btnEliminarMedico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarMedico.setText("Eliminar");
        btnEliminarMedico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarMedicoActionPerformed(evt);
            }
        });

        jLabel24.setBackground(new java.awt.Color(0, 0, 0));
        jLabel24.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setText("Télefono");

        btnGestionarHorarioMedico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGestionarHorarioMedico.setText("Gestionar horario \n");
        btnGestionarHorarioMedico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGestionarHorarioMedicoActionPerformed(evt);
            }
        });

        try {
            textCedulaMedico.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("#0###0###")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        try {
            textTelefonoMedico.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("########")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        cboEspecialidadMedico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Seleccionar--", "Medicina General", "Pediatría", "Ginecología y Obstetricia", "Odontología", "Psicología", "Nutrición", "Dermatología", "Oftalmología", "Fisioterapia", "Enfermería" }));

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGestionarHorarioMedico, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addComponent(btnCrearMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnGuardarMedico, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnEliminarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(23, 23, 23))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(textCedulaMedico, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                            .addComponent(textNombreMedico)))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(23, 23, 23)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(textCorreoMedico, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(cboEspecialidadMedico, javax.swing.GroupLayout.Alignment.TRAILING, 0, 178, Short.MAX_VALUE)
                            .addComponent(textCodigoMedico)
                            .addComponent(textTelefonoMedico))))
                .addContainerGap())
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(textCedulaMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(textNombreMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(textCodigoMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22)
                    .addComponent(cboEspecialidadMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(textCorreoMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(textTelefonoMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnGestionarHorarioMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCrearMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tablaMedico.setAutoCreateRowSorter(true);
        tablaMedico.setBorder(new javax.swing.border.MatteBorder(null));
        tablaMedico.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tablaMedico.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Cédula", "Código", "Nombre", "Especialidad", "Correo", "Telefono", "Horario"
            }
        ));
        tablaMedico.setFillsViewportHeight(true);
        tablaMedico.setShowGrid(false);
        jScrollPane4.setViewportView(tablaMedico);
        if (tablaMedico.getColumnModel().getColumnCount() > 0) {
            tablaMedico.getColumnModel().getColumn(2).setResizable(false);
        }

        imprimirMedicosPorEspecialidad.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        imprimirMedicosPorEspecialidad.setText("Reporte por especialidad de médico");
        imprimirMedicosPorEspecialidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                imprimirMedicosPorEspecialidadActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelMedicoLayout = new javax.swing.GroupLayout(panelMedico);
        panelMedico.setLayout(panelMedicoLayout);
        panelMedicoLayout.setHorizontalGroup(
            panelMedicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMedicoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelMedicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 505, Short.MAX_VALUE)
                    .addComponent(imprimirMedicosPorEspecialidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelMedicoLayout.setVerticalGroup(
            panelMedicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator3, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(panelMedicoLayout.createSequentialGroup()
                .addGroup(panelMedicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMedicoLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, 444, Short.MAX_VALUE))
                    .addGroup(panelMedicoLayout.createSequentialGroup()
                        .addComponent(jScrollPane4)
                        .addGap(18, 18, 18)
                        .addComponent(imprimirMedicosPorEspecialidad)))
                .addGap(20, 20, 20))
        );

        tabbedPrincipal.addTab(" Médicos", new javax.swing.ImageIcon(getClass().getResource("/resources/medico2.png")), panelMedico); // NOI18N

        panelCitas.setBackground(new java.awt.Color(242, 248, 252));

        jSeparator4.setBackground(new java.awt.Color(204, 204, 204));
        jSeparator4.setOpaque(true);

        jPanel15.setBackground(new java.awt.Color(244, 246, 248));
        jPanel15.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true))));
        jPanel15.setPreferredSize(new java.awt.Dimension(314, 444));

        jLabel15.setBackground(new java.awt.Color(0, 0, 0));
        jLabel15.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setText("ID Cita");

        jLabel16.setBackground(new java.awt.Color(0, 0, 0));
        jLabel16.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Paciente");

        jLabel25.setBackground(new java.awt.Color(0, 0, 0));
        jLabel25.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 0, 0));
        jLabel25.setText("Médico");

        jLabel26.setBackground(new java.awt.Color(0, 0, 0));
        jLabel26.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 0, 0));
        jLabel26.setText("Fecha");

        jLabel27.setBackground(new java.awt.Color(0, 0, 0));
        jLabel27.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 0));
        jLabel27.setText("hora");

        btnCrearCita.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCrearCita.setText("Crear");
        btnCrearCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearCitaActionPerformed(evt);
            }
        });

        btnGuardarCita.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardarCita.setText("Guardar");
        btnGuardarCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarCitaActionPerformed(evt);
            }
        });

        btnEliminarCita.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarCita.setText("Eliminar");
        btnEliminarCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarCitaActionPerformed(evt);
            }
        });

        jComboListaMedicos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Seleccionar--", " " }));

        jComboListaPacientes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Seleccionar--" }));
        jComboListaPacientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboListaPacientesActionPerformed(evt);
            }
        });

        try {
            jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        jFormattedTextField1.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        jFormattedTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jFormattedTextField1ActionPerformed(evt);
            }
        });

        jLabel29.setBackground(new java.awt.Color(0, 0, 0));
        jLabel29.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 0, 0));
        jLabel29.setText("(DD/MM/AA)");

        jComboHoraCita.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--s--", "8:00", "9:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00" }));

        jCheckCitaActiva.setText("Atendida");
        jCheckCitaActiva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckCitaActivaActionPerformed(evt);
            }
        });

        textIdCita.setEnabled(false);

        jLabel28.setBackground(new java.awt.Color(0, 0, 0));
        jLabel28.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 0, 0));
        jLabel28.setText("Diagnostico");

        jLabel30.setBackground(new java.awt.Color(0, 0, 0));
        jLabel30.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(0, 0, 0));
        jLabel30.setText("Observaciones");

        textObservaciones.setColumns(20);
        textObservaciones.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        textObservaciones.setRows(5);
        jScrollPane3.setViewportView(textObservaciones);

        textDiagnostico.setColumns(20);
        textDiagnostico.setFont(new java.awt.Font("Arial", 0, 10)); // NOI18N
        textDiagnostico.setRows(5);
        jScrollPane6.setViewportView(textDiagnostico);

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboListaPacientes, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(textIdCita)))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel15Layout.createSequentialGroup()
                                .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jComboHoraCita, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCheckCitaActiva, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane6)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel30)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(btnCrearCita, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnGuardarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnEliminarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jComboListaMedicos, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(textIdCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jComboListaPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jComboListaMedicos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel26)
                        .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27)
                    .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jComboHoraCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jCheckCitaActiva)))
                .addGap(6, 6, 6)
                .addComponent(jLabel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3)
                .addComponent(jScrollPane6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3)
                .addGap(29, 29, 29)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCrearCita, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminarCita, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        tablaCitas.setAutoCreateRowSorter(true);
        tablaCitas.setBorder(new javax.swing.border.MatteBorder(null));
        tablaCitas.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tablaCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID Cita", "Paciente", "Médico", "Fecha", "Hora", "Estado"
            }
        ));
        tablaCitas.setFillsViewportHeight(true);
        tablaCitas.setPreferredSize(new java.awt.Dimension(452, 448));
        tablaCitas.setShowGrid(false);
        jScrollPane5.setViewportView(tablaCitas);
        if (tablaCitas.getColumnModel().getColumnCount() > 0) {
            tablaCitas.getColumnModel().getColumn(2).setResizable(false);
        }

        ImprimirReportePorMedico.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        ImprimirReportePorMedico.setText("Reporte por medico");
        ImprimirReportePorMedico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ImprimirReportePorMedicoActionPerformed(evt);
            }
        });

        imprimirReportePorFecha.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        imprimirReportePorFecha.setText("Reporte por fecha");
        imprimirReportePorFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                imprimirReportePorFechaActionPerformed(evt);
            }
        });

        imprimirReportePorEstado.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        imprimirReportePorEstado.setText("Reporte por estado");
        imprimirReportePorEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                imprimirReportePorEstadoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelCitasLayout = new javax.swing.GroupLayout(panelCitas);
        panelCitas.setLayout(panelCitasLayout);
        panelCitasLayout.setHorizontalGroup(
            panelCitasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCitasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCitasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCitasLayout.createSequentialGroup()
                        .addComponent(ImprimirReportePorMedico, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(35, 35, 35)
                        .addComponent(imprimirReportePorFecha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(35, 35, 35)
                        .addComponent(imprimirReportePorEstado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addComponent(jScrollPane5)))
        );
        panelCitasLayout.setVerticalGroup(
            panelCitasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator4, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(panelCitasLayout.createSequentialGroup()
                .addGroup(panelCitasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCitasLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jPanel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelCitasLayout.createSequentialGroup()
                        .addComponent(jScrollPane5)
                        .addGap(18, 18, 18)
                        .addGroup(panelCitasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ImprimirReportePorMedico)
                            .addComponent(imprimirReportePorFecha)
                            .addComponent(imprimirReportePorEstado))))
                .addGap(20, 20, 20))
        );

        tabbedPrincipal.addTab(" Citas", new javax.swing.ImageIcon(getClass().getResource("/resources/cita.png")), panelCitas); // NOI18N

        panelCitas1.setBackground(new java.awt.Color(242, 248, 252));

        jSeparator5.setBackground(new java.awt.Color(204, 204, 204));
        jSeparator5.setOpaque(true);

        jPanel16.setBackground(new java.awt.Color(244, 246, 248));
        jPanel16.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true))));
        jPanel16.setPreferredSize(new java.awt.Dimension(314, 129));

        jLabel17.setBackground(new java.awt.Color(0, 0, 0));
        jLabel17.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("Paciente");

        jLabel18.setBackground(new java.awt.Color(0, 0, 0));
        jLabel18.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("Cédula");

        jComboListaExpedientesPacientes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Seleccionar--  " }));
        jComboListaExpedientesPacientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboListaExpedientesPacientesActionPerformed(evt);
            }
        });

        textICedulaExpedientePaciente.setEnabled(false);

        btnVerHistorialExpedientePaciente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnVerHistorialExpedientePaciente.setText("Ver historial");
        btnVerHistorialExpedientePaciente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerHistorialExpedientePacienteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel18))
                        .addGap(16, 16, 16)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(textICedulaExpedientePaciente)
                            .addComponent(jComboListaExpedientesPacientes, 0, 185, Short.MAX_VALUE)))
                    .addComponent(btnVerHistorialExpedientePaciente, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addComponent(jComboListaExpedientesPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel18)
                    .addComponent(textICedulaExpedientePaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnVerHistorialExpedientePaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tablaExpediente.setAutoCreateRowSorter(true);
        tablaExpediente.setBorder(new javax.swing.border.MatteBorder(null));
        tablaExpediente.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tablaExpediente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Cita", "Fecha", "Hora", "Medico", "Estado"
            }
        ));
        tablaExpediente.setFillsViewportHeight(true);
        tablaExpediente.setShowGrid(false);
        jScrollPane9.setViewportView(tablaExpediente);
        if (tablaExpediente.getColumnModel().getColumnCount() > 0) {
            tablaExpediente.getColumnModel().getColumn(2).setResizable(false);
        }

        verDetalleCita.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        verDetalleCita.setText("Ver detalles de cita");
        verDetalleCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                verDetalleCitaActionPerformed(evt);
            }
        });

        btnImprimirHistorial.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnImprimirHistorial.setText("Imprimir historial");
        btnImprimirHistorial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprimirHistorialActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelCitas1Layout = new javax.swing.GroupLayout(panelCitas1);
        panelCitas1.setLayout(panelCitas1Layout);
        panelCitas1Layout.setHorizontalGroup(
            panelCitas1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCitas1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCitas1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane9)
                    .addGroup(panelCitas1Layout.createSequentialGroup()
                        .addGap(0, 95, Short.MAX_VALUE)
                        .addComponent(verDetalleCita)
                        .addGap(37, 37, 37)
                        .addComponent(btnImprimirHistorial)
                        .addGap(0, 96, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panelCitas1Layout.setVerticalGroup(
            panelCitas1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator5, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCitas1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jPanel16, javax.swing.GroupLayout.DEFAULT_SIZE, 444, Short.MAX_VALUE)
                .addGap(20, 20, 20))
            .addGroup(panelCitas1Layout.createSequentialGroup()
                .addComponent(jScrollPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 423, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(panelCitas1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnImprimirHistorial)
                    .addComponent(verDetalleCita, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        tabbedPrincipal.addTab(" Expediente", new javax.swing.ImageIcon(getClass().getResource("/resources/expediente.png")), panelCitas1); // NOI18N

        jPanel3.setBackground(new java.awt.Color(13, 71, 161));

        lblMensaje.setBackground(new java.awt.Color(255, 255, 255));
        lblMensaje.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblMensaje.setForeground(new java.awt.Color(0, 0, 0));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMensaje.setText("ESTADO");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblMensaje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblMensaje, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(bandaAzul, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabbedPrincipal)
            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(bandaAzul, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabbedPrincipal)
                .addGap(6, 6, 6)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6))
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

    private void btnGestionarHorarioMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGestionarHorarioMedicoActionPerformed
        try {
            String codigo = textCodigoMedico.getText();
            Medico m = medicoController.buscarPorCodigo(codigo);
            if (m == null) {
                showStatusMessage("Primero cree o seleccione un médico válido (código)", MessageType.WARNING);
                return;
            }
            JD_HorarioMedico ventanaHorario = new JD_HorarioMedico(this, true, m, medicoController);
            ventanaHorario.setLocationRelativeTo(this);
            ventanaHorario.setVisible(true);
         
            refrescarTablaMedicos();
            showStatusMessage("Horario actualizado", MessageType.SUCCESS);
        } catch (Exception ex) {
            showStatusMessage("Error al gestionar horario: " + ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnGestionarHorarioMedicoActionPerformed

    private void jFormattedTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jFormattedTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jFormattedTextField1ActionPerformed

    private void jCheckCitaActivaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckCitaActivaActionPerformed

        try {
            String id = textIdCita.getText();
            Cita actual = (id == null || id.isBlank()) ? null : citaController.buscarPorId(id);
            if (actual == null) {
                return; // sin cita seleccionada
            }
            if (!jCheckCitaActiva.isSelected()) { // intento de cancelar
                if (Boolean.FALSE.equals(actual.getEstaActiva())) {
                    jCheckCitaActiva.setSelected(false);
                    showStatusMessage("Cita cancelada: no se puede editar ni reactivar", MessageType.WARNING);
                    return;
                }
                int res = javax.swing.JOptionPane.showConfirmDialog(this,
                        "Esta acción cancelará la cita y no se puede revertir. ¿Desea continuar?",
                        "Confirmar cancelación",
                        javax.swing.JOptionPane.OK_CANCEL_OPTION,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                if (res != javax.swing.JOptionPane.OK_OPTION) {
                    // Revertir selección si el usuario cancela
                    jCheckCitaActiva.setSelected(Boolean.TRUE.equals(actual.getEstaActiva()));
                }
            }
        } catch (Exception ignored) {
        }
    }//GEN-LAST:event_jCheckCitaActivaActionPerformed

    private void jComboListaPacientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboListaPacientesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboListaPacientesActionPerformed

    private void jComboListaExpedientesPacientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboListaExpedientesPacientesActionPerformed
 
        String sel = (String) jComboListaExpedientesPacientes.getSelectedItem();
        if (sel == null || "--Seleccionar--".equals(sel)) {
            textICedulaExpedientePaciente.setText("");
            return;
        }
        String cedula = sel.replaceAll(".*\\((.*)\\).*", "$1");
        textICedulaExpedientePaciente.setText(cedula);
    }//GEN-LAST:event_jComboListaExpedientesPacientesActionPerformed

    private void btnVerHistorialExpedientePacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerHistorialExpedientePacienteActionPerformed

        try {
            String sel = (String) jComboListaExpedientesPacientes.getSelectedItem();
            if (sel == null || "--Seleccionar--".equals(sel)) {
                showStatusMessage("Seleccione el paciente", MessageType.WARNING);
                return;
            }
            String cedula = sel.replaceAll(".*\\((.*)\\).*", "$1");
            Paciente p = pacienteController.buscarPorCedula(cedula);
            if (p == null) {
                showStatusMessage("Paciente no encontrado", MessageType.ERROR);
                return;
            }
    
            java.util.List<clinica.model.Cita> historial = new java.util.ArrayList<>();
            for (clinica.model.Cita c : citaController.listar()) {
                if (c.getPaciente().getCedula().equals(p.getCedula())) {
                    historial.add(c);
                }
            }
            String[] cols = {"ID Cita", "Fecha", "Hora", "Medico", "Estado"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0);
            for (clinica.model.Cita c : historial) {
                String estado = (c.getEstaActiva() == null) ? "Pendiente" : (c.getEstaActiva() ? "Atendida" : "Cancelada");
                model.addRow(new Object[]{c.getIdCita(), c.getFecha(), c.getHora(), c.getMedico().getNombre(), estado});
            }
            tablaExpediente.setModel(model);
            showStatusMessage("Historial cargado", MessageType.SUCCESS);
        } catch (Exception ex) {
            showStatusMessage("Error al cargar historial: " + ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnVerHistorialExpedientePacienteActionPerformed

    private void verDetalleCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verDetalleCitaActionPerformed
        // Abre el diálogo con los detalles de la cita seleccionada en la tablaExpediente
        try {
            int row = tablaExpediente.getSelectedRow();
            if (row < 0) {
                showStatusMessage("Seleccione una cita del historial", MessageType.WARNING);
                return;
            }
            String id = String.valueOf(tablaExpediente.getValueAt(row, 0));
            Cita c = citaController.buscarPorId(id);
            if (c == null) {
                showStatusMessage("Cita no encontrada", MessageType.ERROR);
                return;
            }
            JD_DetallesCita dlg = new JD_DetallesCita(this, true);
            dlg.setCita(c);
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        } catch (Exception ex) {
            showStatusMessage("Error al abrir detalles: " + ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_verDetalleCitaActionPerformed

    private void btnCrearPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearPacienteActionPerformed
        crearPacienteDesdeFormulario();
        refrescarDashboard();
    }//GEN-LAST:event_btnCrearPacienteActionPerformed

    private void btnGuardarPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPacienteActionPerformed
        try {
            if (cedulaPacienteSeleccionada == null || cedulaPacienteSeleccionada.isBlank()) {
                showStatusMessage("Seleccione un paciente desde la tabla para guardar cambios", MessageType.WARNING);
                return;
            }
            String cedulaNueva = textCedulaPaciente.getText();
            String nombre = textNombrePaciente.getText();
            String correo = textCorreoPaciente.getText();
            String telefono = textTelefonoPaciente.getText();
            int edad = (Integer) jSpinnerEdadPaciente.getValue();
            Paciente sel = pacienteController.buscarPorCedula(cedulaPacienteSeleccionada);
            if (sel == null) {
                showStatusMessage("No existe el paciente seleccionado", MessageType.ERROR);
                return;
            }
            Expediente expediente = sel.getExpediente();
            Paciente actualizado = new Paciente(edad, nombre, cedulaNueva, correo, telefono, expediente);
            pacienteController.actualizarCedula(cedulaPacienteSeleccionada, actualizado);
            refrescarTablaPacientes();
            refrescarCombos();
            showStatusMessage("Paciente guardado", MessageType.SUCCESS);
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnGuardarPacienteActionPerformed

    private void btnEliminarPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPacienteActionPerformed
        try {
            int selectedRow = tablaPaciente.getSelectedRow();
            String cedula = null;
            if (selectedRow >= 0) {
                cedula = String.valueOf(tablaPaciente.getValueAt(selectedRow, 0));
            }
            if (cedula == null || cedula.isBlank()) {
                cedula = textCedulaPaciente.getText();
            }
            if (cedula == null || cedula.isBlank()) {
                showStatusMessage("Seleccione un paciente para eliminar", MessageType.WARNING);
                return;
            }
            int res = javax.swing.JOptionPane.showConfirmDialog(this,
                    "¿Desea eliminar definitivamente el paciente " + cedula + "?",
                    "Confirmar eliminación",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            if (res != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            pacienteController.eliminarPorCedula(cedula);
            refrescarTablaPacientes();
            refrescarCombos();
            showStatusMessage("Paciente eliminado", MessageType.SUCCESS);
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnEliminarPacienteActionPerformed

    private void btnCrearMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearMedicoActionPerformed
        try {
            String cedula = textCedulaMedico.getText();
            String nombre = textNombreMedico.getText();
            String codigo = textCodigoMedico.getText();
            String especialidad = obtenerEspecialidadSeleccionada();
            if (especialidad == null || especialidad.isBlank() || "--Seleccionar--".equals(especialidad)) {
                showStatusMessage("Seleccione la especialidad", MessageType.WARNING);
                return;
            }
            String correo = textCorreoMedico.getText();
            String telefono = textTelefonoMedico.getText();
            // horario vacío 10x6
            String[][] horario = new String[10][6];
            Medico m = new Medico(codigo, especialidad, horario, nombre, cedula, correo, telefono);
            medicoController.crear(m);
            refrescarTablaMedicos();
            refrescarCombos();
            showStatusMessage("Médico creado", MessageType.SUCCESS);
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnCrearMedicoActionPerformed

    private void btnGuardarMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarMedicoActionPerformed

        try {
            if (codigoMedicoSeleccionado == null || codigoMedicoSeleccionado.isBlank()) {
                showStatusMessage("Seleccione un médico desde la tabla para guardar cambios", MessageType.WARNING);
                return;
            }
            String codigoNuevo = textCodigoMedico.getText();
            String cedula = textCedulaMedico.getText();
            String nombre = textNombreMedico.getText();
            String especialidad = obtenerEspecialidadSeleccionada();
            if (especialidad == null || especialidad.isBlank() || "--Seleccionar--".equals(especialidad)) {
                showStatusMessage("Seleccione la especialidad", MessageType.WARNING);
                return;
            }
            String correo = textCorreoMedico.getText();
            String telefono = textTelefonoMedico.getText();
            Medico existente = medicoController.buscarPorCodigo(codigoMedicoSeleccionado);
            if (existente == null) {
                showStatusMessage("No existe el médico seleccionado", MessageType.ERROR);
                return;
            }
            String[][] horario = existente.getHorario();
            Medico actualizado = new Medico(codigoNuevo, especialidad, horario, nombre, cedula, correo, telefono);
            medicoController.actualizarCodigoYCedula(codigoMedicoSeleccionado, actualizado);
            refrescarTablaMedicos();
            refrescarCombos();
            showStatusMessage("Médico guardado", MessageType.SUCCESS);
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnGuardarMedicoActionPerformed

    private void btnEliminarMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarMedicoActionPerformed
        try {
            int selectedRow = tablaMedico.getSelectedRow();
            String codigo = null;
            if (selectedRow >= 0) {
                codigo = String.valueOf(tablaMedico.getValueAt(selectedRow, 1)); // columna Código
            }
            if (codigo == null || codigo.isBlank()) {
                codigo = textCodigoMedico.getText();
            }
            if (codigo == null || codigo.isBlank()) {
                showStatusMessage("Seleccione un médico para eliminar", MessageType.WARNING);
                return;
            }
            int res = javax.swing.JOptionPane.showConfirmDialog(this,
                    "¿Desea eliminar definitivamente el médico " + codigo + "?",
                    "Confirmar eliminación",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            if (res != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            medicoController.eliminarPorCodigo(codigo);
            refrescarTablaMedicos();
            refrescarCombos();
            showStatusMessage("Médico eliminado", MessageType.SUCCESS);
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnEliminarMedicoActionPerformed

    private void btnCrearCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearCitaActionPerformed
        try {
            String pacienteLabel = (String) jComboListaPacientes.getSelectedItem();
            String medicoLabel = (String) jComboListaMedicos.getSelectedItem();
            String fecha = jFormattedTextField1.getText();
            String hora = (String) jComboHoraCita.getSelectedItem();
            if (pacienteLabel == null || "--Seleccionar--".equals(pacienteLabel)) {
                showStatusMessage("Seleccione el paciente", MessageType.WARNING);
                return;
            }
            if (medicoLabel == null || "--Seleccionar--".equals(medicoLabel)) {
                showStatusMessage("Seleccione el médico", MessageType.WARNING);
                return;
            }
            if (hora == null || "--s--".equals(hora)) {
                showStatusMessage("Seleccione la hora", MessageType.WARNING);
                return;
            }

            String cedula = pacienteLabel.replaceAll(".*\\((.*)\\).*", "$1");
            String codigoMedico = medicoLabel.replaceAll(".*\\((.*)\\).*", "$1");
            Paciente p = pacienteController.buscarPorCedula(cedula);
            Medico m = medicoController.buscarPorCodigo(codigoMedico);
            Cita cita = citaController.crearCita(m, p, fecha, hora);
            textIdCita.setText(cita.getIdCita());
            jCheckCitaActiva.setSelected(false);
            jCheckCitaActiva.setEnabled(true);
            textDiagnostico.setEnabled(true);
            textObservaciones.setEnabled(true);
            btnGuardarCita.setEnabled(true);
            showStatusMessage("Cita creada", MessageType.SUCCESS);
            refrescarTablaCitas();
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnCrearCitaActionPerformed

    private void btnGuardarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarCitaActionPerformed
        try {
            String id = textIdCita.getText();
            String fecha = jFormattedTextField1.getText();
            String hora = (String) jComboHoraCita.getSelectedItem();
            if (hora == null || "--s--".equals(hora)) {
                showStatusMessage("Seleccione la hora", MessageType.WARNING);
                return;
            }
            Cita actual = citaController.buscarPorId(id);
            if (actual == null) {
                showStatusMessage("Seleccione una cita válida", MessageType.WARNING);
                return;
            }
            // Mapear estado según checkbox y confirmar cancelación si aplica
            Boolean nuevaActiva;
            if (jCheckCitaActiva.isSelected()) {
                nuevaActiva = Boolean.TRUE; // Atendida
            } else {
                if (Boolean.FALSE.equals(actual.getEstaActiva())) {
                    showStatusMessage("Cita cancelada: no se puede editar ni reactivar", MessageType.ERROR);
                    return;
                }
                int res = javax.swing.JOptionPane.showConfirmDialog(this,
                        "Esta acción cancelará la cita y no se puede revertir. ¿Desea continuar?",
                        "Confirmar cancelación",
                        javax.swing.JOptionPane.OK_CANCEL_OPTION,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                if (res == javax.swing.JOptionPane.OK_OPTION) {
                    nuevaActiva = Boolean.FALSE; // Cancelada
                } else {
                    jCheckCitaActiva.setSelected(Boolean.TRUE.equals(actual.getEstaActiva()));
                    nuevaActiva = actual.getEstaActiva();
                }
            }
            String diagnostico = textDiagnostico.getText();
            String observaciones = textObservaciones.getText();
            citaController.modificarCita(id, fecha, hora, nuevaActiva, diagnostico, observaciones);
            showStatusMessage("Cita guardada", MessageType.SUCCESS);
            refrescarTablaCitas();
            refrescarDashboard();
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnGuardarCitaActionPerformed

    private void btnEliminarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCitaActionPerformed
        try {
            int selectedRow = tablaCitas.getSelectedRow();
            String id = null;
            if (selectedRow >= 0) {
                id = String.valueOf(tablaCitas.getValueAt(selectedRow, 0));
            }
            if (id == null || id.isBlank()) {
                id = textIdCita.getText();
            }
            if (id == null || id.isBlank()) {
                showStatusMessage("Seleccione una cita para eliminar", MessageType.WARNING);
                return;
            }
            int res = javax.swing.JOptionPane.showConfirmDialog(this,
                    "¿Desea eliminar definitivamente la cita " + id + "?",
                    "Confirmar eliminación",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            if (res != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            citaController.eliminarCita(id);
            refrescarTablaCitas();
            refrescarDashboard();
            showStatusMessage("Cita eliminada", MessageType.SUCCESS);
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_btnEliminarCitaActionPerformed

    private void btnImprimirHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirHistorialActionPerformed
        String cedula = textICedulaExpedientePaciente.getText();
        String titulo = (cedula == null || cedula.isBlank()) ? "Historial de paciente" : ("Historial de paciente " + cedula);
        boolean ok = PrintUtil.printTable(tablaExpediente, titulo, titulo);
        if (ok) {
            showStatusMessage("Historial enviado a impresión", MessageType.SUCCESS);
        } else {
            showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
        }
    }//GEN-LAST:event_btnImprimirHistorialActionPerformed

    private void ImprimirReportePorMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ImprimirReportePorMedicoActionPerformed
        try {
            String seleccionado = null;
            try {
                seleccionado = (String) jComboListaMedicos.getSelectedItem();
            } catch (Exception ignored) {
            }
            if (seleccionado == null || seleccionado.isBlank() || seleccionado.startsWith("--")) {
                showStatusMessage("Seleccione un médico para generar el reporte", MessageType.WARNING);
                return;
            }

            String codigoMedico = null;
            int idx1 = seleccionado.lastIndexOf('(');
            int idx2 = seleccionado.lastIndexOf(')');
            if (idx1 >= 0 && idx2 > idx1) {
                codigoMedico = seleccionado.substring(idx1 + 1, idx2).trim();
            }
            if (codigoMedico == null || codigoMedico.isBlank()) {
                showStatusMessage("No se pudo determinar el código del médico", MessageType.ERROR);
                return;
            }

            java.util.List<Cita> citas = citaController.listarPorMedico(codigoMedico);
            if (citas.isEmpty()) {
                showStatusMessage("El médico seleccionado no tiene citas registradas", MessageType.WARNING);
                return;
            }

            String[] cols = {"ID Cita", "Paciente", "Médico", "Fecha", "Hora", "Estado"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            // Fila de encabezado visible dentro de los datos
            model.addRow(cols);
            for (Cita c : citas) {
                String estado = (c.getEstaActiva() == null) ? "Pendiente" : (c.getEstaActiva() ? "Atendida" : "Cancelada");
                model.addRow(new Object[]{
                    c.getIdCita(),
                    c.getPaciente() != null ? c.getPaciente().getNombre() : "",
                    c.getMedico() != null ? c.getMedico().getNombre() : "",
                    c.getFecha(),
                    c.getHora(),
                    estado
                });
            }
            javax.swing.JTable tablaReporte = new javax.swing.JTable(model);
            tablaReporte.setTableHeader(null); // evitamos doble encabezado, usamos la primera fila
            String jobName = "Reporte de citas por medico (" + codigoMedico + ")";
            boolean ok = PrintUtil.printTable(tablaReporte, "Citas por médico", jobName);
            if (ok) {
                showStatusMessage("Reporte de citas por médico enviado a impresión", MessageType.SUCCESS);
            } else {
                showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
            }
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_ImprimirReportePorMedicoActionPerformed

    private void imprimirReportePorFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_imprimirReportePorFechaActionPerformed
        try {
            String fecha = jFormattedTextField1.getText();
            if (fecha == null || fecha.isBlank()) {
                showStatusMessage("Indique una fecha válida para el reporte", MessageType.WARNING);
                return;
            }

            java.util.List<Cita> citas = citaController.listarPorFecha(fecha);
            if (citas.isEmpty()) {
                showStatusMessage("No hay citas para la fecha indicada", MessageType.WARNING);
                return;
            }

            String[] cols = {"ID Cita", "Paciente", "Médico", "Fecha", "Hora", "Estado"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.addRow(cols);
            for (Cita c : citas) {
                String estado = (c.getEstaActiva() == null) ? "Pendiente" : (c.getEstaActiva() ? "Atendida" : "Cancelada");
                model.addRow(new Object[]{
                    c.getIdCita(),
                    c.getPaciente() != null ? c.getPaciente().getNombre() : "",
                    c.getMedico() != null ? c.getMedico().getNombre() : "",
                    c.getFecha(),
                    c.getHora(),
                    estado
                });
            }
            javax.swing.JTable tablaReporte = new javax.swing.JTable(model);
            tablaReporte.setTableHeader(null);
            String jobName = "Reporte de citas por fecha (" + fecha + ")";
            boolean ok = PrintUtil.printTable(tablaReporte, "Citas programadas para " + fecha, jobName);
            if (ok) {
                showStatusMessage("Reporte de citas por fecha enviado a impresión", MessageType.SUCCESS);
            } else {
                showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
            }
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_imprimirReportePorFechaActionPerformed

    private void imprimirReportePorEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_imprimirReportePorEstadoActionPerformed
        try {
            java.util.List<Cita> citas = new java.util.ArrayList<>(citaController.listar());
            if (citas.isEmpty()) {
                showStatusMessage("No hay citas para generar el reporte", MessageType.WARNING);
                return;
            }

            // Orden personalizado: Pendiente, Cancelada, Atendida
            citas.sort(java.util.Comparator.comparingInt(c -> {
                Boolean act = c.getEstaActiva();
                if (act == null) {
                    return 0; // Pendiente
                }
                return act ? 2 : 1; // Cancelada (false) primero que Atendida (true)
            }));

            String[] cols = {"ID Cita", "Paciente", "Médico", "Fecha", "Hora", "Estado"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.addRow(cols);
            for (Cita c : citas) {
                String estado = (c.getEstaActiva() == null) ? "Pendiente" : (c.getEstaActiva() ? "Atendida" : "Cancelada");
                model.addRow(new Object[]{
                    c.getIdCita(),
                    c.getPaciente() != null ? c.getPaciente().getNombre() : "",
                    c.getMedico() != null ? c.getMedico().getNombre() : "",
                    c.getFecha(),
                    c.getHora(),
                    estado
                });
            }

            javax.swing.JTable tablaReporte = new javax.swing.JTable(model) {
                @Override
                public java.awt.Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                    java.awt.Component comp = super.prepareRenderer(renderer, row, column);
                    if (row == 0) {
                        // fila de encabezado "manual"
                        comp.setFont(comp.getFont().deriveFont(java.awt.Font.BOLD));
                        comp.setBackground(new java.awt.Color(224, 224, 224));
                        comp.setForeground(java.awt.Color.BLACK);
                        return comp;
                    }
                    int modelRow = convertRowIndexToModel(row);
                    String est = String.valueOf(getModel().getValueAt(modelRow, 5));
                    java.awt.Color bg;
                    java.awt.Color fg;
                    switch (est) {
                        case "Cancelada" -> {
                            bg = new java.awt.Color(204, 51, 51); // rojo
                            fg = java.awt.Color.WHITE;
                        }
                        case "Atendida" -> {
                            bg = new java.awt.Color(46, 125, 50); // verde
                            fg = java.awt.Color.WHITE;
                        }
                        default -> {
                            bg = new java.awt.Color(255, 204, 51); // amarillo (Pendiente u otros)
                            fg = java.awt.Color.BLACK;
                        }
                    }
                    comp.setBackground(bg);
                    comp.setForeground(fg);
                    return comp;
                }
            };
            tablaReporte.setTableHeader(null);

            String jobName = "Reporte de citas por estado";
            boolean ok = PrintUtil.printTable(tablaReporte, "Citas por estado", jobName);
            if (ok) {
                showStatusMessage("Reporte de citas por estado enviado a impresión", MessageType.SUCCESS);
            } else {
                showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
            }
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_imprimirReportePorEstadoActionPerformed

    private void imprimirMedicosPorEspecialidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_imprimirMedicosPorEspecialidadActionPerformed
        try {
            String especialidad = obtenerEspecialidadSeleccionada();
            if (especialidad == null || especialidad.isBlank() || especialidad.startsWith("--")) {
                showStatusMessage("Seleccione una especialidad para generar el reporte", MessageType.WARNING);
                return;
            }

            java.util.List<Medico> medicosEsp = medicoController.listarPorEspecialidad(especialidad);
            if (medicosEsp.isEmpty()) {
                showStatusMessage("No hay médicos para la especialidad seleccionada", MessageType.WARNING);
                return;
            }

            String[] cols = {"Cédula", "Código", "Nombre", "Especialidad", "Correo", "Telefono", "Horario"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.addRow(cols);
            for (Medico m : medicosEsp) {
                String horarioResumen = (m.getHorario() != null) ? "Definido" : "Sin definir";
                model.addRow(new Object[]{
                    m.getCedula(),
                    m.getCodigoMedico(),
                    m.getNombre(),
                    m.getEspecialidad(),
                    m.getCorreo(),
                    m.getTelefono(),
                    horarioResumen
                });
            }
            javax.swing.JTable tablaReporte = new javax.swing.JTable(model);
            tablaReporte.setTableHeader(null);
            String jobName = "Reporte de especialidad (" + especialidad + ")";
            boolean ok = PrintUtil.printTable(tablaReporte, "Médicos de la especialidad " + especialidad, jobName);
            if (ok) {
                showStatusMessage("Reporte de médicos por especialidad enviado a impresión", MessageType.SUCCESS);
            } else {
                showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
            }
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_imprimirMedicosPorEspecialidadActionPerformed

    private void imprimirReportePacientesEnOrdenAlfabeticoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_imprimirReportePacientesEnOrdenAlfabeticoActionPerformed
        try {
            java.util.List<Paciente> pacientesOrdenados = pacienteController.listarOrdenadosPorNombre();
            if (pacientesOrdenados.isEmpty()) {
                showStatusMessage("No hay pacientes para generar el reporte", MessageType.WARNING);
                return;
            }

            String[] cols = {"Cédula", "Nombre", "Edad", "Télefono", "Correo"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.addRow(cols);
            for (Paciente p : pacientesOrdenados) {
                model.addRow(new Object[]{
                    p.getCedula(),
                    p.getNombre(),
                    p.getEdad(),
                    p.getTelefono(),
                    p.getCorreo()
                });
            }
            javax.swing.JTable tablaReporte = new javax.swing.JTable(model);
            tablaReporte.setTableHeader(null);
            String jobName = "Reporte de pacientes en orden alfabetico";
            boolean ok = PrintUtil.printTable(tablaReporte, "Pacientes en orden alfabético", jobName);
            if (ok) {
                showStatusMessage("Reporte general de pacientes enviado a impresión", MessageType.SUCCESS);
            } else {
                showStatusMessage("No se pudo imprimir o se canceló", MessageType.WARNING);
            }
        } catch (Exception ex) {
            showStatusMessage(ex.getMessage(), MessageType.ERROR);
        }
    }//GEN-LAST:event_imprimirReportePacientesEnOrdenAlfabeticoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new GUIMain().setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ImprimirReportePorMedico;
    private javax.swing.JLabel bandaAzul;
    private javax.swing.JButton btnCrearCita;
    private javax.swing.JButton btnCrearMedico;
    private javax.swing.JButton btnCrearPaciente;
    private javax.swing.JButton btnEliminarCita;
    private javax.swing.JButton btnEliminarMedico;
    private javax.swing.JButton btnEliminarPaciente;
    private javax.swing.JButton btnGestionarHorarioMedico;
    private javax.swing.JButton btnGuardarCita;
    private javax.swing.JButton btnGuardarMedico;
    private javax.swing.JButton btnGuardarPaciente;
    private javax.swing.JButton btnImprimirHistorial;
    private javax.swing.JButton btnVerHistorialExpedientePaciente;
    private javax.swing.JComboBox<String> cboEspecialidadMedico;
    private javax.swing.JButton imprimirMedicosPorEspecialidad;
    private javax.swing.JButton imprimirReportePacientesEnOrdenAlfabetico;
    private javax.swing.JButton imprimirReportePorEstado;
    private javax.swing.JButton imprimirReportePorFecha;
    private javax.swing.JCheckBox jCheckCitaActiva;
    private javax.swing.JComboBox<String> jComboHoraCita;
    private javax.swing.JComboBox<String> jComboListaExpedientesPacientes;
    private javax.swing.JComboBox<String> jComboListaMedicos;
    private javax.swing.JComboBox<String> jComboListaPacientes;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSpinner jSpinnerEdadPaciente;
    private javax.swing.JLabel lblMedicosActivos;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblNumerosCitasHoy;
    private javax.swing.JLabel lblNumerosPacientesTotales;
    private javax.swing.JPanel panelCitas;
    private javax.swing.JPanel panelCitas1;
    private javax.swing.JPanel panelIncio;
    private javax.swing.JPanel panelMedico;
    private javax.swing.JPanel panelPaciente;
    private javax.swing.JTabbedPane tabbedPrincipal;
    private javax.swing.JTable tablaCitas;
    private javax.swing.JTable tablaExpediente;
    private javax.swing.JTable tablaMedico;
    private javax.swing.JTable tablaPaciente;
    private javax.swing.JFormattedTextField textCedulaMedico;
    private javax.swing.JFormattedTextField textCedulaPaciente;
    private javax.swing.JTextField textCodigoMedico;
    private javax.swing.JTextField textCorreoMedico;
    private javax.swing.JTextField textCorreoPaciente;
    private javax.swing.JTextArea textDiagnostico;
    private javax.swing.JTextField textICedulaExpedientePaciente;
    private javax.swing.JTextField textIdCita;
    private javax.swing.JTextField textNombreMedico;
    private javax.swing.JTextField textNombrePaciente;
    private javax.swing.JTextArea textObservaciones;
    private javax.swing.JFormattedTextField textTelefonoMedico;
    private javax.swing.JFormattedTextField textTelefonoPaciente;
    private javax.swing.JButton verDetalleCita;
    // End of variables declaration//GEN-END:variables
}
