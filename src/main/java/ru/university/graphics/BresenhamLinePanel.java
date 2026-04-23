package ru.university.graphics;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

public class BresenhamLinePanel extends JPanel {
    private double scale = 20.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private int lastMouseX, lastMouseY;

    private Timer timer;
    private int currentStep;
    private final List<Point> pixels;

    public BresenhamLinePanel() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        pixels = calculateBresenhamLine(5, 5, 15, 10);
        currentStep = pixels.size();

        JButton animButton = new JButton("Запустить анимацию");
        animButton.setFocusPainted(false);
        animButton.setFont(new Font("Arial", Font.BOLD, 14));
        animButton.addActionListener(e -> startAnimation());

        JPanel uiPanel = new JPanel();
        uiPanel.setOpaque(false);
        uiPanel.add(animButton);
        add(uiPanel, BorderLayout.SOUTH);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                offsetX += e.getX() - lastMouseX;
                offsetY += e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                repaint();
            }
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                scale -= e.getWheelRotation() * 2;
                if (scale < 5) scale = 5;
                repaint();
            }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
        addMouseWheelListener(mouseAdapter);
    }

    private void startAnimation() {
        if (timer != null && timer.isRunning()) return;
        currentStep = 0;

        timer = new Timer(200, e -> {
            currentStep++;
            repaint();
            if (currentStep >= pixels.size()) timer.stop();
        });
        timer.start();
    }

    private List<Point> calculateBresenhamLine(int x1, int y1, int x2, int y2) {
        List<Point> pts = new ArrayList<>();
        int x = x1;
        int y = y1;
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = (x2 - x1) > 0 ? 1 : -1;
        int sy = (y2 - y1) > 0 ? 1 : -1;

        boolean isSwap = false;
        if (dy > dx) {
            int temp = dx; dx = dy; dy = temp;
            isSwap = true;
        }

        int e = 2 * dy - dx;
        for (int i = 0; i <= dx; i++) {
            pts.add(new Point(x, y));
            if (e >= 0) {
                if (isSwap) x += sx; else y += sy;
                e -= 2 * dx;
            }
            if (isSwap) y += sy; else x += sx;
            e += 2 * dy;
        }
        return pts;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth() / 2 + offsetX;
        int cy = getHeight() / 2 + offsetY;

        drawGrid(g2d, cx, cy);
        drawAxes(g2d, cx, cy);

        for (int i = 0; i < currentStep; i++) {
            Point p = pixels.get(i);
            drawLogicalPixel(g2d, p.x, p.y, Color.RED, cx, cy);
        }

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Алгоритм Брезенхема: Линия. Управление: ЛКМ / Колесико", 20, 30);
    }

    private void drawGrid(Graphics2D g2d, int cx, int cy) {
        g2d.setColor(new Color(230, 230, 230));
        int w = getWidth();
        int h = getHeight();
        int s = (int) scale;

        for (int x = cx % s; x < w; x += s) g2d.drawLine(x, 0, x, h);
        for (int y = cy % s; y < h; y += s) g2d.drawLine(0, y, w, y);
    }

    private void drawAxes(Graphics2D g2d, int cx, int cy) {
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(2));

        g2d.drawLine(0, cy, getWidth(), cy);
        g2d.drawLine(cx, 0, cx, getHeight());

        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("X", getWidth() - 20, cy - 10);
        g2d.drawString("Y", cx + 10, 20);
        g2d.drawString("0", cx - 15, cy + 15);
    }

    private void drawLogicalPixel(Graphics2D g2d, int x, int y, Color color, int cx, int cy) {
        g2d.setColor(color);
        int s = (int) scale;

        int screenX = cx + (x - 1) * s;

        int screenY = cy - y * s;

        g2d.fillRect(screenX, screenY, s, s);
    }
}