package com.techlab.app;

import com.techlab.excepciones.ProductoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.LineaPedido;
import com.techlab.pedidos.Pedido;
import com.techlab.productos.Producto;
// import com.techlab.productos.Bebida;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final List<Producto> catalogo = new ArrayList<>();
    private static final List<Pedido> pedidos = new ArrayList<>();

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            InputUtils in = new InputUtils(sc);
            boolean seguir = true;

            while (seguir) {
                Menu.imprimir();
                int op = in.leerEntero("Elija una opción: ");

                switch (op) {
                    case 1 -> agregarProducto(in);
                    case 2 -> listarProductos();
                    case 3 -> buscarActualizarProducto(in);
                    case 4 -> eliminarProducto(in);
                    case 5 -> crearPedido(in);
                    case 6 -> listarPedidos();
                    case 7 -> { System.out.println("¡Hasta luego!"); seguir = false; }
                    default -> System.out.println("Opción inválida.");
                }
                System.out.println();
            }
        }
    }

    // 1) Alta de producto
    private static void agregarProducto(InputUtils in) {
        String nombre = in.leerTexto("Nombre del producto: ");
        double precio = in.leerDouble("Precio: ");
        int stock = in.leerEntero("Cantidad en stock: ");

        Producto p = new Producto(nombre, precio, stock);
        catalogo.add(p);
        System.out.println("Producto agregado: " + p);
    }

    // 2) Listado
    private static void listarProductos() {
        if (catalogo.isEmpty()) {
            System.out.println("No hay productos cargados.");
            return;
        }
        catalogo.forEach(System.out::println);
    }

    // 3) Búsqueda + actualización
    private static void buscarActualizarProducto(InputUtils in) {
        String criterio = in.leerTexto("Buscar por ID o nombre: ").trim();

        try {
            Producto p = buscarProducto(criterio);
            System.out.println("Encontrado: " + p);

            String desea = in.leerTexto("¿Actualizar? (s/n): ");
            if (desea.equalsIgnoreCase("s")) {
                String campo = in.leerTexto("Campo a actualizar (precio/stock): ");
                if (campo.equalsIgnoreCase("precio")) {
                    double nuevo = in.leerDouble("Nuevo precio: ");
                    p.setPrecio(nuevo);
                } else if (campo.equalsIgnoreCase("stock")) {
                    int nuevo = in.leerEntero("Nuevo stock: ");
                    p.setStock(nuevo);
                } else {
                    System.out.println("Campo no reconocido.");
                }
                System.out.println("Actualizado: " + p);
            }
        } catch (ProductoNoEncontradoException e) {
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        }
    }

    // 4) Eliminación
    private static void eliminarProducto(InputUtils in) {
        String criterio = in.leerTexto("Eliminar por ID o nombre: ").trim();
        try {
            Producto p = buscarProducto(criterio);
            String conf = in.leerTexto("Confirmar eliminación (s/n): ");
            if (conf.equalsIgnoreCase("s")) {
                catalogo.remove(p);
                System.out.println("Eliminado: " + p);
            } else {
                System.out.println("Operación cancelada.");
            }
        } catch (ProductoNoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    // 5) Creación de pedido (con verificación de stock)
    private static void crearPedido(InputUtils in) {
        if (catalogo.isEmpty()) {
            System.out.println("No hay productos cargados.");
            return;
        }

        Pedido pedido = new Pedido();
        int n = in.leerEntero("¿Cuántas líneas tendrá el pedido? ");

        for (int i = 0; i < n; i++) {
            System.out.println("-- Línea " + (i + 1) + " --");
            listarProductos();
            String criterio = in.leerTexto("Producto por ID o nombre: ");
            int cantidad = in.leerEntero("Cantidad: ");

            try {
                Producto p = buscarProducto(criterio);
                validarStock(p, cantidad); // lanza excepción si no alcanza
                pedido.agregarLinea(new LineaPedido(p, cantidad));
            } catch (ProductoNoEncontradoException | StockInsuficienteException e) {
                System.out.println("No se agregó la línea: " + e.getMessage());
                i--; // repetir esta línea si querés forzar que se complete
            } catch (IllegalArgumentException e) {
                System.out.println("Entrada inválida: " + e.getMessage());
                i--;
            }
        }

        // Confirmación y descuento de stock
        System.out.printf("Total del pedido: $%.2f%n", pedido.total());
        String conf = in.leerTexto("Confirmar pedido (s/n): ");
        if (conf.equalsIgnoreCase("s")) {
            // Descontar stock ahora que se confirmó
            pedido.getLineas().forEach(lp -> lp.getProducto().descontarStock(lp.getCantidad()));
            pedidos.add(pedido);
            System.out.println("Pedido creado:\n" + pedido);
        } else {
            System.out.println("Pedido cancelado.");
        }
    }

    private static void validarStock(Producto p, int cant) throws StockInsuficienteException {
        if (cant > p.getStock()) {
            throw new StockInsuficienteException(
                String.format("Stock insuficiente de '%s' (stock=%d, pedido=%d)", p.getNombre(), p.getStock(), cant)
            );
        }
    }

    // 6) Listar pedidos
    private static void listarPedidos() {
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados.");
            return;
        }
        pedidos.forEach(p -> {
            System.out.println(p);
            System.out.println("----------------------------");
        });
    }

    // Utilidad de búsqueda (por ID o nombre)
    private static Producto buscarProducto(String criterio) throws ProductoNoEncontradoException {
        Optional<Producto> porId = Optional.empty();
        try {
            int id = Integer.parseInt(criterio);
            porId = catalogo.stream().filter(p -> p.getId() == id).findFirst();
        } catch (NumberFormatException ignored) { }

        if (porId.isPresent()) return porId.get();

        String needle = criterio.toLowerCase();
        return catalogo.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(needle))
                .findFirst()
                .orElseThrow(() -> new ProductoNoEncontradoException("No se encontró el producto: " + criterio));
    }
}
