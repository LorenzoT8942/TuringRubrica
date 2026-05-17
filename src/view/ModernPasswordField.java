package view;

import util.Stile;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class ModernPasswordField extends JPasswordField {

    public ModernPasswordField(int colonne) {
        super(colonne);
        configura();
    }

    private void configura() {
        setFont(new Font("SansSerif", Font.PLAIN, 14));
        setForeground(Stile.TESTO_PRIMARIO);
        setBackground(Color.WHITE);
        setBorder(new BordoArrotondato(Stile.BORDO_CARD, 1, 10, 10));
        setOpaque(false);  // così l'angolo arrotondato si vede sotto

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                setBorder(new BordoArrotondato(Stile.BLU, 2, 9, 9));
            }
            @Override public void focusLost(FocusEvent e) {
                setBorder(new BordoArrotondato(Stile.BORDO_CARD, 1, 10, 10));
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Bordo personalizzato: linea arrotondata + padding interno. */
    private static class BordoArrotondato extends AbstractBorder {
        private final Color colore;
        private final int spessore;
        private final int padH, padV;

        BordoArrotondato(Color colore, int spessore, int padH, int padV) {
            this.colore = colore; this.spessore = spessore;
            this.padH = padH; this.padV = padV;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colore);
            g2.setStroke(new BasicStroke(spessore));
            int off = spessore;
            g2.drawRoundRect(x + off/2, y + off/2, w - off, h - off, 14, 14);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(padV, padH, padV, padH);
        }
    }
}