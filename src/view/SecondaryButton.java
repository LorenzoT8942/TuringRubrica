package view;

import util.Stile;

import javax.swing.*;
import java.awt.*;

import static javax.swing.text.StyleConstants.setForeground;

public class SecondaryButton extends JButton {
    public SecondaryButton(String testo) {
        super(testo);
        setForeground(Stile.BLU);
        setFont(new Font("SansSerif", Font.PLAIN, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
