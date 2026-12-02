package remindview.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;

import javax.swing.JLabel;

public class DefaultProfileImage extends JLabel {

    private static final long serialVersionUID = 1L;

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 2;

            if (size <= 0) {
                return;
            }

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g.setColor(new Color(235, 238, 242));
            g.fillOval(x, y, size, size);

            Shape originalClip = g.getClip();
            g.setClip(new Ellipse2D.Double(
                    x, y, size, size));

            g.setColor(new Color(157, 168, 181));

            int headSize = size / 3;
            int headX = x + (size - headSize) / 2;
            int headY = y + size / 5;

            g.fillOval(
                    headX, headY,
                    headSize, headSize);

            int bodyWidth = size * 2 / 3;
            int bodyX = x + (size - bodyWidth) / 2;
            int bodyY = y + size * 3 / 5;

            g.fillOval(
                    bodyX, bodyY,
                    bodyWidth, bodyWidth);

            g.setClip(originalClip);

            g.setColor(new Color(210, 215, 222));
            g.drawOval(x, y, size - 1, size - 1);

        } finally {
            g.dispose();
        }
    }
}