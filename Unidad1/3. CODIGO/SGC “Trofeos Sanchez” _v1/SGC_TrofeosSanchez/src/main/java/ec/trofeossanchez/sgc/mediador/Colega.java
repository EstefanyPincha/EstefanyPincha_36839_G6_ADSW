package ec.trofeossanchez.sgc.mediador;

import ec.trofeossanchez.sgc.modelo.Usuario;

/**
 * PATRÓN MEDIATOR — Colega (clase base).
 * <p>
 * Cada servicio del sistema es un colega: conoce únicamente al mediador y
 * nunca a los otros servicios. Cuando ocurre algo relevante lo notifica, y
 * cuando necesita un dato de otro módulo se lo pide al mediador.
 */
public abstract class Colega {

    protected final MediadorSGC mediador;

    protected Colega(MediadorSGC mediador) {
        this.mediador = mediador;
    }

    /** Avisa al mediador de un evento; el mediador decide quién debe reaccionar. */
    protected void notificar(Evento evento, Usuario actor, String detalle) {
        mediador.notificar(this, evento, actor, detalle);
    }
}
