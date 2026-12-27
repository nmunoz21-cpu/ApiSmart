package cl.apismart.vista;

import cl.apismart.modelo.Medicion;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Presenta los datos. No realiza conexiones HTTP ni consultas a MongoDB. */
public final class VistaMonitoreo extends JFrame {
    private static final Color FONDO = new Color(245,244,239);
    private static final Color VERDE = new Color(39,55,44);
    private static final Color MIEL = new Color(233,180,66);
    private static final Color TEXTO = new Color(36,41,36);
    private static final Color MUTED = new Color(98,106,96);
    private static final Color BORDE = new Color(229,229,220);

    private final JLabel estado = etiqueta("Conectando...", 13, Font.BOLD, Color.WHITE);
    private final JLabel fecha = etiqueta("Última medición: —", 13, Font.PLAIN, MUTED);
    private final JLabel rango = etiqueta("Esperando mediciones...", 12, Font.PLAIN, MUTED);
    private final JComboBox<Integer> limite = new JComboBox<>(new Integer[]{30,60,120,200});
    private final JButton actualizar = new JButton("Actualizar ahora");
    private final Map<Sensor, JLabel> valores = new EnumMap<>(Sensor.class);
    private final Map<Sensor, PanelGrafico> graficos = new EnumMap<>(Sensor.class);
    private final DefaultTableModel tabla = new DefaultTableModel(
            new String[]{"Fecha y hora","Temperatura (°C)","Humedad (%)","Luz (lux)","Sonido RMS"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public VistaMonitoreo(String colmenaId, String urlServidor) {
        super("ApiSmart | Escritorio");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(780, 580));
        setSize(1120, 880);
        setLocationRelativeTo(null);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearCabecera(urlServidor), BorderLayout.NORTH);
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(FONDO);
        contenido.setBorder(new EmptyBorder(22,24,18,24));
        contenido.add(crearResumen(colmenaId));
        contenido.add(Box.createVerticalStrut(16));
        contenido.add(crearTarjetas());
        contenido.add(Box.createVerticalStrut(24));
        contenido.add(crearFiltros());
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(crearGraficos());
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(crearTabla());
        contenido.add(Box.createVerticalStrut(12));
        JLabel nota = etiqueta("Sonido RMS: intensidad relativa, no decibelios ni cantidad de abejas.",
                12, Font.PLAIN, MUTED);
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(nota);

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(20);
        raiz.add(desplazamiento, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel crearCabecera(String urlServidor) {
        JPanel panel = new JPanel(new BorderLayout(15,0));
        panel.setBackground(VERDE);
        panel.setBorder(new CompoundBorder(new MatteBorder(0,0,4,0,MIEL), new EmptyBorder(14,24,14,24)));
        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.add(etiqueta("ApiSmart", 23, Font.BOLD, Color.WHITE));
        marca.add(etiqueta("Monitoreo apícola  ·  " + urlServidor, 12, Font.PLAIN, new Color(211,222,212)));
        panel.add(marca, BorderLayout.WEST);
        estado.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(estado, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearResumen(String colmenaId) {
        JPanel panel = fila();
        panel.add(etiqueta("Colmena " + colmenaId, 30, Font.BOLD, TEXTO), BorderLayout.WEST);
        panel.add(fecha, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearTarjetas() {
        JPanel panel = new JPanel(new GridLayout(1,4,12,0));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        for (Sensor sensor : Sensor.values()) {
            JPanel tarjeta = tarjeta(sensor.color);
            tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
            tarjeta.add(etiqueta(sensor.nombre, 14, Font.BOLD, MUTED));
            tarjeta.add(Box.createVerticalStrut(10));
            JLabel valor = etiqueta("—", 29, Font.BOLD, sensor.color);
            valores.put(sensor, valor);
            tarjeta.add(valor);
            panel.add(tarjeta);
        }
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        return panel;
    }

    private JPanel crearFiltros() {
        JPanel panel = fila();
        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        texto.add(etiqueta("Historial reciente", 19, Font.BOLD, TEXTO));
        texto.add(rango);
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        controles.setOpaque(false);
        controles.add(etiqueta("Registros", 12, Font.PLAIN, MUTED));
        limite.setSelectedItem(60);
        controles.add(limite);
        controles.add(actualizar);
        panel.add(texto, BorderLayout.WEST);
        panel.add(controles, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearGraficos() {
        JPanel panel = new JPanel(new GridLayout(2,2,12,12));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        for (Sensor sensor : Sensor.values()) {
            JPanel tarjeta = tarjeta(BORDE);
            tarjeta.setLayout(new BorderLayout(0,6));
            tarjeta.add(etiqueta(sensor.titulo(), 15, Font.BOLD, TEXTO), BorderLayout.NORTH);
            PanelGrafico grafico = new PanelGrafico(sensor);
            graficos.put(sensor,grafico);
            tarjeta.add(grafico, BorderLayout.CENTER);
            panel.add(tarjeta);
        }
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 410));
        return panel;
    }

    private JPanel crearTabla() {
        JPanel panel = tarjeta(BORDE);
        panel.setLayout(new BorderLayout(0,10));
        panel.add(etiqueta("Últimos cinco registros", 17, Font.BOLD, TEXTO), BorderLayout.NORTH);
        JTable registros = new JTable(tabla);
        registros.setRowHeight(25);
        registros.setFillsViewportHeight(true);
        registros.getTableHeader().setReorderingAllowed(false);
        registros.getColumnModel().getColumn(0).setPreferredWidth(180);
        JScrollPane scroll = new JScrollPane(registros);
        scroll.setPreferredSize(new Dimension(650, 154));
        panel.add(scroll, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));
        return panel;
    }

    private JPanel fila() {
        JPanel panel = new JPanel(new BorderLayout(12,0));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        return panel;
    }

    private JPanel tarjeta(Color acento) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDE),
                new CompoundBorder(new MatteBorder(3,0,0,0,acento),
                        new EmptyBorder(12,14,12,14))));
        return panel;
    }

    private static JLabel etiqueta(String texto, int tam, int estilo, Color color) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font(Font.SANS_SERIF, estilo, tam));
        label.setForeground(color);
        return label;
    }

    public void mostrarMediciones(List<Medicion> mediciones) {
        Medicion ultima = mediciones.isEmpty() ? null : mediciones.get(mediciones.size()-1);
        for (Sensor sensor : Sensor.values()) {
            Double valor = ultima == null ? null : sensor.lectura.apply(ultima);
            valores.get(sensor).setText(Formato.numero(valor)
                    + (valor != null && !sensor.unidad.isEmpty() ? " " + sensor.unidad : ""));
            graficos.get(sensor).actualizar(mediciones);
        }
        fecha.setText(ultima == null ? "Última medición: —"
                : "Última medición: " + Formato.fecha(ultima.getFechaHora()) + " (Chile)");
        rango.setText(ultima == null ? "No hay registros"
                : mediciones.size() + " registros  ·  " + Formato.hora(mediciones.get(0).getFechaHora())
                + " – " + Formato.hora(ultima.getFechaHora()));

        tabla.setRowCount(0);
        for (int i=mediciones.size()-1; i >= Math.max(0,mediciones.size()-5); i--) {
            Medicion m = mediciones.get(i);
            tabla.addRow(new Object[]{Formato.fecha(m.getFechaHora()), Formato.numero(m.getTemperatura()),
                    Formato.numero(m.getHumedad()), Formato.numero(m.getLuminosidad()), Formato.numero(m.getSonidoRms())});
        }
    }

    public void mostrarEstado(String mensaje, Color color) {
        estado.setText(mensaje);
        estado.setForeground(color);
    }

    public void mostrarOcupado(boolean ocupado) { actualizar.setEnabled(!ocupado); }
    public int getLimite() { return (Integer) limite.getSelectedItem(); }
    public void alActualizar(ActionListener listener) { actualizar.addActionListener(listener); }
    public void alCambiarLimite(ActionListener listener) { limite.addActionListener(listener); }
}
