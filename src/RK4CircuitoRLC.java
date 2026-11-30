import java.util.Locale;

/**
 * Actividad Tema 6.3: Sistemas de EDOs y RK4 Vectorial (Circuito RLC serie).
 *
 * EDO original:  q'' + 0.4 q' + q = 0,  q(0) = 1.0,  q'(0) = 0.0
 * Uso: java -cp out RK4CircuitoRLC [h] [nPuntos]   (por defecto h = 0.2, nPuntos = 25)
 *
 * Sistema equivalente (y1 = q, y2 = q'):
 *     y1' = y2
 *     y2' = -0.4*y2 - y1
 */
public class RK4CircuitoRLC {

    // Parametros del circuito (L = 1 H, R = 0.4 Ohm, C = 1 F)
    static final double L = 1.0;
    static final double R = 0.4;
    static final double C = 1.0;

    // Vector de derivadas F(t, Y) donde Y[0] = y1 (carga) e Y[1] = y2 (corriente)
    public static double[] evaluarSistema(double t, double[] Y) {
        double y1 = Y[0];
        double y2 = Y[1];

        // TODO 1 (resuelto): q'' = -(R/L) q' - (1/(L*C)) q
        double dy1 = y2;                          // y1' = y2
        double dy2 = -(R / L) * y2 - y1 / (L * C); // y2' = -0.4*y2 - y1

        return new double[]{dy1, dy2};
    }

    // Suma vectorial escalada: res[i] = A[i] + factor * B[i]
    public static double[] sumaEscalada(double[] A, double factor, double[] B) {
        int n = A.length;
        double[] res = new double[n];
        for (int i = 0; i < n; i++) {
            res[i] = A[i] + factor * B[i];
        }
        return res;
    }

    // Solucion analitica exacta de la carga: e^(-0.2t) [cos(wd t) + (0.2/wd) sin(wd t)]
    public static double qExacta(double t) {
        double wd = Math.sqrt(0.96);
        return Math.exp(-0.2 * t) * (Math.cos(wd * t) + (0.2 / wd) * Math.sin(wd * t));
    }

    // Un paso de RK4 vectorial: devuelve Y(t + h)
    public static double[] pasoRK4(double t, double[] Y, double h) {
        double[] k1 = evaluarSistema(t, Y);
        double[] k2 = evaluarSistema(t + h / 2.0, sumaEscalada(Y, h / 2.0, k1));
        double[] k3 = evaluarSistema(t + h / 2.0, sumaEscalada(Y, h / 2.0, k2));

        // TODO 2 (resuelto): k4 se evalua en t + h con Y + h*k3
        double[] k4 = evaluarSistema(t + h, sumaEscalada(Y, h, k3));

        // TODO 3 (resuelto): formula ponderada de RK4
        double[] Ynuevo = new double[Y.length];
        for (int j = 0; j < Y.length; j++) {
            Ynuevo[j] = Y[j] + (h / 6.0) * (k1[j] + 2.0 * k2[j] + 2.0 * k3[j] + k4[j]);
        }
        return Ynuevo;
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        double t0 = 0.0;
        double h = (args.length > 0) ? Double.parseDouble(args[0]) : 0.2; // Variar: 0.2, 0.1, 0.05
        int nPuntos = (args.length > 1) ? Integer.parseInt(args[1]) : 25; // Puntos despues del inicial

        double[] Y = {1.0, 0.0}; // Condiciones iniciales: q(0) = 1.0, q'(0) = 0.0
        double t = t0;

        System.out.println("h = " + h + "   nPuntos = " + nPuntos);
        System.out.println("n\t t_n\t y1 (Carga)\t y2 (Corr)\t q_exacta\t Error abs");
        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("%d\t %.2f\t %.6f\t %.6f\t %.6f\t %.2e%n",
                0, t, Y[0], Y[1], qExacta(t), Math.abs(qExacta(t) - Y[0]));

        for (int i = 0; i < nPuntos; i++) {
            Y = pasoRK4(t, Y, h);
            t = t0 + (i + 1) * h; // evita acumular error de redondeo en t
            double ex = qExacta(t);
            System.out.printf("%d\t %.2f\t %.6f\t %.6f\t %.6f\t %.2e%n",
                    i + 1, t, Y[0], Y[1], ex, Math.abs(ex - Y[0]));
        }
    }
}
