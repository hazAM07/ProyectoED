package clasesInterfaz;

import java.util.ArrayList;
import java.util.List;

public class Controlador {
    private final TablaHash modelo;
    private final Vista vista;

    public Controlador(TablaHash modelo, Vista vista) {
        this.modelo = modelo;
        this.vista = vista;
        registrarEventos();
        cargarTabla(modelo.obtenerTodos()); // <-- Usa tu método que devuelve la lista completa
    }

    private void registrarEventos() {
        vista.getBtnAgregar().addActionListener(e -> agregar());
        vista.getBtnBuscar().addActionListener(e -> buscar());
        vista.getBtnVerTodos().addActionListener(e -> cargarTabla(modelo.obtenerTodos()));
        vista.getBtnEditar().addActionListener(e -> editar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
    }

    private void cargarTabla(List<TuProducto> lista) {
        List<Object[]> filas = new ArrayList<>();
        for (TuProducto p : lista) {
            filas.add(new Object[]{
                p.getNombre(),
                p.getPrecio(),
                p.getStock()
            });
        }
        vista.actualizarTabla(filas);
    }

    private void agregar() {
        String[] datos = vista.pedirDatosProducto("Agregar producto", "", "", "");
        if (datos == null) return;

        try {
            String nombre = datos[0];
            double precio = Double.parseDouble(datos[1]);
            int stock = Integer.parseInt(datos[2]);

            if (nombre.isEmpty() || precio < 0 || stock < 0) {
                vista.mostrarMensaje("Verifica que los datos sean válidos.");
                return;
            }

            // Conecta aquí con el método de inserción de tu modelo
            modelo.agregar(new TuProducto(nombre, precio, stock));
            cargarTabla(modelo.obtenerTodos());
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("Precio y stock deben ser valores numéricos.");
        }
    }

    private void buscar() {
        String filtro = vista.pedirTexto("Nombre del producto a buscar:");
        if (filtro != null) {
            // Conecta aquí con el método de búsqueda de tu modelo
            List<TuProducto> resultados = modelo.buscar(filtro.trim());
            cargarTabla(resultados);
        }
    }

    private void editar() {
        Object[] seleccion = vista.obtenerFilaSeleccionada();
        if (seleccion == null) {
            vista.mostrarMensaje("Selecciona un producto de la tabla.");
            return;
        }

        String nombreActual = seleccion[0].toString();
        String[] nuevosDatos = vista.pedirDatosProducto(
                "Editar producto",
                nombreActual,
                seleccion[1].toString(),
                seleccion[2].toString()
        );
        if (nuevosDatos == null) return;

        try {
            String nuevoNombre = nuevosDatos[0];
            double nuevoPrecio = Double.parseDouble(nuevosDatos[1]);
            int nuevoStock = Integer.parseInt(nuevosDatos[2]);

            if (nuevoNombre.isEmpty() || nuevoPrecio < 0 || nuevoStock < 0) {
                vista.mostrarMensaje("Verifica que los datos sean válidos.");
                return;
            }

            // Conecta aquí con la actualización en tu modelo
            modelo.editar(nombreActual, nuevoNombre, nuevoPrecio, nuevoStock);
            cargarTabla(modelo.obtenerTodos());
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("Precio y stock deben ser valores numéricos.");
        }
    }

    private void eliminar() {
        Object[] seleccion = vista.obtenerFilaSeleccionada();
        if (seleccion == null) {
            vista.mostrarMensaje("Selecciona un producto de la tabla.");
            return;
        }

        String nombre = seleccion[0].toString();
        if (vista.confirmar("¿Eliminar \"" + nombre + "\"?")) {
            // Conecta aquí con el método de eliminación de tu modelo
            modelo.eliminar(nombre);
            cargarTabla(modelo.obtenerTodos());
        }
    }
}
