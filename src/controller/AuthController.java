package controller;

import dao.UtenteDAO;
import model.Utente;
import util.PasswordUtil;

import javax.swing.SwingWorker;

public class AuthController {
    private final UtenteDAO dao = new UtenteDAO();
    private final Listener listener;

    public interface Listener {
        void onLoginRiuscito(Utente utente);
        void onLoginFallito(String motivo);
        void onRegistrazioneRiuscita(Utente utente);
        void onErrore(String operazione, Exception ex);
    }

    public AuthController(Listener listener) {
        this.listener = listener;
    }

    public void login(String username, String password) {
        new SwingWorker<Utente, Void>() {

            @Override
            protected Utente doInBackground() throws Exception {
                Utente u = dao.findByUsername(username);
                if (u == null) return null;
                //if (!u.getPassword().equals(password)) return null;
                if (!PasswordUtil.verifica(password, u.getPassword())) return null;
                return u;
            }

            @Override
            protected void done() {
                try {
                    Utente u = get();
                    if (u != null) listener.onLoginRiuscito(u);
                    else listener.onLoginFallito("Username o password errati");
                } catch (Exception ex) {
                    listener.onErrore("Login", ex);
                }
            }
        }.execute();
    }

    public void registra(String username, String password) {
        new SwingWorker<Utente, Void>() {

            @Override
            protected Utente doInBackground() throws Exception {
                if (dao.findByUsername(username) != null) {
                    throw new IllegalStateException("Username già esistente");
                }
                String hash = PasswordUtil.hash(password);
                return dao.insert(username, hash);
            }

            @Override
            protected void done() {
                try {
                    listener.onRegistrazioneRiuscita(get());
                } catch (Exception ex) {
                    listener.onErrore("Registrazione", ex);
                }
            }
        }.execute();
    }
}