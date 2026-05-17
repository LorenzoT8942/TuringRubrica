package view;

import controller.RubricaController;
import model.Persona;
import model.Utente;
import util.IconaVettoriale;
import util.Stile;
import util.Validatore;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;


public class RubricaFrame extends JFrame implements RubricaController.Listener {

    private final Utente utenteCorrente;
    private final RubricaController controller;
    private final List<Persona> persone = new ArrayList<>();
    private final JPanel cardsPanel;
    private Persona personaSelezionata = null;

    private BottoneTondo nuovoBtn;
    private BottoneTondo modificaBtn;
    private BottoneTondo eliminaBtn;

    public RubricaFrame(Utente utente) {
        this.utenteCorrente = utente;
        this.controller = new RubricaController(utente.getId(), this);

        setTitle("Rubrica - " + utente.getUsername());
        setSize(500, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Stile.SFONDO_APP);

        cardsPanel = new JPanel();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(Stile.SFONDO_APP);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Stile.SFONDO_APP);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        add(creaToolBar(), BorderLayout.SOUTH);

        // dimensione iniziale: 30% larghezza, 70% altezza dello schermo,
        Dimension schermo = Toolkit.getDefaultToolkit().getScreenSize();
        int larghezza = clamp((int) (schermo.width  * 0.30), 480, 800);
        int altezza   = clamp((int) (schermo.height * 0.50), 600, 1100);
        setSize(larghezza, altezza);

        // dimensione minima
        setMinimumSize(new Dimension(600, 500));

        setLocationRelativeTo(null);

        aggiornaStatoBottoni();
        controller.caricaTutte();


