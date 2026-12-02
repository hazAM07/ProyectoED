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

    private void cargarTabla(List<Producto> lista) {
        List<Object[]> filas = new ArrayList<>();
        for (Producto p : lista) {
            filas.add(new Object[] {
                    p.getNombre(),
                    p.getCategoria(),
                    p.getAtributo()
            });
        }
        vista.actualizarTabla(filas);
    }

    private void agregar() {
        String[] datos = vista.pedirDatosProducto("Agregar producto", "", "", "");
        if (datos == null)
            return;

        try {
            String nombre = datos[0];
            String categoria = datos[1];
            double atributo = Double.parseDouble(datos[2]);

            if (nombre.isEmpty() || categoria.isEmpty() || atributo < 0) {
                vista.mostrarMensaje("Verifica que los datos sean válidos.");
                return;
            }

            // Conecta aquí con el método de inserción de tu modelo
            boolean insertado = modelo.insertar(new Producto(nombre, categoria, atributo));
            if (!insertado) {
                vista.mostrarMensaje("Ya existe un producto con ese nombre.");
                return;
            }
            cargarTabla(modelo.obtenerTodos());
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("El precio debe ser un valor numérico.");
        }
    }

    private void buscar() {
        String filtro = vista.pedirTexto("Nombre del producto a buscar:");
        if (filtro == null) {
            return;
        }
        String clave = filtro.trim();
        if (clave.isEmpty()) {
            cargarTabla(modelo.obtenerTodos());
            return;
        }
        // Conecta aquí con el método de búsqueda de tu modelo
        Producto encontrado = modelo.buscar(clave);
        List<Producto> resultados = new ArrayList<>();
        if (encontrado != null) {
            resultados.add(encontrado);
        } else {
            vista.mostrarMensaje("No se encontró ningún producto con ese nombre.");
        }
        cargarTabla(resultados);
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
                seleccion[2].toString());
        if (nuevosDatos == null)
            return;

        try {
            String nuevoNombre = nuevosDatos[0];
            String nuevaCategoria = nuevosDatos[1];
            double nuevoAtributo = Double.parseDouble(nuevosDatos[2]);

            if (nuevoNombre.isEmpty() || nuevaCategoria.isEmpty() || nuevoAtributo < 0) {
                vista.mostrarMensaje("Verifica que los datos sean válidos.");
                return;
            }

            // Conecta aquí con la actualización en tu modelo
            boolean actualizado = modelo.actualizar(nombreActual, nuevoNombre, nuevaCategoria, nuevoAtributo);
            if (!actualizado) {
                vista.mostrarMensaje("No se pudo actualizar (verifica que el nuevo nombre no esté duplicado).");
                return;
            }
            cargarTabla(modelo.obtenerTodos());
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("El precio debe ser un valor numérico.");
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
