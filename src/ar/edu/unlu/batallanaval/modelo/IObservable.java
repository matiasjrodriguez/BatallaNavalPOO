package ar.edu.unlu.batallanaval.modelo;

public interface IObservable {
    void agregarObserver(IObserver observer);
    void quitarObserver(IObserver observer);
    void notificar(EventoJuego evento);
}
