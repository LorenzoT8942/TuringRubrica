package controller;

import dao.PersonaDAO;
import model.Persona;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class RubricaController {
    private final PersonaDAO dao = new PersonaDAO();
    private int utenteId;

    /** Callback per notificare la view sui risultati. */
    public interface Listener {
        void onPersoneCaricate(List<Persona> persone);
        void onPersonaCreata(Persona p);
        void onPersonaAggiornata(Persona p);
        void onPersonaEliminata(Persona p);
        void onErrore(String operazione, Exception ex);
    }

    private final Listener listener;

    public RubricaController(int utenteId, Listener listener) {
        this.utenteId = utenteId;
        this.listener = listener;
    }

    public void caricaTutte() {
        eseguiAsync(() -> dao.findByUtente(utenteId),
                listener::onPersoneCaricate, "Caricamento");
    }

    public void elimina(Persona p) {
        eseguiAsync(() -> { dao.delete(p.getId(), utenteId); return p; },
                listener::onPersonaEliminata, "Eliminazione");
    }

    public void crea(Persona p) {
        eseguiAsync(
                () -> { dao.insert(p); return p; },
                listener::onPersonaCreata,
                "Inserimento"
        );
    }

    public void aggiorna(Persona p) {
        eseguiAsync(
                () -> { dao.update(p); return p; },
                listener::onPersonaAggiornata,
                "Aggiornamento"
        );
    }

    /** Helper che esegue qualsiasi operazione in background. */
    private <T> void eseguiAsync(OperazioneDb<T> op,
                                 Consumer<T> onSuccess,
                                 String nomeOperazione) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return op.esegui();
            }
            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    listener.onErrore(nomeOperazione, ex);
                }
            }
        }.execute();
    }

    @FunctionalInterface
    private interface OperazioneDb<T> {
        T esegui() throws Exception;
    }
}
