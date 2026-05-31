package com.fox;

public class JarLauncher {
    public static void main(String[] args) {
        // Цей чистий виклик без наслідування Application рятує JavaFX від падіння
        Main.main(args);
    }
}