
package implementaciones;

import com.mycompany.implementaciones.SolucionEcuaciones;
import java.util.Arrays;
import javax.swing.JTextArea;


public class RegresionMinCuad {
    
    public void despliegaPuntos(double puntos[][]) {
        System.out.println("   i\t x\t y");
        for (int i = 0; i < puntos.length; i++) {
            System.out.printf("%3d\t%f\t%f%n", i+1, puntos[i][0], puntos[i][1]);
        }
    }

    public double[] regresionPolinomial(double[][] puntos, int n, JTextArea areaTexto) {
        int m = puntos.length;
        double[] sx = new double[2 * n + 1];
        double[] sxy = new double[n + 1];
        creaSumatorias(puntos, sx, sxy, n);
        double[][] A = creaMatrizSumatorias(sx, sxy, n);
        SolucionEcuaciones solver = new SolucionEcuaciones();
        double[] sol = solver.gaussJordan(A, n + 1, areaTexto);

        return sol;
    }

    public void creaSumatorias(double puntos[][], double sx[], double sxy[], int n) {
        Arrays.fill(sx, 0.0);
        Arrays.fill(sxy, 0.0);
        for (int i = 0; i < puntos.length; i++) {
            double x = puntos[i][0];
            double y = puntos[i][1];
            double xp = 1.0;
            for (int k = 0; k < sx.length; k++) {
                sx[k] += xp;
                xp *= x;
            }
            double xp2 = 1.0;
            for (int k = 0; k < sxy.length; k++) {
                sxy[k] += y * xp2;
                xp2 *= x;
            }
        }
    }

    public double[][] creaMatrizSumatorias(double sx[], double sxy[], int n) {
        int dim = n + 1;
        double[][] M = new double[dim][dim + 1];
        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                M[i][j] = sx[i + j]; 
            }
            M[i][dim] = sxy[i]; 
        }
        return M;
    }

    public void despliegaPolinomio(double a[]) {
        System.out.print("P(x) = ");
        for (int i = 0; i < a.length; i++) {
            System.out.printf("%+.6fx^%d ", a[i], i);
        }
        System.out.println();
    }

    public void despliegaPuntosRLM(double puntos[][]) {
        System.out.print("i\t");
        for (int j = 0; j < puntos[0].length; j++) {
            if (j < puntos[0].length - 1) System.out.print("x" + (j+1) + "\t");
            else System.out.print("y\t");
        }
        System.out.println();
        for (int i = 0; i < puntos.length; i++) {
            System.out.print((i+1) + "\t");
            for (int j = 0; j < puntos[i].length; j++) {
                System.out.print(puntos[i][j] + "\t");
            }
            System.out.println();
        }
    }

    public double[] regresionLinealMultiple(double[][] puntos, JTextArea areaTexto) {
        double[][] matriz = creaMatrizSumatoriasRLM(puntos);
        SolucionEcuaciones solver = new SolucionEcuaciones();
        double[] coef = solver.gaussJordan(matriz, matriz.length, areaTexto);
        
        return coef;
    }

    public double[][] creaMatrizSumatoriasRLM(double[][] puntos) {
        int m = puntos.length;
        int vars = puntos[0].length - 1; 
        int dim = vars + 1;
        double[][] S = new double[dim][dim + 1];

        double[] sumX = new double[vars];
        double sumY = 0;

        for (int i = 0; i < m; i++) {
            sumY += puntos[i][vars];
            for (int j = 0; j < vars; j++) {
                sumX[j] += puntos[i][j];
            }
        }

        S[0][0] = m;
        for (int j = 1; j <= vars; j++) {
            S[0][j] = sumX[j - 1];
        }

        S[0][dim] = sumY;

        for (int i = 1; i <= vars; i++) {
            for (int j = 1; j <= vars; j++) {
                double sum = 0;
                for (int k = 0; k < m; k++) {
                    sum += puntos[k][i - 1] * puntos[k][j - 1];
                }
                S[i][j] = sum;
            }
            double sumXY = 0;
            for (int k = 0; k < m; k++) {
                sumXY += puntos[k][i - 1] * puntos[k][vars];
            }
            S[i][dim] = sumXY;
        }

        return S;
    }

    public void despliegaFuncionLineal(double a[]) {
        System.out.print("y = ");
        System.out.printf("%+.6f ", a[0]);
        for (int i = 1; i < a.length; i++) {
            System.out.printf("%+.6f x%d ", a[i], i);
        }
        System.out.println();
    }
}
