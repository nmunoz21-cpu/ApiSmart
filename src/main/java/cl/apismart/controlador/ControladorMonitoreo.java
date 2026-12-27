package cl.apismart.controlador;

import cl.apismart.datos.RepositorioMediciones;
import cl.apismart.modelo.Medicion;
import cl.apismart.vista.VistaMonitoreo;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** Coordina el ciclo de actualización sin bloquear el hilo de Swing. */
public final class ControladorMonitoreo {
    private static final int INTERVALO_MS = 2000;
    private static final Duration MAX_EDAD = Duration.ofSeconds(15);
    private final RepositorioMediciones repositorio;
    private final VistaMonitoreo vista;
    private final String colmenaId;
    private final Timer temporizador;
    private SwingWorker<List<Medicion>, Void> tarea;
    private boolean cerrado;
    private boolean pendiente;

    public ControladorMonitoreo(RepositorioMediciones repositorio, VistaMonitoreo vista, String colmenaId) {
        this.repositorio = repositorio;
        this.vista = vista;
        this.colmenaId = colmenaId;
        this.temporizador = new Timer(INTERVALO_MS, e -> consultar());
        temporizador.setRepeats(false);
        vista.alActualizar(e -> solicitarActualizacion());
        vista.alCambiarLimite(e -> solicitarActualizacion());
        vista.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { detener(); }
        });
    }

    public void iniciar() {
        vista.setVisible(true);
        consultar();
    }

    private void solicitarActualizacion() {
        if (tarea != null) { pendiente = true; return; }
        consultar();
    }

    private void consultar() {
        if (cerrado || tarea != null) return;
        temporizador.stop();
        vista.mostrarOcupado(true);
        int limite = vista.getLimite();
        tarea = new SwingWorker<>() {
            @Override protected List<Medicion> doInBackground() throws Exception {
                return repositorio.consultar(colmenaId, limite);
            }
            @Override protected void done() {
                if (cerrado) return;
                try {
                    List<Medicion> datos = get();
                    vista.mostrarMediciones(datos);
                    actualizarEstado(datos);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vista.mostrarEstado("Consulta interrumpida", new Color(255,218,154));
                } catch (ExecutionException e) {
                    // Conserva las lecturas anteriores, pero informa que la conexión falló.
                    vista.mostrarEstado("Error de conexión", new Color(255,180,170));
                    System.err.println("ApiSmart: " + e.getCause());
                } finally {
                    tarea = null;
                    vista.mostrarOcupado(false);
                    if (pendiente) {
                        pendiente = false;
                        consultar();
                    } else if (!cerrado) {
                        temporizador.restart();
                    }
                }
            }
        };
        tarea.execute();
    }

    private void actualizarEstado(List<Medicion> datos) {
        if (datos.isEmpty()) {
            vista.mostrarEstado("Sin mediciones", new Color(255,218,154));
        } else if (Duration.between(datos.get(datos.size()-1).getFechaHora(), Instant.now()).compareTo(MAX_EDAD) > 0) {
            vista.mostrarEstado("Datos no recientes", new Color(255,218,154));
        } else {
            vista.mostrarEstado("Datos recientes", new Color(174,238,192));
        }
    }

    private void detener() {
        cerrado = true;
        temporizador.stop();
        if (tarea != null) tarea.cancel(true);
    }
}
