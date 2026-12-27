package cl.apismart.vista;

import cl.apismart.modelo.Medicion;
import java.awt.Color;
import java.util.function.Function;

/** Configuración visual de cada variable, compartida por tarjetas y gráficos. */
enum Sensor {
    TEMPERATURA("Temperatura", "°C", new Color(164,78,35), Medicion::getTemperatura),
    HUMEDAD("Humedad", "%", new Color(34,108,154), Medicion::getHumedad),
    LUZ("Luminosidad", "lux", new Color(146,104,0), Medicion::getLuminosidad),
    SONIDO("Sonido RMS", "", new Color(116,82,156), Medicion::getSonidoRms);

    final String nombre;
    final String unidad;
    final Color color;
    final Function<Medicion, Double> lectura;

    Sensor(String nombre, String unidad, Color color, Function<Medicion, Double> lectura) {
        this.nombre = nombre;
        this.unidad = unidad;
        this.color = color;
        this.lectura = lectura;
    }

    String titulo() {
        return unidad.isEmpty() ? nombre : nombre + " (" + unidad + ")";
    }
}
