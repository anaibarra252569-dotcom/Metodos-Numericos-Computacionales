
package pruebas;

import implementaciones.RegresionMinCuad;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PruebaRegresionMinCuad extends javax.swing.JFrame {

    public PruebaRegresionMinCuad() {
        initComponents();
        initListeners();
    }

    private void initListeners() {
        cmbFilas.addActionListener(e -> actualizarTablaEjemplo());
        cmbMetodos.addActionListener(e -> actualizarTablaEjemplo());
        btnCalcular.addActionListener(e -> calcularRegresion());
    }

    private void actualizarTablaEjemplo() {
        String metodo = (String) cmbMetodos.getSelectedItem();
        String filasSel = (String) cmbFilas.getSelectedItem();

        if (metodo == null || filasSel == null || filasSel.equals("Seleccione...") || metodo.equals("Seleccionar..."))
            return;

        int filas = Integer.parseInt(filasSel);
        DefaultTableModel modelo;

        Object[][] ejemplo = new Object[filas][2];
        for (int i = 0; i < filas; i++) {
            ejemplo[i][0] = (i + 1) * 1.0; 
            ejemplo[i][1] = 10 - (i * 1.1); 
        }

        if (metodo.equals("Regresion Lineal Simple") || metodo.equals("Regresion Polinomial")) {
            modelo = new DefaultTableModel(ejemplo, new String[]{"Xi", "Yi"});
        } else {
            modelo = new DefaultTableModel(filas, 3);
            modelo.setColumnIdentifiers(new String[]{"X1", "X2", "Y"});
            for (int i = 0; i < filas; i++) {
                modelo.setValueAt((i + 1) * 1.0, i, 0);
                modelo.setValueAt((i + 2) * 0.5, i, 1);
                modelo.setValueAt(2 * (i + 1) + (i + 2) * 0.5, i, 2);
            }
        }

        tblDatos.setModel(modelo);
        modelo.fireTableDataChanged();
    }

    private void calcularRegresion() {
        String metodo = (String) cmbMetodos.getSelectedItem();
        if (metodo == null || metodo.equals("Seleccionar...")) {
            JOptionPane.showMessageDialog(this, "Seleccione un metodo valido.");
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) tblDatos.getModel();
        int filas = modelo.getRowCount();
        int cols = modelo.getColumnCount();

        double[][] datos = new double[filas][cols];
        try {
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < cols; j++) {
                    datos[i][j] = Double.parseDouble(modelo.getValueAt(i, j).toString());
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Verifique que todos los datos sean numericos.");
            return;
        }

        txtAreaPasos.setText("");
        txtareaResultado.setText("");

        if (metodo.equals("Regresion Lineal Simple")) {
            calcularLinealSimple(datos);
        } else if (metodo.equals("Regresion Lineal Simple Exponencial")) {
            calcularExponencial(datos); 
        } else if (metodo.equals("Regresion Polinomial")) {
            calcularPolinomial(datos); 
        } else if (metodo.equals("Regresion Lineal Muliple")) {
            calcularMultiple(datos);
        } else {
            JOptionPane.showMessageDialog(this, "Metodo no reconocido.");
        }
    }

    private void calcularLinealSimple(double[][] datos) {
        int n = datos.length;
        double sumX = 0, sumY = 0, sumX2 = 0, sumXY = 0;

        for (double[] d : datos) {
            sumX += d[0];
            sumY += d[1];
            sumX2 += d[0] * d[0];
            sumXY += d[0] * d[1];
        }

        double b = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX*sumX);
        double a = (sumY - b*sumX) / n;

        txtAreaPasos.setText(String.format(
            "SUMATORIAS:\nΣXi = %.2f\nΣYi = %.2f\nΣXi² = %.2f\nΣXiYi = %.2f\n\nEcuación: y = %.4f + %.4f * x",
            sumX, sumY, sumX2, sumXY, a, b
        ));

        DefaultTableModel tab = new DefaultTableModel(new String[]{"Xi", "Yi", "Xi²", "XiYi"}, 0);
        for (double[] d : datos) {
            tab.addRow(new Object[]{d[0], d[1], d[0]*d[0], d[0]*d[1]});
        }
        tab.addRow(new Object[]{"Σ", sumX, sumX2, sumXY});
        tblTabulaciones.setModel(tab);

        txtareaResultado.setText(String.format(
            "Ecuacion de regresion lineal simple:\ny = %.4f + %.4f x\n\nCoeficientes:\na0 = %.4f\na1 = %.4f",
            a, b, a, b
        ));
    }

    private void calcularExponencial(double[][] datos) {
        int n = datos.length;
        double sumX = 0, sumLnY = 0, sumX2 = 0, sumXlnY = 0;

        for (double[] d : datos) {
            double x = d[0];
            double y = d[1];
            if (y <= 0) {
                JOptionPane.showMessageDialog(this, "Todos los Yi deben ser > 0 para regresion exponencial.");
                return;
            }
            double lnY = Math.log(y);
            sumX += x;
            sumLnY += lnY;
            sumX2 += x*x;
            sumXlnY += x*lnY;
        }

        double b = (n*sumXlnY - sumX*sumLnY) / (n*sumX2 - sumX*sumX);
        double lnA = (sumLnY - b*sumX) / n;
        double a = Math.exp(lnA);

        txtAreaPasos.setText(String.format(
            "SUMATORIAS:\nΣXi = %.4f\nΣln(Yi) = %.4f\nΣXi² = %.4f\nΣXi*ln(Yi) = %.4f\n\nln(a) = %.4f, b = %.4f",
            sumX, sumLnY, sumX2, sumXlnY, lnA, b
        ));

        DefaultTableModel tab = new DefaultTableModel();
        tab.setColumnIdentifiers(new String[]{"Xi", "Yi", "ln(Yi)", "Y estimado"});
        for (double[] d : datos) {
            double x = d[0];
            double y = d[1];
            double lnY = Math.log(y);
            double yEst = a * Math.exp(b*x);
            tab.addRow(new Object[]{x, y, lnY, yEst});
        }
        tblTabulaciones.setModel(tab);

        txtareaResultado.setText(String.format(
            "Ecuacion de regresión exponencial:\ny = %.4f * e^(%.4f x)\n\nCoeficientes:\na0 = %.4f\na1 = %.4f",
            a, b, a, b
        ));
    }
    
    private void calcularPolinomial(double[][] datos) {
        int n = 2; 
        RegresionMinCuad reg = new RegresionMinCuad();
        double[] coef = reg.regresionPolinomial(datos, n, txtAreaPasos);

        DefaultTableModel tab = new DefaultTableModel();
        tab.setColumnIdentifiers(new String[]{"Xi", "Yi", "Xi²", "Xi³", "Y estimado"});

        double sumX = 0, sumX2 = 0, sumX3 = 0, sumX4 = 0, sumY = 0, sumXY = 0, sumX2Y = 0;

        for (double[] d : datos) {
            double x = d[0];
            double y = d[1];
            double yEst = coef[0] + coef[1]*x + coef[2]*x*x;

            tab.addRow(new Object[]{x, y, x*x, x*x*x, yEst});

            sumX += x;
            sumX2 += x*x;
            sumX3 += x*x*x;
            sumX4 += x*x*x*x;
            sumY += y;
            sumXY += x*y;
            sumX2Y += x*x*y;
        }

        tab.addRow(new Object[]{"Σ", sumY, sumX2, sumX3, ""});
        tblTabulaciones.setModel(tab);

        txtareaResultado.setText(String.format(
            "Ecuacion polinomial de grado 2:\ny = %.4f + %.4f x + %.4f x²\n\nCoeficientes:\na0 = %.4f\na1 = %.4f\na2 = %.4f",
            coef[0], coef[1], coef[2], coef[0], coef[1], coef[2]
        ));
    }

    private void calcularMultiple(double[][] datos) {
        RegresionMinCuad reg = new RegresionMinCuad();
        double[] coef = reg.regresionLinealMultiple(datos, txtAreaPasos);

        DefaultTableModel tab = new DefaultTableModel();
        tab.setColumnIdentifiers(new String[]{"X1", "X2", "Y", "Y estimado"});
        for (double[] d : datos) {
            double yEst = coef[0]; // intercepto
            for (int j = 0; j < d.length - 1; j++) {
                yEst += coef[j + 1] * d[j];
            }
            tab.addRow(new Object[]{d[0], d[1], d[2], yEst});
        }
        tblTabulaciones.setModel(tab);

        StringBuilder ecuacion = new StringBuilder("Ecuacion de regresion lineal multiple:\ny = ");
        ecuacion.append(String.format("%.4f", coef[0]));
        for (int i = 1; i < coef.length; i++) {
            ecuacion.append(String.format(" + %.4f * X%d", coef[i], i));
        }
        ecuacion.append("\n\nCoeficientes:");
        for (int i = 0; i < coef.length; i++) {
            ecuacion.append(String.format("\na%d = %.4f", i, coef[i]));
        }

        txtareaResultado.setText(ecuacion.toString());
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cmbMetodos = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        cmbFilas = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblTabulaciones = new javax.swing.JTable();
        btnCalcular = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtAreaPasos = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtareaResultado = new javax.swing.JTextArea();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("METODOS 📘");

        jPanel1.setBackground(new java.awt.Color(236, 212, 234));

        jLabel2.setFont(new java.awt.Font("Segoe UI Historic", 0, 18)); // NOI18N
        jLabel2.setText("Seleccione un metodo de regresion: ");

        cmbMetodos.setBackground(new java.awt.Color(169, 135, 168));
        cmbMetodos.setFont(new java.awt.Font("Segoe UI Emoji", 0, 14)); // NOI18N
        cmbMetodos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar...", "Regresion Lineal Simple", "Regresion Lineal Simple Exponencial", "Regresion Polinomial", "Regresion Lineal Muliple" }));

        tblDatos.setBackground(new java.awt.Color(169, 135, 168));
        tblDatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Xi", "Yi"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDatos.setGridColor(new java.awt.Color(153, 153, 153));
        jScrollPane1.setViewportView(tblDatos);

        jLabel3.setFont(new java.awt.Font("Segoe UI Historic", 0, 18)); // NOI18N
        jLabel3.setText("Numero de Filas:");

        cmbFilas.setBackground(new java.awt.Color(169, 135, 168));
        cmbFilas.setFont(new java.awt.Font("Segoe UI Emoji", 0, 14)); // NOI18N
        cmbFilas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione...", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10" }));

        tblTabulaciones.setBackground(new java.awt.Color(169, 135, 168));
        tblTabulaciones.setFont(new java.awt.Font("Segoe UI Emoji", 0, 14)); // NOI18N
        tblTabulaciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblTabulaciones.setEnabled(false);
        tblTabulaciones.setGridColor(new java.awt.Color(236, 212, 234));
        tblTabulaciones.setSelectionBackground(new java.awt.Color(204, 204, 204));
        jScrollPane2.setViewportView(tblTabulaciones);

        btnCalcular.setBackground(new java.awt.Color(81, 31, 82));
        btnCalcular.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N
        btnCalcular.setForeground(new java.awt.Color(255, 255, 255));
        btnCalcular.setText("Calcular");
        btnCalcular.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.pink, null, java.awt.Color.black));

        btnLimpiar.setBackground(new java.awt.Color(81, 31, 82));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.pink, null, java.awt.Color.black));
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI Historic", 0, 18)); // NOI18N
        jLabel4.setText("Pasos y Datos");

        txtAreaPasos.setColumns(20);
        txtAreaPasos.setRows(5);
        jScrollPane3.setViewportView(txtAreaPasos);

        jLabel5.setFont(new java.awt.Font("Segoe UI Historic", 0, 18)); // NOI18N
        jLabel5.setText("Resultados: ");

        txtareaResultado.setColumns(20);
        txtareaResultado.setRows(5);
        jScrollPane4.setViewportView(txtareaResultado);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(16, 16, 16)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jScrollPane1)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel2)
                                        .addComponent(cmbMetodos, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(49, 49, 49)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(cmbFilas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                            .addGap(222, 222, 222)
                            .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 494, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 72, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 534, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 494, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(27, 27, 27))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbMetodos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbFilas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnCalcular)
                            .addComponent(btnLimpiar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(44, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(105, 59, 105));

        jLabel1.setFont(new java.awt.Font("Franklin Gothic Medium", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(215, 182, 212));
        jLabel1.setText("METODOS DE REGRESION ");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(356, 356, 356))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        DefaultTableModel modeloDatos = (DefaultTableModel) tblDatos.getModel();
        modeloDatos.setRowCount(0);
        tblDatos.setModel(modeloDatos);

        DefaultTableModel modeloTab = (DefaultTableModel) tblTabulaciones.getModel();
        modeloTab.setRowCount(0);
        tblTabulaciones.setModel(modeloTab);

        txtAreaPasos.setText("");
        txtareaResultado.setText("");

        cmbMetodos.setSelectedIndex(0);
        cmbFilas.setSelectedIndex(0);
    }//GEN-LAST:event_btnLimpiarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PruebaRegresionMinCuad.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PruebaRegresionMinCuad.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PruebaRegresionMinCuad.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PruebaRegresionMinCuad.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PruebaRegresionMinCuad().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalcular;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbFilas;
    private javax.swing.JComboBox<String> cmbMetodos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTable tblTabulaciones;
    private javax.swing.JTextArea txtAreaPasos;
    private javax.swing.JTextArea txtareaResultado;
    // End of variables declaration//GEN-END:variables
}
