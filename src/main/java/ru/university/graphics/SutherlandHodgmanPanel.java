package ru.university.graphics;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

public class SutherlandHodgmanPanel extends JPanel {
    private double scale = 20.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private int lastMouseX, lastMouseY;

    private final List<Point> originalPolygon;
    private final Rectangle clipWindow;

    private final List<List<Point>> clippingStages;

    private Timer timer;
    private int currentStep;

    public SutherlandHodgmanPanel() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        originalPolygon = new ArrayList<>();
        originalPolygon.add(new Point(8, 8));
        originalPolygon.add(new Point(12, 8));
        originalPolygon.add(new Point(12, 12));
        originalPolygon.add(new Point(8, 12));

        clipWindow = new Rectangle(9, 9, 2, 2); // x, y, width, height (11-9=2)

        clippingStages = new ArrayList<>();
        clippingStages.add(originalPolygon); // Шаг 0: Исходный

        List<Point> stage1 = clipPolygon(clippingStages.get(0), 0, clipWindow.x);
        clippingStages.add(stage1);

        List<Point> stage2 = clipPolygon(clippingStages.get(1), 1, clipWindow.x + clipWindow.width);
        clippingStages.add(stage2);

        List<Point> stage3 = clipPolygon(clippingStages.get(2), 2, clipWindow.y);
        clippingStages.add(stage3);

        List<Point> stage4 = clipPolygon(clippingStages.get(3), 3, clipWindow.y + clipWindow.height);
        clippingStages.add(stage4);

        currentStep = clippingStages.size() - 1; // По умолчанию показываем готовый результат

        JButton animButton = new JButton("Запустить анимацию отсечения");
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

        timer = new Timer(1000, e -> {
            currentStep++;
            repaint();
            if (currentStep >= clippingStages.size() - 1) timer.stop();
        });
        timer.start();
    }

    /**
     * Алгоритм отсечения Сазерленда-Ходгмана для одной границы.
     */
    private List<Point> clipPolygon(List<Point> poly, int edge, int edgeValue) {
        List<Point> result = new ArrayList<>();
        if (poly.isEmpty()) return result;

        Point p1 = poly.get(poly.size() - 1);
        for (Point p2 : poly) {
            boolean p1Inside = isInside(p1, edge, edgeValue);
            boolean p2Inside = isInside(p2, edge, edgeValue);

            if (p1Inside && p2Inside) {
                result.add(p2); // Обе внутри -> добавляем P2
            } else if (p1Inside && !p2Inside) {
                result.add(getIntersect(p1, p2, edge, edgeValue));
            } else if (!p1Inside && p2Inside) {
                result.add(getIntersect(p1, p2, edge, edgeValue));
                result.add(p2);
            }
            p1 = p2;
        }
        return result;
    }

    private boolean isInside(Point p, int edge, int edgeValue) {
        switch (edge) {
            case 0: return p.x >= edgeValue;
            case 1: return p.x <= edgeValue;
            case 2: return p.y >= edgeValue;
            case 3: return p.y <= edgeValue;
        }
        return false;
    }

    private Point getIntersect(Point p1, Point p2, int edge, int edgeValue) {
        if (edge == 0 || edge == 1) {
            int y = p1.y + (edgeValue - p1.x) * (p2.y - p1.y) / (p2.x - p1.x);
            return new Point(edgeValue, y);
        } else {
            int x = p1.x + (edgeValue - p1.y) * (p2.x - p1.x) / (p2.y - p1.y);
            return new Point(x, edgeValue);
        }
    }

    /**
     * Алгоритм Брезенхема для растеризации линий контура
     */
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

    private void drawPolygonEdges(Graphics2D g2d, List<Point> poly, Color color, int cx, int cy) {
        if (poly.isEmpty()) return;
        for (int i = 0; i < poly.size(); i++) {
            Point p1 = poly.get(i);
            Point p2 = poly.get((i + 1) % poly.size());
            List<Point> edgePixels = calculateBresenhamLine(p1.x, p1.y, p2.x, p2.y);
            for (Point p : edgePixels) {
                drawLogicalPixel(g2d, p.x, p.y, color, cx, cy);
            }
        }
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

        List<Point> windowPoly = new ArrayList<>();
        windowPoly.add(new Point(clipWindow.x, clipWindow.y));
        windowPoly.add(new Point(clipWindow.x + clipWindow.width, clipWindow.y));
        windowPoly.add(new Point(clipWindow.x + clipWindow.width, clipWindow.y + clipWindow.height));
        windowPoly.add(new Point(clipWindow.x, clipWindow.y + clipWindow.height));
        drawPolygonEdges(g2d, windowPoly, new Color(0, 0, 255, 100), cx, cy);

        drawPolygonEdges(g2d, clippingStages.get(currentStep), Color.RED, cx, cy);

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String stageName = switch(currentStep) {
            case 0 -> "Исходный многоугольник";
            case 1 -> "Отсечение по левой границе (X >= 9)";
            case 2 -> "Отсечение по правой границе (X <= 11)";
            case 3 -> "Отсечение по нижней границе (Y >= 9)";
            case 4 -> "Отсечение по верхней границе (Y <= 11) - Готово";
            default -> "";
        };
        g2d.drawString("Алгоритм Сазерленда-Ходгмана. Этап " + currentStep + ": " + stageName, 20, 30);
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