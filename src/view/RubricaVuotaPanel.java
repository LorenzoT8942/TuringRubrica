package view;

import util.IconaVettoriale;
import util.Stile;

import javax.swing.*;
import java.awt.*;

public class RubricaVuotaPanel extends JPanel {

    public RubricaVuotaPanel(String titolo, String descrizione) {
        setOpaque(false);
        setLayout(new GridBagLayout());   // così il contenuto resta centrato

        // pannello interno con BoxLayout verticale
        JPanel contenuto = new JPanel();
        contenuto.setOpaque(false);
        contenuto.setLayout(new BoxLayout(contenuto, BoxLayout.Y_AXIS));

        // icona grande
        JLabel iconaLabel = new JLabel(
                new IconaVettoriale(IconaVettoriale.Tipo.PERSONA, 64, new Color(180, 184, 192)));
        iconaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // titolo
        JLabel titoloLabel = new JLabel(titolo);
        titoloLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        titoloLabel.setForeground(Stile.TESTO_PRIMARIO);
        titoloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // descrizione
        JLabel descLabel = new JLabel(descrizione);
        descLabel.setFont(Stile.FONT_NORMALE);
        descLabel.setForeground(Stile.TESTO_SECONDARIO);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contenuto.add(iconaLabel);
        contenuto.add(Box.createRigidArea(new Dimension(0, 14)));
        contenuto.add(titoloLabel);
        contenuto.add(Box.createRigidArea(new Dimension(0, 6)));
        contenuto.add(descLabel);

        add(contenuto);
    }
}