        // popola le card chiedendo le persone al db
        controller.caricaTutte();
    }

    // === Costruzione GUI ===

    private JToolBar creaToolBar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 0)); // hgap=14, vgap=0
        toolbar.setBackground(Stile.SFONDO_APP);
        toolbar.setBorder(BorderFactory.createEmptyBorder(12, 5, 14, 5));

        int dim = 20;
        Icon icoNuovo    = new IconaVettoriale(IconaVettoriale.Tipo.PLUS,    dim, Color.WHITE);
        Icon icoModifica = new IconaVettoriale(IconaVettoriale.Tipo.MATITA,  dim, Color.WHITE);
        Icon icoElimina  = new IconaVettoriale(IconaVettoriale.Tipo.CESTINO, dim, Color.WHITE);

        nuovoBtn    = new BottoneTondo(icoNuovo,    Stile.VERDE, Stile.VERDE_HOVER, "Nuovo");
        modificaBtn = new BottoneTondo(icoModifica, Stile.BLU,   Stile.BLU_HOVER,   "Modifica");
        eliminaBtn  = new BottoneTondo(icoElimina,  Stile.ROSSO, Stile.ROSSO_HOVER, "Elimina");

        nuovoBtn.addActionListener(e -> nuovaPersona());
        modificaBtn.addActionListener(e -> modificaPersona());
        eliminaBtn.addActionListener(e -> eliminaPersona());

        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(nuovoBtn);
        toolbar.add(Box.createHorizontalStrut(14));
        toolbar.add(modificaBtn);
        toolbar.add(Box.createHorizontalStrut(14));
        toolbar.add(eliminaBtn);
        toolbar.add(Box.createHorizontalGlue());

        return toolbar;
    }

    /** Ricostruisce le card a partire dalla lista persone. */
    private void aggiornaVista() {
        cardsPanel.removeAll();

        if (persone.isEmpty()) {
            // configura il cardsPanel per centrare un unico componente
            cardsPanel.setLayout(new BorderLayout());
            cardsPanel.add(new RubricaVuotaPanel(
                    "Nessuna persona nella rubrica",
                    "Aggiungi la prima persona cliccando sul bottone verde in basso."
            ), BorderLayout.CENTER);
        } else {
            // ripristina il layout originale a lista verticale
            cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
            for (Persona p : persone) {
                PersonaCard card = new PersonaCard(p);
                if (p == personaSelezionata) card.setSelezionata(true);

                card.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) {
                        if (personaSelezionata == p) {
                            personaSelezionata = null;     // toggle: deseleziona
                        } else {
                            personaSelezionata = p;        // seleziona quella cliccata
                        }
                        aggiornaVista();
                        aggiornaStatoBottoni();
                    }
                });

                cardsPanel.add(card);
                cardsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    // === Azioni della toolbar ===

    private void nuovaPersona() {
        Persona dati = mostraDialog(null);
        if (dati == null) return;
        // creiamo una nuova Persona col giusto utente_id
        Persona nuova = new Persona(
                utenteCorrente.getId(),
                dati.getNome(),
                dati.getCognome(),
                dati.getTelefono(),
                dati.getIndirizzo(),
                dati.getEta()
        );
        controller.crea(nuova);
    }

    private void modificaPersona() {
        if (personaSelezionata == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleziona una persona per procedere con la modifica.",
                    "Nessuna selezione", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Persona aggiornata = mostraDialog(personaSelezionata);
        if (aggiornata == null) return;

        // applica le modifiche all'oggetto esistente (così mantiene id e utenteId)
        personaSelezionata.setNome(aggiornata.getNome());
        personaSelezionata.setCognome(aggiornata.getCognome());
        personaSelezionata.setTelefono(aggiornata.getTelefono());
        personaSelezionata.setIndirizzo(aggiornata.getIndirizzo());
        personaSelezionata.setEta(aggiornata.getEta());

        controller.aggiorna(personaSelezionata);
    }

    private void eliminaPersona() {
        if (personaSelezionata == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleziona una persona per procedere con la rimozione.",
                    "Nessuna selezione", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conferma = JOptionPane.showConfirmDialog(this,
                "Eliminare " + personaSelezionata.getNome() + " "
                        + personaSelezionata.getCognome() + "?",
                "Conferma", JOptionPane.YES_NO_OPTION);
        if (conferma == JOptionPane.YES_OPTION) {
            controller.elimina(personaSelezionata);
        }
    }

    /**
     * Dialog usato sia per inserire che per modificare una persona.
     * Restituisce un oggetto Persona "temporaneo" con solo i campi
     * editabili; id e utenteId verranno gestiti dal chiamante.
     */
    private Persona mostraDialog(Persona esistente) {
        JTextField nomeField      = new JTextField(esistente != null ? esistente.getNome()      : "");
        JTextField cognomeField   = new JTextField(esistente != null ? esistente.getCognome()   : "");
        JTextField telField       = new JTextField(esistente != null ? esistente.getTelefono()  : "");
        JTextField indirizzoField = new JTextField(esistente != null ? esistente.getIndirizzo() : "");
        JSpinner   etaSpinner     = new JSpinner(new SpinnerNumberModel(
                esistente != null ? esistente.getEta() : 30, 0, 150, 1));

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 8));
        panel.add(new JLabel("Nome:"));       panel.add(nomeField);
        panel.add(new JLabel("Cognome:"));    panel.add(cognomeField);
        panel.add(new JLabel("Telefono:"));   panel.add(telField);
        panel.add(new JLabel("Indirizzo:"));  panel.add(indirizzoField);
        panel.add(new JLabel("Età:"));        panel.add(etaSpinner);

        // loop finché o l'utente conferma con dati validi, o annulla
        while (true) {
            int res = JOptionPane.showConfirmDialog(this, panel,
                    esistente == null ? "Nuova persona" : "Modifica persona",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (res != JOptionPane.OK_OPTION) return null;

            // validazione finale: raccoglie TUTTI gli errori, non solo il primo
            List<String> errori = new ArrayList<>();
            aggiungiSeErrore(errori, Validatore.validaNome(nomeField.getText().trim(), "Nome"));
            aggiungiSeErrore(errori, Validatore.validaNome(cognomeField.getText().trim(), "Cognome"));
            aggiungiSeErrore(errori, Validatore.validaTelefono(telField.getText().trim()));
            aggiungiSeErrore(errori, Validatore.validaIndirizzo(indirizzoField.getText().trim()));

            if (errori.isEmpty()) {
                return new Persona(
                        utenteCorrente.getId(),
                        nomeField.getText().trim(),
                        cognomeField.getText().trim(),
                        telField.getText().trim(),
                        indirizzoField.getText().trim(),
                        (int) etaSpinner.getValue()
                );
            }

            // mostra tutti gli errori e ripropone il dialog
            JOptionPane.showMessageDialog(this,
                    "Correggi i seguenti errori:\n• " + String.join("\n• ", errori),
                    "Dati non validi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aggiungiSeErrore(List<String> lista, String errore) {
        if (errore != null) lista.add(errore);
    }

    private void aggiornaStatoBottoni() {
        boolean nessunaSelezione = (personaSelezionata == null);
        modificaBtn.setSpento(nessunaSelezione);
        eliminaBtn.setSpento(nessunaSelezione);
    }

    // === Callback dal controller (eseguite nell'EDT) ===

    @Override
    public void onPersoneCaricate(List<Persona> caricate) {
        persone.clear();
        persone.addAll(caricate);
        personaSelezionata = null;
        aggiornaVista();
        aggiornaStatoBottoni();
    }

    @Override
    public void onPersonaCreata(Persona p) {
        persone.add(p);
        personaSelezionata = p;
        aggiornaVista();
        aggiornaStatoBottoni();
    }

    @Override
    public void onPersonaAggiornata(Persona p) {
        aggiornaVista();
    }

    @Override
    public void onPersonaEliminata(Persona p) {
        persone.remove(p);
        personaSelezionata = null;
        aggiornaVista();
        aggiornaStatoBottoni();
    }

    @Override
    public void onErrore(String operazione, Exception ex) {
        ex.printStackTrace();
        Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(this,
                "Errore durante " + operazione + ":\n" + causa.getMessage(),
                "Errore", JOptionPane.ERROR_MESSAGE);
    }

    private static int clamp(int valore, int min, int max) {
        return Math.max(min, Math.min(max, valore));
    }
}