package com.techlab.productos;

public class Comida extends Producto {
    private String fechaVencimiento;

    public Comida(String nombre, double precio, int stock, String fechaVencimiento) {
        super(nombre, precio, stock);
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String f) {
        if (f == null || f.trim().isEmpty())
            throw new IllegalArgumentException("Fecha inválida");
        this.fechaVencimiento = f.trim();
    }
}
