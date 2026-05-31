package com.fox.repository;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Клас для адаптивності всіх вікон програми
 */
public class ResponsiveManager {

    private static final int BASE_WIDTH = 1920;
    private static final int BASE_HEIGHT = 1080;

    private double scaleX = 1.0;
    private double scaleY = 1.0;

    private final List<Component> registeredComponents = new ArrayList<>();

    /**
     * Оновлення масштабу відносно поточного розміру вікна
     */
    public void updateScale(JFrame frame) {
        scaleX = frame.getWidth() / (double) BASE_WIDTH;
        scaleY = frame.getHeight() / (double) BASE_HEIGHT;
    }

    /**
     * Реєстрація компонента для адаптації
     */
    public void register(Component component) {
        registeredComponents.add(component);
    }

    /**
     * Адаптація всіх компонентів
     */
    public void applyResponsive() {

        for (Component component : registeredComponents) {

            Rectangle bounds = component.getBounds();

            int newX = scale(bounds.x, scaleX);
            int newY = scale(bounds.y, scaleY);

            int newWidth = scale(bounds.width, scaleX);
            int newHeight = scale(bounds.height, scaleY);

            component.setBounds(newX, newY, newWidth, newHeight);

            adaptFont(component);
        }
    }

    /**
     * Масштабування шрифтів
     */
    private void adaptFont(Component component) {

        Font oldFont = component.getFont();

        if (oldFont != null) {

            float newSize = (float) (oldFont.getSize() * scaleX);

            component.setFont(
                  oldFont.deriveFont(newSize)
            );
        }
    }

    /**
     * Допоміжний метод масштабування
     */
    private int scale(int value, double factor) {
        return (int) (value * factor);
    }
}
