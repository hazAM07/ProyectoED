package clasesInterfaz;

public class PrimoUtil {

    public static boolean esPrimo(int n) {
        if (n <= 1)
            return false;
        if (n == 2 || n == 3)
            return true;
        if (n % 2 == 0 || n % 3 == 0)
            return false;

        for (int i = 5; (long) i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    public static int primoMasCercano(int objetivo) {
        if (objetivo <= 2)
            return 2;
        if (esPrimo(objetivo))
            return objetivo;

        int offset = 1;
        while (true) {
            int mayor = objetivo + offset;
            int menor = objetivo - offset;

            if (esPrimo(mayor))
                return mayor;
            if (menor > 1 && esPrimo(menor))
                return menor;
            offset++;
        }
    }
}