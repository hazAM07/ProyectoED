package Modelos;
public class TablaHash {
    private final Nodo[] tabla;
    private final int capacidad;
    private int tamano;
    private long colisiones;

    public TablaHash(int maxItems) {
        //Calcula el numero primo más cercano dependiendo del numero de items
        this.capacidad = PrimoUtil.primoMasCercano((int) Math.ceil(maxItems*1.33));
        //Crea la tabla de hashes apartir de un array con el número de elementos a usar
        this.tabla = new Nodo[this.capacidad];
        //Indice para contar el tamaño de la tabla
        this.tamano = 0;
        //Contador de colisiones en la tabla
        this.colisiones = 0;
    }

    public int funcionHash(String clave) {
        long hash = 0;
        int base = 31;
        for (int i = 0; i < clave.length(); i++) {
            hash = (hash * base + clave.charAt(i)) % capacidad;
        }
        return (int) (hash % capacidad);
    }

    public boolean insertar(Producto p) {
        if (p == null || p.getId() == null) return false;
        //Crea el hash de la tabla de hash
        int idx = funcionHash(p.getId());
        //Accede al nodo que esta en la tabla de hash
        Nodo actual = tabla[idx];

        //Revisa si el elemento ya existe
        while (actual != null) {
            if(actual.getData().getId().equals(p.getId())){
                return false;
            }
            actual = actual.getSiguiente();
        }

        //Revisa si hay nodos existentes en la tabla y aumenta el contador de colisiones
        if (tabla[idx] != null) {
            colisiones++;
        }

        //Agrega el nuevo elemento al inicio de la lista
        tabla[idx] = new Nodo(p, tabla[idx]);
        //Aumenta el tamaño de la lista
        tamano++;
        return true;
    }

    public Producto buscar(String id) {
        //Calcula el hash del id que se ha dado
        int idx = funcionHash(id);
        //Obtiene la lista asignada al espacio del array
        Nodo actual = tabla[idx];

        //Recorre la lista
        while (actual != null) {
            //Busca la coincidencia
            if (actual.getData().getId().equals(id)) {
                return actual.getData();
            }
            //va al siguiente nodo
            actual.getSiguiente();
        }
        //Retorna null en caso de no coincidencias
        return null;
    }

    public boolean actualizar(String id, String nombre, String categoria, double atributo) {
        //Obtiene el producto con la funcion buscar de la tabla de hash
        Producto p = buscar(id);
        //Verificamos si existe 
        if (p == null ) return false;
        //Asigna los nuevos valores al producto
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setAtributo(atributo);
        return true;
    }

    public boolean elminar(String id) {
        //Calcula el hash asignado al id 
        int idx = funcionHash(id);
        //Obtiene la lista asignada al hash de la tabla
        Nodo actual = tabla[idx];
        //Instancia al dato tipo Nodo
        Nodo anterior = null;

        //Recorre la lista
        while (actual != null) {
            //Busca la coincidencia con la lista
            if (actual.getData().getId().equals(id)){
                //Caso de que primer elemento coincida
                if (anterior == null) {
                    tabla[idx] = actual.siguiente;
                } else {
                    //Mantiene la conexion con los demás elementos de la lista
                    anterior.setSiguiente(actual.getSiguiente());
                }
                //Reduce el contador de datos que tiene la tabla
                tamano--;
                //La operacion ha sido exitosa
                return true;
            }
            //Recorre los datos
            anterior = actual;
            actual = actual.getSiguiente();
        }
        //La operacion ha fallado o no hay coincidencias
        return false;
    }

    public double factorCarga() {
        return (double) tamano / capacidad;
    }

    public long getColisiones() {
        return colisiones;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getTamano() {
        return tamano;
    }
    
}