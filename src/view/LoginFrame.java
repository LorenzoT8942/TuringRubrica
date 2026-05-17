package view;

import controller.AuthController;
import model.Utente;
import util.IconaVettoriale;
import util.Stile;
import view.RubricaFrame;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame implements AuthController.Listener {

    private final ModernTextField     usernameField = new ModernTextField(18);
    private final ModernPasswordField  passwordField = new ModernPasswordField(18);
    private final AuthController        controller;
    private boolean modalitaRegistrazione = false;

    private JLabel titoloLabel;
    private JLabel sottotitoloLabel;
    private PrimaryButton azionePrincipale;
    private SecondaryButton azioneSecondaria;

    public LoginFrame() {
        controller = new AuthController(this);

        setTitle("Rubrica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(420, 560);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Stile.SFONDO_APP);
        setLayout(new GridBagLayout());   // centra il pannello principale

        add(creaPannelloLogin());
        aggiornaModo();   // imposta i testi corretti
    }

    private JPanel creaPannelloLogin() {
        JPanel pannello = new JPanel();
        pannello.setLayout(new BoxLayout(pannello, BoxLayout.Y_AXIS));
        pannello.setBackground(Stile.SFONDO_APP);
        pannello.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // === Logo ===
        JLabel logo = new JLabel(creaLogoLabel());
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // === Titolo + sottotitolo ===
        titoloLabel = new JLabel("Bentornato");
        titoloLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titoloLabel.setForeground(Stile.TESTO_PRIMARIO);
        titoloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        sottotitoloLabel = new JLabel("Accedi per gestire la tua rubrica");
        sottotitoloLabel.setFont(Stile.FONT_NORMALE);
        sottotitoloLabel.setForeground(Stile.TESTO_SECONDARIO);
        sottotitoloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // === Campi ===
        JLabel usernameCaption = etichettaCampo("Username");
        JLabel passwordCaption = etichettaCampo("Password");
        usernameCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordCaption.setAlignmentX(Component.CENTER_ALIGNMENT);

        // === Bottoni ===
        azionePrincipale = new PrimaryButton("Accedi", Stile.BLU, Stile.BLU_HOVER);
        azionePrincipale.setAlignmentX(Component.CENTER_ALIGNMENT);
        // forza il bottone a riempire la larghezza
        azionePrincipale.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        azionePrincipale.addActionListener(e -> esegui());

        azioneSecondaria = new SecondaryButton("Non hai un account? Registrati");
        azioneSecondaria.setAlignmentX(Component.CENTER_ALIGNMENT);
        azioneSecondaria.addActionListener(e -> cambiaModo());

        // Enter sul campo password = click sul bottone primario
        getRootPane().setDefaultButton(azionePrincipale);

        // === Assemblaggio ===
        pannello.add(logo);
        pannello.add(spazio(16));
        pannello.add(titoloLabel);
        pannello.add(spazio(6));
        pannello.add(sottotitoloLabel);
        pannello.add(spazio(28));
        pannello.add(usernameCaption);
        pannello.add(spazio(4));
        pannello.add(usernameField);
        pannello.add(spazio(14));
        pannello.add(passwordCaption);
        pannello.add(spazio(4));
        pannello.add(passwordField);
        pannello.add(spazio(24));
        pannello.add(azionePrincipale);
        pannello.add(spazio(8));
        pannello.add(azioneSecondaria);

        return pannello;
    }

    /** Cerchio blu con dentro l'icona della rubrica (il "logo"). */
    private Icon creaLogoLabel() {
        int dim = 72;
        return new Icon() {
            @Override public int getIconWidth()  { return dim; }
            @Override public int getIconHeight() { return dim; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // cerchio blu
                g2.setColor(Stile.BLU);
                g2.fillOval(x, y, dim, dim);
                // icona dentro
                Icon ico = new IconaVettoriale(IconaVettoriale.Tipo.RUBRICA, 36, Color.WHITE);
                ico.paintIcon(c, g2, x + (dim - 36) / 2, y + (dim - 36) / 2);
                g2.dispose();
            }
        };
    }

    private JLabel etichettaCampo(String testo) {
        JLabel l = new JLabel(testo);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(Stile.TESTO_SECONDARIO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private Component spazio(int altezza) {
        return Box.createRigidArea(new Dimension(0, altezza));
    }

    private void cambiaModo() {
        modalitaRegistrazione = !modalitaRegistrazione;
        aggiornaModo();
    }

    private void aggiornaModo() {
        if (modalitaRegistrazione) {
            titoloLabel.setText("Crea un account");
            sottotitoloLabel.setText("Registrati per iniziare");
            azionePrincipale.setText("Registrati");
            azioneSecondaria.setText("Hai già un account? Accedi");
        } else {
            titoloLabel.setText("Bentornato");
            sottotitoloLabel.setText("Accedi per gestire la tua rubrica");
            azionePrincipale.setText("Accedi");
            azioneSecondaria.setText("Non hai un account? Registrati");
        }
    }

    private void esegui() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        if (u.isBlank() || p.isBlank()) {
            JOptionPane.showMessageDialog(this, "Compila entrambi i campi.");
            return;
        }
        if (modalitaRegistrazione) {
            if (p.length() < 6) {
                JOptionPane.showMessageDialog(this, "Password di almeno 6 caratteri.");
                return;
            }
            controller.registra(u, p);
        } else {
            controller.login(u, p);
        }
    }

    // === Callback dal controller ===

    @Override
    public void onLoginRiuscito(Utente utente) {
        dispose();
        new RubricaFrame(utente).setVisible(true);
    }

    @Override
    public void onLoginFallito(String motivo) {
        JOptionPane.showMessageDialog(this, motivo,
                "Accesso negato", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void onRegistrazioneRiuscita(Utente utente) {
        JOptionPane.showMessageDialog(this,
                "Registrazione completata. Benvenuto " + utente.getUsername() + "!");
        onLoginRiuscito(utente);
    }

    @Override
    public void onErrore(String operazione, Exception ex) {
        ex.printStackTrace();
        Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(this,
                "Errore durante " + operazione + ":\n" + causa.getMessage(),
                "Errore", JOptionPane.ERROR_MESSAGE);
    }
}
