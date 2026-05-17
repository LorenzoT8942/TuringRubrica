package util;

import javax.swing.Icon;
import java.awt.*;

public class IconaVettoriale implements Icon {
    public enum Tipo { PLUS, MATITA, CESTINO, PERSONA, RUBRICA }

    private final Tipo tipo;
    private final int dimensione;
    private final Color colore;

    public IconaVettoriale(Tipo tipo, int dimensione, Color colore) {
        this.tipo = tipo;
        this.dimensione = dimensione;
        this.colore = colore;
    }

    @Override
    public int getIconWidth()  { return dimensione; }
    @Override
    public int getIconHeight() { return dimensione; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(colore);
        g2.setStroke(new BasicStroke(2f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int s = dimensione;
        int p = 3;  // padding interno

        switch (tipo) {
            case PLUS:
                // due linee perpendicolari = simbolo "+"
                g2.drawLine(x + s/2, y + p,      x + s/2,     y + s - p);
                g2.drawLine(x + p,   y + s/2,    x + s - p,   y + s/2);
                break;

            case MATITA:
                // diagonale = corpo della matita
                g2.drawLine(x + p + 1, y + s - p - 1,
                        x + s - p - 1, y + p + 1);
                // piccola "punta" alla base
                g2.drawLine(x + p + 1, y + s - p - 1,
                        x + p + 4, y + s - p - 4);
                // tratto di "gomma" in alto
                g2.drawLine(x + s - p - 4, y + p + 1,
                        x + s - p - 1, y + p + 4);
                break;

            case CESTINO:
                // corpo del cestino (rettangolo)
                g2.drawRect(x + p + 1, y + p + 3,
                        s - 2*p - 2, s - 2*p - 3);
                // coperchio (linea orizzontale sopra)
                g2.drawLine(x + p - 1, y + p + 2,
                        x + s - p + 1, y + p + 2);
                // manico in cima
                g2.drawLine(x + s/2 - 2, y + p,
                        x + s/2 + 2, y + p);
                // due linee verticali interne (dettaglio)
                g2.drawLine(x + s/2 - 2, y + p + 6, x + s/2 - 2, y + s - p - 2);
                g2.drawLine(x + s/2 + 2, y + p + 6, x + s/2 + 2, y + s - p - 2);
                break;

            case PERSONA:
                // testa: cerchio nella parte alta
                int diamTesta = (int) (s * 0.38);
                int xTesta = x + (s - diamTesta) / 2;
                int yTesta = y + p;
                g2.drawOval(xTesta, yTesta, diamTesta, diamTesta);

                // busto: arco a forma di "U rovesciata" sotto la testa
                int largBusto = s - 2 * p;
                int altBusto  = (int) (s * 0.45);
                int xBusto = x + p;
                int yBusto = y + s - altBusto - p / 2;
                // disegniamo solo la metà superiore di un'ellisse: angolo da 0 a 180
                g2.drawArc(xBusto, yBusto, largBusto, altBusto * 2, 0, 180);
                break;

            case RUBRICA:
                int margin = 2;
                int larghezza = s - 2 * margin;
                int altezza   = s - 2 * margin;
                // due rettangoli affiancati = le due "pagine" del libretto
                int meta = larghezza / 2;
                g2.drawRect(x + margin,        y + margin, meta, altezza);
                g2.drawRect(x + margin + meta, y + margin, meta, altezza);
                // linea centrale di rilegatura (in realtà già disegnata dai due rect)
                // 3 righe orizzontali su entrambe le pagine
                for (int i = 1; i <= 3; i++) {
                    int yLinea = y + margin + (altezza * i) / 4;
                    g2.drawLine(x + margin + 3,         yLinea, x + margin + meta - 3,         yLinea);
                    g2.drawLine(x + margin + meta + 3,  yLinea, x + margin + 2 * meta - 3,     yLinea);
                }
                break;
        }
        g2.dispose();
    }
}