package it.turing.rubrica.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/**
 * EXTRA 3: icone della toolbar
 */

//! NOTE: icone disegnate con Java2D e non PNG (rischio che non vengano prese nel jar causa percorsi di CLASSPATH [relativi] e non di filesystem, quindi icone semplici disegnate)
//? questa parte di codice l'ho praticamente trovata su internet e richiesta a Claude, altrimenti avrei dovuto usare le immagini

public final class AppIcons {

    public enum Kind {
        ADD, EDIT, DELETE, SAVE, CANCEL
    }

    private static final int DEFAULT_SIZE = 18;

    private static final Color GREEN = new Color(0x2E7D32);
    private static final Color BLUE = new Color(0x1565C0);
    private static final Color RED = new Color(0xC62828);
    private static final Color GREY = new Color(0x546E7A);

    private AppIcons() {
    }

    public static Icon create(Kind kind) {
        return new VectorIcon(kind, DEFAULT_SIZE);
    }

    // Icon = interfaccia che rappresenta un'icona grafica, con 3 metodi (width, height e disegna icona)
    private static final class VectorIcon implements Icon {

        private final Kind kind;
        private final int size;

        private VectorIcon(Kind kind, int size) {
            this.kind = kind;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.translate(x, y); // così dentro i metodi di disegno l'origine è sempre (0,0)

                switch (kind) {
                    case ADD:
                        paintAdd(g);
                        break;
                    case EDIT:
                        paintEdit(g);
                        break;
                    case DELETE:
                        paintDelete(g);
                        break;
                    case SAVE:
                        paintSave(g);
                        break;
                    case CANCEL:
                        paintCancel(g);
                        break;
                    default:
                        break;
                }
            } finally {
                g.dispose();
            }
        }

        // segno "+"
        private void paintAdd(Graphics2D g) {
            g.setColor(GREEN);
            g.drawLine(size / 2, 3, size / 2, size - 3);
            g.drawLine(3, size / 2, size - 3, size / 2);
        }

        // matita
        private void paintEdit(Graphics2D g) {
            g.setColor(BLUE);
            g.drawLine(5, size - 5, size - 4, 4);        // corpo
            g.drawLine(3, size - 3, 6, size - 4);        // punta
            g.drawLine(size - 7, 3, size - 4, 6);        // estremità superiore
        }

        // cestino
        private void paintDelete(Graphics2D g) {
            g.setColor(RED);
            g.drawLine(3, 5, size - 3, 5);               // coperchio
            g.drawLine(7, 3, size - 7, 3);               // maniglia
            g.drawRect(5, 6, size - 11, size - 9);       // corpo
            g.drawLine(size / 2, 9, size / 2, size - 5); // riga interna
        }

        // floppy disk
        private void paintSave(Graphics2D g) {
            g.setColor(GREEN);
            g.drawRect(3, 3, size - 7, size - 7);
            g.fillRect(6, 3, size - 13, 5);
            g.drawRect(6, size - 8, size - 13, 5);
        }

        // croce
        private void paintCancel(Graphics2D g) {
            g.setColor(GREY);
            g.drawLine(4, 4, size - 4, size - 4);
            g.drawLine(size - 4, 4, 4, size - 4);
        }
    }
}
