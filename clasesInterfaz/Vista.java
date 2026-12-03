package clasesInterfaz;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class Vista extends JFrame {
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JTextArea txtEstadoHash;

    private final JButton btnAgregar;
    private final JButton btnBuscar;
    private final JButton btnVerTodos;
    private final JButton btnEditar;
    private final JButton btnEliminar;
    private final JButton btnCargarArchivo;
    private final JButton btnGuardarArchivo;

    public Vista() {
        setTitle("Inventario");
        setSize(900, 620);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior: Tabla de productos
        String[] columnas = { "Nombre", "Categoría", "Precio" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(25);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Productos"));

        // Panel inferior: Cuadro de texto con el estado de la tabla hash
        txtEstadoHash = new JTextArea();
        txtEstadoHash.setEditable(false);
        txtEstadoHash.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtEstadoHash.setMargin(new Insets(6, 8, 6, 8));
        JScrollPane scrollEstado = new JScrollPane(txtEstadoHash);
        scrollEstado.setBorder(BorderFactory.createTitledBorder("Estado de la Tabla Hash"));

        JSplitPane panelCentral = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTabla, scrollEstado);
        panelCentral.setResizeWeight(0.5);
        panelCentral.setDividerLocation(250);
        add(panelCentral, BorderLayout.CENTER);

        // Barra de herramientas lateral derecha
        JPanel barraDerecha = new JPanel();
        barraDerecha.setLayout(new BoxLayout(barraDerecha, BoxLayout.Y_AXIS));
        barraDerecha.setPreferredSize(new Dimension(170, 0));

        btnAgregar = crearBoton("Agregar");
        btnBuscar = crearBoton("Buscar");
        btnVerTodos = crearBoton("Ver todos");
        btnEditar = crearBoton("Editar");
        btnEliminar = crearBoton("Eliminar");
        btnCargarArchivo = crearBoton("Cargar archivo");
        btnCargarArchivo.setToolTipText("Formato por línea: nombre,categoria,precio (CSV o TXT)");
        btnGuardarArchivo = crearBoton("Guardar archivo");
        btnGuardarArchivo.setToolTipText("Guarda los productos actuales en un archivo CSV o TXT");

        barraDerecha.add(btnAgregar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnBuscar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnVerTodos);
        barraDerecha.add(Box.createVerticalStrut(20));
        barraDerecha.add(btnEditar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnEliminar);
        barraDerecha.add(Box.createVerticalStrut(20));
        barraDerecha.add(btnCargarArchivo);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnGuardarArchivo);

        add(barraDerecha, BorderLayout.EAST);
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        boton.setFocusPainted(false);
        return boton;
    }

    // --- Métodos para que el Controlador actualice o lea la Vista ---

    public void actualizarTabla(List<Object[]> filas) {
        modeloTabla.setRowCount(0);
        for (Object[] fila : filas) {
            modeloTabla.addRow(fila);
        }
    }

    public void actualizarEstadoHash(String estado) {
        txtEstadoHash.setText(estado);
        txtEstadoHash.setCaretPosition(0);
    }

    public File seleccionarArchivo() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Seleccionar archivo de productos (nombre,categoria,precio)");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto y CSV (*.txt, *.csv)", "txt", "csv"));
        chooser.setAcceptAllFileFilterUsed(true);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    public File seleccionarArchivoGuardar() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Guardar productos en archivo (nombre,categoria,precio)");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto y CSV (*.txt, *.csv)", "txt", "csv"));
        chooser.setAcceptAllFileFilterUsed(true);
        chooser.setSelectedFile(new File("productos.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().contains(".")) {
                archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv");
            }
            if (archivo.exists() && !confirmar("El archivo \"" + archivo.getName() + "\" ya existe. ¿Deseas sobrescribirlo?")) {
                return null;
            }
            return archivo;
        }
        return null;
    }

    public Object[] obtenerFilaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1)
            return null;
        return new Object[] {
                modeloTabla.getValueAt(fila, 0),
                modeloTabla.getValueAt(fila, 1),
                modeloTabla.getValueAt(fila, 2)
        };
    }

    public String[] pedirDatosProducto(String titulo, String nombreIni, String categoriaIni, String atributoIni) {
        JTextField txtNombre = new JTextField(nombreIni);
        JTextField txtCategoria = new JTextField(categoriaIni);
        JTextField txtAtributo = new JTextField(atributoIni);

        Object[] campos = {
                "Nombre:", txtNombre,
                "Categoría:", txtCategoria,
                "Precio:", txtAtributo
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            return new String[] {
                    txtNombre.getText().trim(),
                    txtCategoria.getText().trim(),
                    txtAtributo.getText().trim()
            };
        }
        return null;
    }

    public String pedirTexto(String mensaje) {
        return JOptionPane.showInputDialog(this, mensaje);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // Getters de los botones para asignar eventos desde el Controlador
    public JButton getBtnAgregar() {
        return btnAgregar;
    }

    public JButton getBtnBuscar() {
        return btnBuscar;
    }

    public JButton getBtnVerTodos() {
        return btnVerTodos;
    }

    public JButton getBtnEditar() {
        return btnEditar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnCargarArchivo() {
        return btnCargarArchivo;
    }

    public JButton getBtnGuardarArchivo() {
        return btnGuardarArchivo;
    }
}