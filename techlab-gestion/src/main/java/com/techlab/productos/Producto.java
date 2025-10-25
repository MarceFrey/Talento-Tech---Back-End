package com.techlab.productos;

public class Producto {
    private static int SEQ = 1;

    private int id;
    private String nombre;
    private double precio;
    private int stock;

    public Producto(String nombre, double precio, int stock) {
        this.id = SEQ++;
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        this.nombre = nombre.trim();
    }

    public void setPrecio(double precio) {
        if (precio < 0)
            throw new IllegalArgumentException("El precio no puede ser negativo");
        this.precio = precio;
    }

    public void setStock(int stock) {
        if (stock < 0)
            throw new IllegalArgumentException("El stock no puede ser negativo");
        this.stock = stock;
    }

    public void descontarStock(int cantidad) {
        if (cantidad < 0)
            throw new IllegalArgumentException("Cantidad inválida");
        if (cantidad > stock)
            throw new IllegalArgumentException("Stock insuficiente");
        this.stock -= cantidad;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s - $%.2f - Stock: %d", id, nombre, precio, stock);
    }
}
