package com.fox.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class UiComponentFactory {

    public static Label createSectionBlock(VBox parent, String title) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2b1212; -fx-underline: true;");

        Label contentLabel = new Label("-");
        contentLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #444444;");
        contentLabel.setWrapText(true);

        parent.getChildren().addAll(titleLabel, contentLabel);
        return contentLabel;
    }

    public static Label createContactLabel(Class<?> clazz, String iconPath, String defaultValue) {
        Label label = new Label(defaultValue);
        label.setStyle("-fx-font-size: 20px; -fx-text-fill: #2b1212; -fx-font-weight: bold;");

        try {
            ImageView icon = new ImageView(new Image(clazz.getResourceAsStream(iconPath)));
            icon.setFitWidth(22);
            icon.setFitHeight(22);
            label.setGraphic(icon);
            label.setGraphicTextGap(12);
        } catch (Exception e) {
            System.out.println("Не вдалося завантажити іконку: " + iconPath);
        }
        return label;
    }

    public static Button createSocialButton(Class<?> clazz, String iconPath) {
        Button btn = new Button();
        btn.setStyle("-fx-background-color: #2b1212; -fx-background-radius: 8px; -fx-cursor: hand;");
        try {
            ImageView icon = new ImageView(new Image(clazz.getResourceAsStream(iconPath)));
            icon.setFitWidth(30);
            icon.setFitHeight(30);
            btn.setGraphic(icon);
        } catch (Exception e) {
            btn.setText("?");
        }
        return btn;
    }

    public static void styleActionButton(Button btn, String hexColor) {
        btn.setPrefWidth(150);
        btn.setPrefHeight(40);
        btn.setStyle(
              "-fx-background-color: " + hexColor + "; " +
                    "-fx-text-fill: " + (hexColor.equals("#d4a24c") ? "black" : "white") + "; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 8; " +
                    "-fx-cursor: hand;"
        );
    }

    // --- НОВІ МЕТОДИ ДЛЯ КАНДИДАТСЬКОГО МЕНЮ ---

    public static Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2b1212; -fx-underline: true;");
        return label;
    }

    public static TextArea createStyledTextArea(String prompt) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefHeight(100);
        ta.setWrapText(true);
        ta.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #333333; " +
              "-fx-border-color: #cccccc; -fx-background-radius: 8; -fx-border-radius: 8; -fx-font-size: 14px;");
        return ta;
    }

    public static HBox createSocialInputBlock(Class<?> clazz, String iconPath, String prompt, TextField textField) {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);

        StackPane iconWrapper = new StackPane();
        iconWrapper.setPrefSize(32, 32);
        iconWrapper.setStyle("-fx-background-color: #2b1212; -fx-background-radius: 6;");

        try {
            ImageView icon = new ImageView(new Image(clazz.getResourceAsStream(iconPath)));
            icon.setFitWidth(18);
            icon.setFitHeight(18);
            iconWrapper.getChildren().add(icon);
        } catch (Exception e) {
            iconWrapper.getChildren().add(new Label("?"));
        }

        textField.setPromptText(prompt);
        textField.setPrefHeight(32);
        textField.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #333333; " +
              "-fx-border-color: #cccccc; -fx-background-radius: 6; -fx-border-radius: 6;");
        HBox.setHgrow(textField, Priority.ALWAYS);

        container.getChildren().addAll(iconWrapper, textField);
        return container;
    }

    public static void styleFlexibleButton(Button btn, String bgColor, String textColor) {
        btn.setPrefHeight(40);
        btn.setStyle(
              "-fx-background-color: " + bgColor + "; " +
                    "-fx-text-fill: " + textColor + "; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 8; " +
                    "-fx-font-size: 14px; " +
                    "-fx-cursor: hand;"
        );
    }
}