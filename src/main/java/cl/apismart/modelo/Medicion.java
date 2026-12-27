package cl.apismart.modelo;

import java.time.Instant;
import java.util.Objects;

/** Lectura de una estación apícola. Los valores nulos representan sensores sin dato. */
public final class Medicion {
    private final String colmenaId;
    private final Instant fechaHora;
    private final Double temperatura;
    private final Double humedad;
    private final Double luminosidad;
    private final Double sonidoRms;

    public Medicion(String colmenaId, Instant fechaHora, Double temperatura,
                    Double humedad, Double luminosidad, Double sonidoRms) {
        this.colmenaId = Objects.requireNonNull(colmenaId);
        this.fechaHora = Objects.requireNonNull(fechaHora);
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.luminosidad = luminosidad;
        this.sonidoRms = sonidoRms;
    }

    public String getColmenaId() { return colmenaId; }
    public Instant getFechaHora() { return fechaHora; }
    public Double getTemperatura() { return temperatura; }
    public Double getHumedad() { return humedad; }
    public Double getLuminosidad() { return luminosidad; }
    public Double getSonidoRms() { return sonidoRms; }
}
