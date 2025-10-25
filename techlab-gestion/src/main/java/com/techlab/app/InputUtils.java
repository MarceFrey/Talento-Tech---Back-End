package com.techlab.app;

import java.util.Scanner;

public class InputUtils {
    private final Scanner sc;

    public InputUtils(Scanner sc) { this.sc = sc; }

    public int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine();
            try {
                return Integer.parseInt(in.trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    public double leerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine();
            try {
                return Double.parseDouble(in.trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número (puede tener decimales).");
            }
        }
    }

    public String leerTexto(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }
}
