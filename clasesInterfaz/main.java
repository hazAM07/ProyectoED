package clasesInterfaz;

import javax.swing.SwingUtilities;

public class main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TablaHash modelo = new TablaHash(50);
            Vista vista = new Vista();
            new Controlador(modelo, vista);
            vista.setVisible(true);
        });
    }
}
