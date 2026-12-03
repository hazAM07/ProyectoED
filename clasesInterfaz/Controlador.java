package clasesInterfaz;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Controlador {
    private final TablaHash modelo;
    private final Vista vista;

    public Controlador(TablaHash modelo, Vista vista) {
        this.modelo = modelo;
        this.vista = vista;
        registrarEventos();
        refrescarVista();
    }

    private void registrarEventos() {
        vista.getBtnAgregar().addActionListener(e -> agregar());
        vista.getBtnBuscar().addActionListener(e -> buscar());
        vista.getBtnVerTodos().addActionListener(e -> refrescarVista());
        vista.getBtnEditar().addActionListener(e -> editar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getBtnCargarArchivo().addActionListener(e -> cargarDesdeArchivo());
        vista.getBtnGuardarArchivo().addActionListener(e -> guardarEnArchivo());
    }

    private void refrescarVista() {
        cargarTabla(modelo.obtenerTodos());
        vista.actualizarEstadoHash(modelo.obtenerEstadoTabla());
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
            refrescarVista();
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
            refrescarVista();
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
            refrescarVista();
        }
    }

    private void cargarDesdeArchivo() {
        File archivo = vista.seleccionarArchivo();
        if (archivo == null) {
            return;
        }

        int insertados = 0;
        int duplicados = 0;
        int invalidos = 0;
        boolean primeraLineaNoVacia = true;

        try (BufferedReader lector = Files.newBufferedReader(archivo.toPath(), StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String limpia = linea.replace("\uFEFF", "").trim();
                if (limpia.isEmpty() || limpia.startsWith("#") || limpia.startsWith("//")) {
                    continue;
                }

                String[] partes = dividirLinea(limpia);
                if (partes == null || partes.length != 3) {
                    if (primeraLineaNoVacia) {
                        primeraLineaNoVacia = false;
                    }
                    invalidos++;
                    continue;
                }

                String nombre = partes[0].trim();
                String categoria = partes[1].trim();
                String precioTexto = partes[2].trim();

                if (primeraLineaNoVacia) {
                    primeraLineaNoVacia = false;
                    if (esEncabezado(nombre, precioTexto)) {
                        continue;
                    }
                }

                try {
                    double precio = Double.parseDouble(precioTexto);
                    if (nombre.isEmpty() || categoria.isEmpty()
                            || Double.isNaN(precio) || Double.isInfinite(precio) || precio < 0) {
                        invalidos++;
                        continue;
                    }

                    if (modelo.insertar(new Producto(nombre, categoria, precio))) {
                        insertados++;
                    } else {
                        duplicados++;
                    }
                } catch (NumberFormatException ex) {
                    invalidos++;
                }
            }
        } catch (IOException ex) {
            vista.mostrarMensaje("Error al leer el archivo: " + ex.getMessage());
            return;
        }

        refrescarVista();
        vista.mostrarMensaje(String.format(
                "Carga finalizada.%nInsertados: %d%nDuplicados omitidos: %d%nLíneas inválidas: %d",
                insertados, duplicados, invalidos));
    }

    private void guardarEnArchivo() {
        List<Producto> productos = modelo.obtenerTodos();
        if (productos.isEmpty()) {
            vista.mostrarMensaje("No hay productos para guardar.");
            return;
        }

        File archivo = vista.seleccionarArchivoGuardar();
        if (archivo == null) {
            return;
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8)) {
            escritor.write("nombre,categoria,precio");
            escritor.newLine();
            for (Producto p : productos) {
                escritor.write(p.getNombre() + "," + p.getCategoria() + "," + p.getAtributo());
                escritor.newLine();
            }
        } catch (IOException ex) {
            vista.mostrarMensaje("Error al guardar el archivo: " + ex.getMessage());
            return;
        }

        vista.mostrarMensaje(String.format(
                "Se guardaron %d productos en:%n%s",
                productos.size(), archivo.getAbsolutePath()));
    }

    private String[] dividirLinea(String linea) {
        if (linea.contains("\t")) {
            return linea.split("\t", -1);
        }
        if (linea.contains("|")) {
            return linea.split("\\|", -1);
        }
        if (linea.contains(";")) {
            return linea.split(";", -1);
        }
        if (linea.contains(",")) {
            return linea.split(",", -1);
        }
        return null;
    }

    private boolean esEncabezado(String nombre, String precioTexto) {
        try {
            Double.parseDouble(precioTexto);
            return false;
        } catch (NumberFormatException ex) {
            String n = nombre.toLowerCase();
            String p = precioTexto.toLowerCase();
            return n.equals("nombre") || p.equals("precio") || p.equals("atributo");
        }
    }
}
