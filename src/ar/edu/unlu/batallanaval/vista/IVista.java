package ar.edu.unlu.batallanaval.vista;

import ar.edu.unlu.batallanaval.controlador.Controlador;
import ar.edu.unlu.batallanaval.modelo.EstadoCasillero;
import ar.edu.unlu.batallanaval.modelo.TipoBarco;

import java.util.List;

public interface IVista {
    void setControlador(Controlador controlador);
    void iniciar();

    void mostrarTableroPropio(EstadoCasillero[][] tablero);
    void mostrarTableros(EstadoCasillero[][] tableroPropio, EstadoCasillero[][] tableroRival);
    void mostrarBarcosPendientes(List<TipoBarco> pendientes);

    void notificarTurno(String nombreTurnoActual, boolean esMiTurno);
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void mostrarFinPartida(String nombreGanador);
}
