package ar.edu.unlu.batallanaval.vista;

import ar.edu.unlu.batallanaval.controlador.Controlador;
import ar.edu.unlu.batallanaval.modelo.EstadoPartida;
import ar.edu.unlu.batallanaval.modelo.*;

import java.util.List;
import java.util.Scanner;

public class VistaConsola implements IVista{
    private Controlador controlador;
    private final Scanner scanner;

    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        System.out.println("=========================================");
        System.out.println("             BATALLA NAVAL               ");
        System.out.println("=========================================");

        configurarPartida();

        if (this.controlador.getEstadoPartida() == EstadoPartida.CONFIGURANDO) {
            ubicarFlota();
        }

        if (this.controlador.getEstadoPartida() == EstadoPartida.EN_CURSO) {
            jugarTurnos();
        }
    }

    private void configurarPartida() {
        while (this.controlador.getEstadoPartida() == EstadoPartida.ESPERANDO_JUGADOR) {
            System.out.print("Ingresá tu nombre: ");
            String nombre = this.scanner.nextLine().trim();
            this.controlador.iniciarContraMaquina(nombre);
        }
    }

    private void ubicarFlota() {
        while (this.controlador.getEstadoPartida() == EstadoPartida.CONFIGURANDO
            && !this.controlador.getBarcosPendientes().isEmpty()) {

            System.out.println("\n¿Cómo querés ubicar tu flota?");
            System.out.println("1. Ubicar flota al azar");
            System.out.println("2. Ubicar barcos manualmente");
            System.out.print("Opción: ");
            String opcion = this.scanner.nextLine().trim();

            if (opcion.equals("1")) {
                this.controlador.prepararFlotaAleatoria();
            } else if (opcion.equals("2")) {
                ubicarBarcosManualmente();
            } else {
                mostrarError("Opción inválida. Elegí 1 o 2.");
            }
        }
    }
    private void ubicarBarcosManualmente() {
        while (this.controlador.getEstadoPartida() == EstadoPartida.CONFIGURANDO
            && !this.controlador.getBarcosPendientes().isEmpty()) {

            TipoBarco actual = this.controlador.getBarcosPendientes().get(0);
            System.out.println("\nUbicando: " + actual + " (Longitud: " + actual.getLongitud() + ")");

            Coordenada inicio = pedirCoordenada("Coordenada inicial (ej. A1, C5): ");
            Orientacion orientacion = pedirOrientacion();

            this.controlador.colocarBarco(actual, inicio, orientacion);
        }
    }

    private void jugarTurnos() {
        while (this.controlador.getEstadoPartida() == EstadoPartida.EN_CURSO) {
            if (this.controlador.esMiTurno()) {
                Coordenada objetivo = pedirCoordenada("\nIngresá coordenada de disparo (ej. D4): ");
                this.controlador.disparar(objetivo);
            }
        }
    }

    //Lectura y validación de entrada de usuario

    private Coordenada pedirCoordenada(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = this.scanner.nextLine().trim().toUpperCase();

            if (entrada.length() >= 2 && entrada.length() <= 3){
                char letraFila = entrada.charAt(0);
                String numeroColTexto = entrada.substring(1);

                if (letraFila >= 'A' && letraFila <= 'J') {
                    try {
                        int fila = letraFila - 'A';
                        int col = Integer.parseInt(numeroColTexto) - 1;
                        if (col >= 0 && col < 10) {
                            return new Coordenada(fila, col);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            mostrarError("Formato inválido. Usá una letra (A-J) seguida de un número (1-10), por ejemplo: B3.");
        }
    }

    private Orientacion pedirOrientacion() {
        while (true) {
            System.out.print("Orientación ([H]orizontal / [V]ertical): ");
            String entrada = this.scanner.nextLine().trim().toUpperCase();

            if (entrada.equals("H")) {
                return Orientacion.HORIZONTAL;
            }

            if (entrada.equals("V")) {
                return Orientacion.VERTICAL;
            }

            mostrarError("Orientación inválida. Ingresá H o V.");
        }
    }

    //Métodos de IVista

    @Override
    public void mostrarTableroPropio(EstadoCasillero[][] tablero) {
        System.out.println("\n---TU TABLERO---");
        imprimirGrilla(tablero);
    }

    @Override
    public void mostrarTableros(EstadoCasillero[][] tableroPropio, EstadoCasillero[][] tableroRival) {
        System.out.println("\n================ ESTADO DE LA BATALLA ================");
        System.out.println("--- TU FLOTA ---");
        imprimirGrilla(tableroPropio);
        System.out.println("\n--- RADAR ENEMIGO ---");
        imprimirGrilla(tableroRival);
        System.out.println("Referencias: [.] Sin explorar  [~] Agua  [B] Barco  [X] Tocado  [#] Hundido");
    }

    private void imprimirGrilla(EstadoCasillero[][] grilla) {
        System.out.print("   ");
        for (int col = 1; col <= grilla.length; col++) {
            System.out.printf("%2d ", col);
        }
        System.out.println();

        for (int fila = 0; fila < grilla.length; fila++) {
            char letraFila = (char) ('A' + fila);
            System.out.print(" " + letraFila + " ");

            for (int col = 0; col < grilla[fila].length; col++) {
                System.out.print(" " + simboloDe(grilla[fila][col]) + " ");
            }
            System.out.println();
        }
    }

    private char simboloDe(EstadoCasillero estado) {
        return switch (estado) {
            case SIN_EXPLORAR -> '.';
            case AGUA -> '~';
            case BARCO -> 'B';
            case TOCADO -> 'X';
            case HUNDIDO -> '#';
        };
    }

    @Override
    public void mostrarBarcosPendientes(List<TipoBarco> pendientes) {
        System.out.println("Barcos pendientes por ubicar: " + pendientes);
    }

    @Override
    public void notificarTurno(String nombreTurnoActual, boolean esMiTurno) {
        if (esMiTurno) {
            System.out.println("\n>>> ES TU TURNO (" + nombreTurnoActual + ") <<<");
        } else {
            System.out.println("\nTurno de: " + nombreTurnoActual);
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println("[INFO] " + mensaje);
    }

    @Override
    public void mostrarError(String error) {
        System.out.println("[ERROR] " + error);
    }

    @Override
    public void mostrarFinPartida(String nombreGanador) {
        System.out.println("\n=========================================");
        System.out.println("  ¡PARTIDA FINALIZADA! Ganador: " + nombreGanador);
        System.out.println("=========================================");
    }
}
