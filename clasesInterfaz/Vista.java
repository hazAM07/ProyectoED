package clasesInterfaz;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Vista extends JFrame {
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;

    private final JButton btnAgregar;
    private final JButton btnBuscar;
    private final JButton btnVerTodos;
    private final JButton btnEditar;
    private final JButton btnEliminar;

    public Vista() {
        setTitle("Inventario");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel central: Tabla de productos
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
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Barra de herramientas lateral derecha
        JPanel barraDerecha = new JPanel();
        barraDerecha.setLayout(new BoxLayout(barraDerecha, BoxLayout.Y_AXIS));
        barraDerecha.setPreferredSize(new Dimension(160, 0));

        btnAgregar = crearBoton("Agregar");
        btnBuscar = crearBoton("Buscar");
        btnVerTodos = crearBoton("Ver todos");
        btnEditar = crearBoton("Editar");
        btnEliminar = crearBoton("Eliminar");

        barraDerecha.add(btnAgregar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnBuscar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnVerTodos);
        barraDerecha.add(Box.createVerticalStrut(20));
        barraDerecha.add(btnEditar);
        barraDerecha.add(Box.createVerticalStrut(8));
        barraDerecha.add(btnEliminar);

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
}