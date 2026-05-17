package view;
import util.Stile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BottoneTondo extends JButton {
    private final Color coloreBase;
    private final Color coloreHover;
    private boolean hovering = false;
    private boolean spento = false;

    public BottoneTondo(Icon icona, Color coloreBase, Color coloreHover, String tooltip) {
        super(icona);
        this.coloreBase  = coloreBase;
        this.coloreHover = coloreHover;
        setToolTipText(tooltip);

        // azzera effetti grafici di default
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(46, 46));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovering = true;  repaint(); }
            @Override public void mouseExited (MouseEvent e) { hovering = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Color colore;
        if (spento)         colore = Stile.GRIGIO_OFF;
        else if (hovering)  colore = coloreHover;
        else                colore = coloreBase;

        g2.setColor(colore);
        g2.fillOval(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }


    public void setSpento(boolean spento) {
        this.spento = spento;
        repaint();
    }
}