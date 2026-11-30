package ar.edu.unlu.batallanaval;

import ar.edu.unlu.batallanaval.controlador.Controlador;
import ar.edu.unlu.batallanaval.modelo.BatallaNaval;
import ar.edu.unlu.batallanaval.modelo.IBatallaNaval;
import ar.edu.unlu.batallanaval.vista.IVista;
import ar.edu.unlu.batallanaval.vista.VistaConsola;

public class Main {
    public static void main(String[] args) {
        IBatallaNaval modelo = new BatallaNaval();
        IVista vista = new VistaConsola();
        new Controlador(modelo, vista);

        vista.iniciar();
    }
}
