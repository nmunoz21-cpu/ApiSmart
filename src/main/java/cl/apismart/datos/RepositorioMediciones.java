package cl.apismart.datos;

import cl.apismart.modelo.Medicion;
import java.io.IOException;
import java.util.List;

/** Contrato de consulta, independiente del protocolo y de la interfaz gráfica. */
public interface RepositorioMediciones {
    List<Medicion> consultar(String colmenaId, int limite)
            throws IOException, InterruptedException;
}
