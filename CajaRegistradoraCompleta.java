
// Importa las librerías necesarias para crear interfaces gráficas
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

// La clase hereda de JFrame (ventana principal)
public class CajaRegistradoraCompleta extends JFrame {

    // Componentes de la interfaz
    private JComboBox<Integer> comboDenominacion; // Lista desplegable de denominaciones
    private JTextField txtExistencia, txtValor; // Campos de texto
    private JTable tabla; // Tabla donde se muestra el resultado
    private DefaultTableModel modelo; // Modelo que controla los datos de la tabla

    // Arreglo que guarda las denominaciones disponibles
    private int[] denominaciones = { 50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50 };

    // Arreglo paralelo que guarda la cantidad disponible de cada denominación
    private int[] existencias = new int[denominaciones.length];

    // Constructor (se ejecuta cuando se crea la ventana)
    public CajaRegistradoraCompleta() {

        // Configuración básica de la ventana
        setTitle("Caja registradora"); // Título
        setSize(600, 450); // Tamaño
        setLocationRelativeTo(null); // Centrar ventana
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Cerrar programa al salir
        setLayout(new BorderLayout()); // Tipo de distribución

        // ================= PANEL SUPERIOR =================
        // Crea un panel con diseño de cuadrícula
        JPanel panelSuperior = new JPanel(new GridLayout(3, 3, 5, 5));

        // Etiqueta Denominación
        panelSuperior.add(new JLabel("Denominación"));

        // Crear ComboBox y llenarlo con las denominaciones
        comboDenominacion = new JComboBox<>();
        for (int d : denominaciones) {
            comboDenominacion.addItem(d);
        }
        panelSuperior.add(comboDenominacion);
        panelSuperior.add(new JLabel(""));

        // Etiqueta para actualizar existencia
        panelSuperior.add(new JLabel("Actualizar Existencia"));
        txtExistencia = new JTextField(); // Campo donde se escribe la cantidad
        panelSuperior.add(txtExistencia);

        JButton btnActualizar = new JButton("Actualizar");
        panelSuperior.add(btnActualizar);

        // Campo para valor a devolver
        panelSuperior.add(new JLabel("Valor a Devolver"));
        txtValor = new JTextField();
        panelSuperior.add(txtValor);

        JButton btnDevolver = new JButton("Devolver");
        panelSuperior.add(btnDevolver);

        // Agrega el panel superior a la ventana
        add(panelSuperior, BorderLayout.NORTH);

        // ================= TABLA =================
        // Crear modelo de tabla
        modelo = new DefaultTableModel(
                new Object[] { "Cantidad", "Presentación", "Denominación" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Esto hace que la tabla no se pueda editar
            }
        };

        // Crear tabla con ese modelo
        tabla = new JTable(modelo);

        // Agregar tabla con barra de desplazamiento
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // ================= EVENTOS =================

        // Evento del botón Actualizar
        btnActualizar.addActionListener((ActionEvent e) -> {

            // Obtener posición seleccionada en el ComboBox
            int index = comboDenominacion.getSelectedIndex();

            // Convertir texto a número
            int cantidad = Integer.parseInt(txtExistencia.getText());

            // Guardar cantidad en el arreglo existencias
            existencias[index] = cantidad;

            JOptionPane.showMessageDialog(this, "Existencia actualizada.");
            txtExistencia.setText("");
        });

        // Evento del botón Devolver
        btnDevolver.addActionListener((ActionEvent e) -> calcularDevuelta());
    }

    // ================= MÉTODO PARA CALCULAR DEVUELTA =================
   // ================= MÉTODO PARA CALCULAR DEVUELTA =================
private void calcularDevuelta() {

    modelo.setRowCount(0); // Limpiar tabla

    int valor = Integer.parseInt(txtValor.getText());
    int restante = valor;

    int[] usadas = new int[denominaciones.length];

    // PRIMER RECORRIDO: calcular sin modificar existencias
    for (int i = 0; i < denominaciones.length; i++) {

        int max = restante / denominaciones[i];
        int usar = Math.min(max, existencias[i]);

        usadas[i] = usar;
        restante -= usar * denominaciones[i];
    }

    // Si no se pudo completar el valor exacto
    if (restante > 0) {
        JOptionPane.showMessageDialog(this,
                "No hay suficiente dinero para entregar la devuelta exacta.");
        return;
    }

    // Aquí empezamos a construir el mensaje
    String mensaje = "La devuelta se descompone de:\n";

    // SEGUNDO RECORRIDO: mostrar resultados y descontar
    for (int i = 0; i < denominaciones.length; i++) {

        if (usadas[i] > 0) {

            String tipo;

            if (denominaciones[i] >= 1000) {
                if (usadas[i] == 1) {
                    tipo = "billete";
                } else {
                    tipo = "billetes";
                }
            } else {
                if (usadas[i] == 1) {
                    tipo = "moneda";
                } else {
                    tipo = "monedas";
                }
            }

            String valorFormateado = String.format("%,d", denominaciones[i])
                    .replace(",", ".");

            // Agregar a la tabla
            modelo.addRow(new Object[]{
                    usadas[i],
                    tipo,
                    "$ " + valorFormateado
            });

            // Agregar al mensaje
            mensaje += usadas[i] + " " + tipo + " de $ "
                    + valorFormateado + "\n";

            existencias[i] -= usadas[i];
        }
    }

    // Mostrar el mensaje en ventana emergente
    JOptionPane.showMessageDialog(this, mensaje);

    txtValor.setText("");
}

    // Método principal que ejecuta el programa
    public static void main(String[] args) {
        new CajaRegistradoraCompleta().setVisible(true);
    }
}