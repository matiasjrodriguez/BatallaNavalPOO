package ar.edu.unlu.batallanaval.controlador;

import ar.edu.unlu.batallanaval.modelo.*;
import ar.edu.unlu.batallanaval.vista.IVista;

import java.util.Collections;
import java.util.List;

public class Controlador implements IObserver {
    private final IBatallaNaval modelo;
    private final IVista vista;
    private String nombreJugador;

    public Controlador(IBatallaNaval modelo, IVista vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.vista.setControlador(this);
        this.modelo.agregarObserver(this);
    }

    //Acciones iniciadas desde la vista

    public void registrarJugador(String nombre) {
        try {
            this.nombreJugador = nombre;
            this.modelo.registrarJugador(nombre);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.nombreJugador = null;
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void iniciarContraMaquina(String nombre) {
        try {
            this.nombreJugador = nombre;
            this.modelo.iniciarContraMaquina(nombre);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.nombreJugador = null;
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void colocarBarco(TipoBarco tipo, Coordenada inicio, Orientacion orientacion) {
        try {
            boolean colocado = this.modelo.colocarBarco(this.nombreJugador, tipo, inicio, orientacion);
            if (!colocado) {
                this.vista.mostrarError("Posición inválida: el barco se sale del tablero o se superpone con otro.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void prepararFlotaAleatoria() {
        try {
            this.modelo.prepararFlotaAleatoria(this.nombreJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void disparar(Coordenada coordenada) {
        try {
            ResultadoDisparo resultado = this.modelo.disparar(this.nombreJugador, coordenada);
            this.vista.mostrarMensaje("Resultado de tu disparo: " + resultado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    //Consulta de estados para la vista

    public EstadoPartida getEstadoPartida() {
        return this.modelo.getEstadoPartida();
    }

    public boolean esMiTurno() {
        if (this.nombreJugador == null) {
            return false;
        }
        return this.nombreJugador.equalsIgnoreCase(this.modelo.getNombreTurnoActual());
    }

    public List<TipoBarco> getBarcosPendientes() {
        if (this.nombreJugador == null) {
            return Collections.emptyList();
        }
        return this.modelo.getBarcosPendientes(this.nombreJugador);
    }

    public String getNombreJugador() {
        return this.nombreJugador;
    }

    //Notificaciones del modelo - observer

    @Override
    public void actualizar(EventoJuego evento) {
        if (this.nombreJugador == null) {
            return;
        }

        switch (evento) {
            case JUGADOR_UNIDO -> {
                if (this.modelo.getEstadoPartida() == EstadoPartida.ESPERANDO_JUGADOR) {
                    this.vista.mostrarMensaje("Registado como " + this.nombreJugador + ". Esperando al rival...");
                } else if (this.modelo.getEstadoPartida() == EstadoPartida.CONFIGURANDO) {
                    this.vista.mostrarMensaje("¡Rival listo! Es momento de ubicar tu flota.");
                    this.vista.mostrarTableroPropio(this.modelo.getVistaTableroPropio(this.nombreJugador));
                    this.vista.mostrarBarcosPendientes(this.modelo.getBarcosPendientes(this.nombreJugador));
                }
            }

            case BARCO_COLOCADO -> {
                this.vista.mostrarTableroPropio(this.modelo.getVistaTableroPropio(this.nombreJugador));
                List<TipoBarco> pendientes = this.modelo.getBarcosPendientes(this.nombreJugador);
                if (!pendientes.isEmpty()) {
                    this.vista.mostrarBarcosPendientes(pendientes);
                } else if (this.modelo.getEstadoPartida() == EstadoPartida.CONFIGURANDO) {
                    this.vista.mostrarMensaje("Flota completa. Esperando a que el rival termine de ubicar sus barcos...");
                }
            }

            case PARTIDA_INICIADA -> {
                this.vista.mostrarMensaje("¡Comienza la batalla!");
                actualizarTablerosYTurno();
            }

            case DISPARO_REALIZADO -> {
                actualizarTablerosYTurno();
            }

            case PARTIDA_FINALIZADA -> {
                this.vista.mostrarTableros(
                        this.modelo.getVistaTableroPropio(this.nombreJugador),
                        this.modelo.getVistaTableroRival(this.nombreJugador)
                );
                this.vista.mostrarFinPartida(this.modelo.getNombreGanador());
            }
        }
    }

    private void actualizarTablerosYTurno() {
        this.vista.mostrarTableros(
                this.modelo.getVistaTableroPropio(this.nombreJugador),
                this.modelo.getVistaTableroRival(this.nombreJugador)
        );

        String turno = this.modelo.getNombreTurnoActual();
        this.vista.notificarTurno(turno, esMiTurno());
    }
}
