package view;
import model.Persona;
import util.IconaVettoriale;
import util.Stile;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class PersonaCard extends JPanel {
    private static final Border BORDO_NORMALE = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Stile.BORDO_CARD, 1, true),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
    );
    private static final Border BORDO_SELEZIONATO = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Stile.BORDO_SELEZ, 2, true),
            BorderFactory.createEmptyBorder(13, 17, 13, 17)
    );

    private final Persona persona;

    public PersonaCard(Persona persona) {
        this.persona = persona;
        setLayout(new BorderLayout(14, 0));   // gap orizzontale tra avatar e testo
        setBackground(Stile.SFONDO_CARD);
        setBorder(BORDO_NORMALE);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        setAlignmentX(LEFT_ALIGNMENT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // === avatar a sinistra ===
        JComponent avatar = new AvatarTondo();
        add(avatar, BorderLayout.WEST);

        // === testo a destra ===
        JLabel nomeLabel = new JLabel(persona.getNome() + " " + persona.getCognome());
        nomeLabel.setFont(Stile.FONT_TITOLO);
        nomeLabel.setForeground(Stile.TESTO_PRIMARIO);

        JLabel telLabel = new JLabel(persona.getTelefono());
        telLabel.setFont(Stile.FONT_NORMALE);
        telLabel.setForeground(Stile.TESTO_SECONDARIO);

        JPanel testoPanel = new JPanel();
        testoPanel.setLayout(new BoxLayout(testoPanel, BoxLayout.Y_AXIS));
        testoPanel.setOpaque(false);
        testoPanel.add(nomeLabel);
        testoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        testoPanel.add(telLabel);

        add(testoPanel, BorderLayout.CENTER);
    }

    private static class AvatarTondo extends JComponent {
        private static final int DIM = 44;
        private static final Color SFONDO = new Color(229, 231, 235);   // grigio chiarissimo
        private static final Color ICONA  = new Color(107, 114, 128);   // grigio medio

        AvatarTondo() {
            Dimension d = new Dimension(DIM, DIM);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // cerchio di sfondo
            g2.setColor(SFONDO);
            g2.fillOval(0, 0, DIM, DIM);

            // icona busto al centro, leggermente più piccola del cerchio
            int dimIcona = 26;
            int offset = (DIM - dimIcona) / 2;
            Icon icona = new IconaVettoriale(IconaVettoriale.Tipo.PERSONA, dimIcona, ICONA);
            icona.paintIcon(this, g2, offset, offset);

            g2.dispose();
        }
    }

    public Persona getPersona() { return persona; }

    public void setSelezionata(boolean selezionata) {
        setBorder(selezionata ? BORDO_SELEZIONATO : BORDO_NORMALE);
    }
}