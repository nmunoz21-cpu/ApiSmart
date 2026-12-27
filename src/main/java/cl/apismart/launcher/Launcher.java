package cl.apismart.launcher;

import cl.apismart.controlador.ControladorMonitoreo;
import cl.apismart.datos.RepositorioMediciones;
import cl.apismart.datos.RepositorioMedicionesHttp;
import cl.apismart.vista.VistaMonitoreo;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Launcher {
    private static final String URL_SERVIDOR = "http://127.0.0.1:5000";
    private static final String COLMENA_ID = "COL001";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Si no se encuentra el tema del sistema, se conserva el predeterminado.
            }
            RepositorioMediciones repositorio = new RepositorioMedicionesHttp(URL_SERVIDOR);
            VistaMonitoreo vista = new VistaMonitoreo(COLMENA_ID, URL_SERVIDOR);
            ControladorMonitoreo controlador = new ControladorMonitoreo(repositorio, vista, COLMENA_ID);
            controlador.iniciar();
        });
    }
}
