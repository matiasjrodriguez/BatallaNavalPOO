package ar.edu.unlu.batallanaval.modelo;

import java.util.List;

public interface IBatallaNaval extends IObservable {
    void registrarJugador(String nombre);
    void iniciarContraMaquina(String nombreJugador);

    boolean colocarBarco(String nombreJugador, TipoBarco tipo, Coordenada inicio, Orientacion orientacion);
    void prepararFlotaAleatoria(String nombreJugador);

    ResultadoDisparo disparar(String nombreJugador, Coordenada coordenada);

    EstadoPartida getEstadoPartida();
    String getNombreTurnoActual();
    String getNombreGanador();
    List<TipoBarco> getBarcosPendientes(String nombreJugador);

    EstadoCasillero[][] getVistaTableroPropio(String nombreJugador);
    EstadoCasillero[][] getVistaTableroRival(String nombreJugador);
}
