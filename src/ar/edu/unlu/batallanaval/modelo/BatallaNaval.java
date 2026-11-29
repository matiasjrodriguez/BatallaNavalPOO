package ar.edu.unlu.batallanaval.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BatallaNaval implements IBatallaNaval {
    private final List<IObserver> observadores;
    private Jugador jugador1;
    private Jugador jugador2;
    private Jugador turnoActual;
    private Jugador ganador;
    private EstadoPartida estado;

    public BatallaNaval() {
        this.observadores = new ArrayList<>();
        this.estado = EstadoPartida.ESPERANDO_JUGADOR;
    }

    //Métodos de IObservable

    @Override
    public void agregarObserver(IObserver observer) {
        if (observer != null && !this.observadores.contains(observer)) {
            this.observadores.add(observer);
        }
    }

    @Override
    public void quitarObserver(IObserver observer) {
        this.observadores.remove(observer);
    }

    @Override
    public void notificar(EventoJuego evento) {
        for (IObserver observer : this.observadores) {
            observer.actualizar(evento);
        }
    }

    // Configuración de jugadores y flota

    @Override
    public void registrarJugador(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }

        if (this.estado != EstadoPartida.ESPERANDO_JUGADOR) {
            throw new IllegalStateException("La partida ya tiene los jugadores completos");
        }

        if (this.jugador1 == null) {
            this.jugador1 = new JugadorHumano(nombre);
            notificar(EventoJuego.JUGADOR_UNIDO);
        } else {
            if (this.jugador1.getNombre().equalsIgnoreCase(nombre)) {
                throw new IllegalArgumentException("Ya existe un jugador con ese nombre.");
            }
            this.jugador2 = new JugadorHumano(nombre);
            this.estado = EstadoPartida.CONFIGURANDO;
            notificar(EventoJuego.JUGADOR_UNIDO);
        }
    }

    @Override
    public void iniciarContraMaquina(String nombreJugador) {
        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }

        if (this.estado != EstadoPartida.ESPERANDO_JUGADOR) {
            throw new IllegalStateException("La partida ya fue iniciada.");
        }

        this.jugador1 = new JugadorHumano(nombreJugador);
        this.jugador2 = new JugadorMaquina("COMPUTADORA");
        this.jugador2.prepararFlota();
        this.estado = EstadoPartida.CONFIGURANDO;

        notificar(EventoJuego.JUGADOR_UNIDO);
    }

    @Override
    public boolean colocarBarco(String nombreJugador, TipoBarco tipo, Coordenada inicio, Orientacion orientacion) {
        if (this.estado != EstadoPartida.CONFIGURANDO) {
            throw new IllegalStateException("No se pueden colocar barcos en el estado actual.");
        }

        Jugador jugador = buscarJugador(nombreJugador);
        if (!getBarcosPendientes(nombreJugador).contains(tipo)) {
            throw new IllegalArgumentException("Ese tipo de barco ya fue colocado.");
        }

        boolean colocado = jugador.colocarBarco(new Barco(tipo), inicio, orientacion);

        if (colocado) {
            notificar(EventoJuego.BARCO_COLOCADO);
            verificarInicioPartida();
        }

        return colocado;
    }

    @Override
    public void prepararFlotaAleatoria(String nombreJugador) {
        if (this.estado != EstadoPartida.CONFIGURANDO) {
            throw new IllegalStateException("No se puede preparar la flota en el estado actual.");
        }

        Jugador jugador = buscarJugador(nombreJugador);
        if (!jugador.getTableroPropio().getBarcos().isEmpty()) {
            throw new IllegalStateException("El jugador ya comenzó a ubicar barcos manualmente.");
        }

        jugador.prepararFlota();
        notificar(EventoJuego.BARCO_COLOCADO);
        verificarInicioPartida();
    }

    private void verificarInicioPartida() {
        boolean j1listo = getBarcosPendientes(this.jugador1.getNombre()).isEmpty();
        boolean j2listo = getBarcosPendientes(this.jugador2.getNombre()).isEmpty();

        if (j1listo && j2listo) {
            this.estado =EstadoPartida.EN_CURSO;
            this.turnoActual = this.jugador1;
            notificar(EventoJuego.PARTIDA_INICIADA);
        }
    }

    //Lógica de turnos y disparos

    @Override
    public ResultadoDisparo disparar(String nombreJugador, Coordenada coordenada) {
        if (this.estado != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no está en curso.");
        }

        Jugador atacante = buscarJugador(nombreJugador);
        if (atacante != this.turnoActual) {
            throw new IllegalStateException("No es tu turno");
        }

        Jugador defensor = obtenerRival(atacante);
        ResultadoDisparo resultado = procesarAtaque(atacante, defensor, coordenada);

        if (this.estado == EstadoPartida.EN_CURSO && this.turnoActual instanceof JugadorMaquina) {
            JugadorMaquina maquina = (JugadorMaquina) this.turnoActual;
            Coordenada tiroMaquina = maquina.elegirCoordenadaDisparo();
            procesarAtaque(maquina, atacante, tiroMaquina);
        }

        return resultado;
    }

    private ResultadoDisparo procesarAtaque(Jugador atacante, Jugador defensor, Coordenada coordenada) {
        ResultadoDisparo resultado = defensor.recibirDisparo(coordenada);
        if (resultado == ResultadoDisparo.REPETIDO) {
            throw new IllegalArgumentException("Ya disparaste a esa coordenada");
        }

        atacante.registrarDisparo(coordenada, resultado);

        if (defensor.perdio()) {
            this.ganador = atacante;
            this.estado = EstadoPartida.FINALIZADA;
            notificar(EventoJuego.PARTIDA_FINALIZADA);
        } else {
            this.turnoActual = defensor;
            notificar(EventoJuego.DISPARO_REALIZADO);
        }

        return resultado;
    }

    //Consultas de estado para la Vista y el Controlador

    @Override
    public List<TipoBarco> getBarcosPendientes(String nombreJugador) {
        Jugador jugador = buscarJugador(nombreJugador);
        List<TipoBarco> pendientes = new ArrayList<>(Arrays.asList(TipoBarco.values()));

        for (Barco barco : jugador.getTableroPropio().getBarcos()) {
            pendientes.remove(barco.getTipo());
        }

        return pendientes;
    }

    @Override
    public EstadoCasillero[][] getVistaTableroPropio(String nombreJugador) {
        Jugador jugador = buscarJugador(nombreJugador);
        return extraerMatrizVisible(jugador.getTableroPropio(), false);
    }

    @Override
    public EstadoCasillero[][] getVistaTableroRival(String nombreJugador) {
        Jugador jugador = buscarJugador(nombreJugador);
        Jugador rival = obtenerRival(jugador);
        return extraerMatrizVisible(rival.getTableroPropio(), true);
    }

    private EstadoCasillero[][] extraerMatrizVisible(Tablero tablero, boolean ocultarBarcos) {
        int tamanio = tablero.getTamanio();
        EstadoCasillero[][] vista = new EstadoCasillero[tamanio][tamanio];

        for (int fila = 0; fila < tamanio; fila++) {
            for (int col = 0; col < tamanio; col++) {
                vista[fila][col] = tablero.getCasillero(new Coordenada(fila, col)).getEstadoVisible(ocultarBarcos);
            }
        }

        return vista;
    }

    @Override
    public EstadoPartida getEstadoPartida() {
        return this.estado;
    }

    @Override
    public String getNombreTurnoActual() {
        if (this.turnoActual == null) {
            return null;
        }

        return this.turnoActual.getNombre();
    }

    @Override
    public String getNombreGanador() {
        if (this.ganador == null) {
            return null;
        }

        return this.ganador.getNombre();
    }

    private Jugador buscarJugador(String nombre) {
        if (this.jugador1 != null && this.jugador1.getNombre().equalsIgnoreCase(nombre)) {
            return this.jugador1;
        }

        if (this.jugador2 != null && this.jugador2.getNombre().equalsIgnoreCase(nombre)) {
            return this.jugador2;
        }

        throw new IllegalArgumentException("Jugador no encontrado en la partida: " + nombre);
    }

    private Jugador obtenerRival(Jugador jugador) {
        if (jugador == this.jugador1) {
            return this.jugador2;
        }
        return this.jugador1;
    }
}
