package ru.university.graphics;

import javax.swing.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Лабораторная работа №2: Растровая графика ===");
        System.out.println("1. Растеризация отрезка");
        System.out.println("2. Растеризация окружности");
        System.out.println("3. Отрисовка многоугольника и заливка");
        System.out.println("4. Отсечение многоугольника");
        System.out.print("Выберите пункт меню: ");

        int choice = 1;
        if (scanner.hasNextInt()) {
            choice = scanner.nextInt();
        }

        final int drawMode = choice;

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Лабораторная работа №2 (Вариант 16)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 800);
            frame.setLocationRelativeTo(null);

            switch (drawMode) {
                case 1 -> frame.add(new BresenhamLinePanel());
                case 2 -> frame.add(new BresenhamCirclePanel());
                case 3 -> frame.add(new ScanlinePolygonPanel());
                case 4 -> frame.add(new SutherlandHodgmanPanel());
                default -> {
                    System.out.println("Неверный выбор!");
                    System.exit(0);
                }
            }
            frame.setVisible(true);
        });
    }
}