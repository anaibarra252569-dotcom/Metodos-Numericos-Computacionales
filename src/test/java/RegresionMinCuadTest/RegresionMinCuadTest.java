
package RegresionMinCuadTest;


import implementaciones.RegresionMinCuad;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;

public class RegresionMinCuadTest {

     @Test
    public void testCreaSumatorias() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA: creaSumatorias");
        System.out.println("==============================");

        RegresionMinCuad reg = new RegresionMinCuad();
        double[][] puntos = {
            {1, 2},
            {2, 3},
            {3, 5}
        };
        int n = 2;
        double[] sx = new double[2 * n + 1];
        double[] sxy = new double[n + 1];

        reg.creaSumatorias(puntos, sx, sxy, n);

        System.out.println("Puntos usados:");
        for (double[] p : puntos)
            System.out.println("  (x=" + p[0] + ", y=" + p[1] + ")");

        System.out.println("\n➡ Sumatorias calculadas:");
        for (int i = 0; i < sx.length; i++)
            System.out.println("  sx[" + i + "] = " + sx[i]);
        for (int i = 0; i < sxy.length; i++)
            System.out.println("  sxy[" + i + "] = " + sxy[i]);

        System.out.println("------------------------------");
        System.out.println("Fin de la prueba creaSumatorias()");
    }

    @Test
    public void testCreaMatrizSumatorias() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA: creaMatrizSumatorias");
        System.out.println("==============================");

        RegresionMinCuad reg = new RegresionMinCuad();
        double[] sx = {3, 6, 14, 36, 98};
        double[] sxy = {10, 23, 55};
        int n = 2;

        double[][] M = reg.creaMatrizSumatorias(sx, sxy, n);

        System.out.println("Matriz de sumatorias generada:");
        for (int i = 0; i < M.length; i++) {
            for (int j = 0; j < M[i].length; j++) {
                System.out.printf("%10.2f ", M[i][j]);
            }
            System.out.println();
        }

        assertEquals(3, M.length);
        assertEquals(4, M[0].length);
    }

    @Test
    public void testRegresionPolinomial() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA: regresionPolinomial");
        System.out.println("==============================");

        RegresionMinCuad reg = new RegresionMinCuad();
        JTextArea area = new JTextArea();

        double[][] puntos = {
            {1, 6},
            {2, 12},
            {3, 20}
        };

        double[] coef = reg.regresionPolinomial(puntos, 2, area);

        System.out.println("Coeficientes obtenidos:");
        for (int i = 0; i < coef.length; i++)
            System.out.printf("  a%d = %.4f\n", i, coef[i]);

        System.out.println("Ecuacion aproximada:");
        System.out.print("  y = ");
        for (int i = 0; i < coef.length; i++) {
            if (i > 0 && coef[i] >= 0) System.out.print(" + ");
            System.out.printf("%.3f", coef[i]);
            if (i > 0) System.out.print("x");
            if (i > 1) System.out.print("^" + i);
        }
        System.out.println();

        assertEquals(2, coef[0], 0.1);
        assertEquals(3, coef[1], 0.1);
        assertEquals(1, coef[2], 0.1);
    }

    @Test
    public void testCreaMatrizSumatoriasRLM() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA: creaMatrizSumatoriasRLM");
        System.out.println("==============================");

        RegresionMinCuad reg = new RegresionMinCuad();
        double[][] puntos = {
            {1, 2, 5},
            {2, 3, 8},
            {3, 4, 11}
        };

        double[][] M = reg.creaMatrizSumatoriasRLM(puntos);

        System.out.println("Matriz aumentada para RLM:");
        for (int i = 0; i < M.length; i++) {
            for (int j = 0; j < M[i].length; j++) {
                System.out.printf("%10.2f ", M[i][j]);
            }
            System.out.println();
        }

        assertEquals(3, M.length);
        assertEquals(4, M[0].length);
    }

    @Test
    public void testDespliegaPolinomio() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA: despliegaPolinomio");
        System.out.println("==============================");

        RegresionMinCuad reg = new RegresionMinCuad();
        double[] a = {2.0, -1.0, 0.5};
        reg.despliegaPolinomio(a);

        System.out.println("Fin de la prueba despliegaPolinomio()");
    }
}