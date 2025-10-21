import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

class Coche implements Runnable {
    private String nombre;
    private int x;
    private int velocidad;
    private double tiempoFinal;
    private Carrera carrera;
    private static final int META = 700;

    public Coche(String nombre, Carrera carrera) {
        this.nombre = nombre;
        this.carrera = carrera;
        this.x = 10;
        this.velocidad = new Random().nextInt(10) + 5; // velocidad aleatoria entre 5 y 15
    }

    public String getNombre() { return nombre; }
    public double getTiempoFinal() { return tiempoFinal; }
    public int getX() { return x; }

    @Override
    public void run() {
        long inicio = System.currentTimeMillis();
        while (x < META) {
            x += velocidad;
            carrera.repaint();
            try { Thread.sleep(100); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        tiempoFinal = (System.currentTimeMillis() - inicio) / 1000.0; // segundos
        carrera.registrarFinal(this);
    }
}

class Carrera extends JPanel {
    private List<Coche> coches = new ArrayList<>();
    private List<Coche> resultados = new ArrayList<>();

    public Carrera() {
        setPreferredSize(new Dimension(800, 400));
        setBackground(new Color(100, 200, 100)); // pasto de fondo

        for (int i = 1; i <= 10; i++) {
            coches.add(new Coche("Auto " + i, this));
        }

        for (Coche c : coches) {
            new Thread(c).start();
        }
    }

    public synchronized void registrarFinal(Coche c) {
        resultados.add(c);
        if (resultados.size() == coches.size()) {
            mostrarResultados();
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Dibujar la pista
        g.setColor(new Color(50, 50, 50)); // gris asfalto
        g.fillRect(0, 50, getWidth(), 300);

        // Líneas amarillas discontinuas al centro
        g.setColor(Color.YELLOW);
        for (int i = 0; i < getWidth(); i += 40) {
            g.fillRect(i, 200, 20, 5);
        }

        // Línea de meta
        g.setColor(Color.WHITE);
        for (int i = 0; i < 10; i++) {
            if (i % 2 == 0)
                g.fillRect(700, 50 + i * 30, 10, 15);
        }

        // Dibujar autos estilizados
        int y = 70;
        for (Coche c : coches) {
            // Carrocería principal
            g.setColor(Color.getHSBColor((float) ((c.getX() + y) % 255) / 255, 1f, 1f));
            g.fillRoundRect(c.getX(), y, 60, 25, 10, 10);

            // Ruedas
            g.setColor(Color.BLACK);
            g.fillOval(c.getX() + 5, y + 20, 10, 10); // rueda delantera
            g.fillOval(c.getX() + 45, y + 20, 10, 10); // rueda trasera

            // Ventanas
            g.setColor(Color.WHITE);
            g.fillRect(c.getX() + 10, y + 5, 15, 10);
            g.fillRect(c.getX() + 35, y + 5, 15, 10);

            // Nombre del coche
            g.setColor(Color.BLACK);
            g.drawString(c.getNombre(), 10, y + 18);

            y += 30;
        }
    }

    private void mostrarResultados() {
        Collections.sort(resultados, Comparator.comparingDouble(Coche::getTiempoFinal));
        StringBuilder tabla = new StringBuilder("Resultados Finales (en segundos):\n\n");
        int posicion = 1;
        for (Coche c : resultados) {
            tabla.append(posicion++).append(": ").append(c.getNombre())
                    .append(" - Tiempo: ").append(String.format("%.2f s", c.getTiempoFinal())).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JTextArea(tabla.toString()), "Clasificación", JOptionPane.INFORMATION_MESSAGE);
    }
}

public class CarreraAutos {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Simulación de Carrera de Autos");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new Carrera());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}