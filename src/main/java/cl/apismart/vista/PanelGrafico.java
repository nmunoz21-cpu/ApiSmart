package cl.apismart.vista;

import cl.apismart.modelo.Medicion;
import javax.swing.JPanel;
import java.awt.*;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Dibuja una serie temporal sin dependencias gráficas externas. */
final class PanelGrafico extends JPanel {
    private static final Color TEXTO = new Color(98,106,96);
    private static final Color LINEA = new Color(230,232,224);
    private static final Duration MAX_SEPARACION = Duration.ofSeconds(10);
    private final Sensor sensor;
    private List<Medicion> mediciones = List.of();

    PanelGrafico(Sensor sensor) {
        this.sensor = sensor;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(360, 160));
        getAccessibleContext().setAccessibleName("Historial de " + sensor.nombre);
    }

    void actualizar(List<Medicion> nuevasMediciones) {
        mediciones = List.copyOf(nuevasMediciones);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(getFont().deriveFont(11f));
            List<Double> valores = mediciones.stream().map(sensor.lectura)
                    .filter(v -> v != null && Double.isFinite(v)).toList();

            if (valores.isEmpty()) {
                g.setColor(TEXTO);
                String mensaje = "Sin mediciones disponibles";
                g.drawString(mensaje, Math.max(8, (getWidth() - g.getFontMetrics().stringWidth(mensaje)) / 2),
                        getHeight() / 2);
                return;
            }

            double min = valores.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            double max = valores.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            double margen = Math.max((max - min) * .12, .05);
            double inferior = sensor == Sensor.TEMPERATURA ? min - margen : Math.max(0, min - margen);
            double superior = Math.max(max + margen, inferior + .1);
            int izquierda = Math.max(46, Math.max(g.getFontMetrics().stringWidth(Formato.numero(inferior)),
                    g.getFontMetrics().stringWidth(Formato.numero(superior))) + 12);
            int derecha = getWidth() - 14, arriba = 12, abajo = getHeight() - 30;
            if (derecha <= izquierda || abajo <= arriba) return;

            Instant inicio = mediciones.get(0).getFechaHora();
            Instant fin = mediciones.get(mediciones.size()-1).getFechaHora();
            long duracion = Math.max(1, Duration.between(inicio, fin).toMillis());
            for (int i = 0; i <= 4; i++) {
                double valor = inferior + (superior - inferior) * i / 4;
                int y = posicionY(valor, inferior, superior, arriba, abajo);
                g.setColor(LINEA);
                g.drawLine(izquierda, y, derecha, y);
                g.setColor(TEXTO);
                String etiqueta = Formato.numero(valor);
                g.drawString(etiqueta, izquierda - g.getFontMetrics().stringWidth(etiqueta) - 6, y + 4);
            }

            g.setColor(TEXTO);
            g.drawString(Formato.hora(inicio), izquierda, abajo + 18);
            if (!inicio.equals(fin)) {
                String etiqueta = Formato.hora(fin);
                g.drawString(etiqueta, derecha - g.getFontMetrics().stringWidth(etiqueta), abajo + 18);
            }

            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(sensor.color);
            Medicion anterior = null;
            int px = 0, py = 0;
            for (Medicion m : mediciones) {
                Double valor = sensor.lectura.apply(m);
                if (valor == null || !Double.isFinite(valor)) {
                    anterior = null;
                    continue;
                }
                int x = inicio.equals(fin) ? (izquierda + derecha) / 2
                        : izquierda + (int)Math.round(Duration.between(inicio, m.getFechaHora()).toMillis()
                        / (double)duracion * (derecha - izquierda));
                int y = posicionY(valor, inferior, superior, arriba, abajo);
                if (anterior != null && Duration.between(anterior.getFechaHora(), m.getFechaHora())
                        .compareTo(MAX_SEPARACION) <= 0) {
                    g.drawLine(px, py, x, y);
                }
                g.fillOval(x - 2, y - 2, 4, 4);
                anterior = m;
                px = x;
                py = y;
            }
        } finally {
            g.dispose();
        }
    }

    private int posicionY(double valor, double min, double max, int arriba, int abajo) {
        return abajo - (int)Math.round((valor - min) / (max - min) * (abajo - arriba));
    }
}
