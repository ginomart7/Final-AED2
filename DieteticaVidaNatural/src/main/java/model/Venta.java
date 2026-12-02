/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author marte
 */
public class Venta {
    private int idVenta;
    private LocalDateTime fechaHora;
    private double total;
    private Usuario usuario; //admin que registra ventas
    private Cliente cliente; //opcional queda para futuras mejoras del sistema
    private List<DetalleVenta> detalles; //items de la factura(productos vendidos)
    
    public Venta(){
        this.detalles = new ArrayList<>();
    }
    
    public Venta(Usuario usuario, Cliente cliente) {
        this.fechaHora = LocalDateTime.now();
        this.usuario = usuario;
        this.cliente = cliente;
        this.detalles = new ArrayList<>();
        this.total = 0.0;
    }
    
    public void agregarDetalle(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (!producto.isActivo()) {
            throw new IllegalArgumentException("El producto " + producto.getDescripcion() + " se encuentra inactivo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        // 1. Verificar si el producto ya fue agregado a esta venta
        for (DetalleVenta d : this.detalles) {
            if (d.getProducto().getIdProducto() == producto.getIdProducto()) {
                int nuevaCantidad = d.getCantidad() + cantidad;
                if (!producto.tieneStockSuficiente(nuevaCantidad)) {
                    throw new IllegalArgumentException(
                        "Stock insuficiente de " + producto.getDescripcion() +
                        ". Disponible: " + producto.getStockActual() +
                        ", ya en carrito: " + d.getCantidad()
                    );
                }
                d.setCantidad(nuevaCantidad); // Actualiza cantidad y recalcula subtotal
                this.total = calcularTotal();
                return;
            }
        }

        // 2. Si es un producto nuevo en la venta, validar y agregar
        if (!producto.tieneStockSuficiente(cantidad)) {
            throw new IllegalArgumentException("No hay stock suficiente de " + producto.getDescripcion());
        }
        DetalleVenta detalle = new DetalleVenta(producto, cantidad);
        this.detalles.add(detalle);
        this.total = calcularTotal();
    }

    public boolean quitarDetalle(int idProducto) {
        boolean eliminado = this.detalles.removeIf(
            d -> d.getProducto() != null && d.getProducto().getIdProducto() == idProducto
        );
        if (eliminado) {
            this.total = calcularTotal();
        }
        return eliminado;
    }
    
    public double calcularTotal(){
        double suma = 0.0;
        for (DetalleVenta d : detalles) {
            suma += d.getSubtotal();
        }
        return suma;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
    }
    
    
}
