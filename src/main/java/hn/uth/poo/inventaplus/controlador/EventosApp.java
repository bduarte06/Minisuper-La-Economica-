package hn.uth.poo.inventaplus.controlador;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventosApp {

    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private EventosApp() {
    }

    public static void registrar(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void quitar(Runnable listener) {
        LISTENERS.remove(listener);
    }

    public static void notificarCambio() {
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (RuntimeException e) {

            }
        }
    }
}

