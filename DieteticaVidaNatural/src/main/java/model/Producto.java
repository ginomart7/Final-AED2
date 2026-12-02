/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author marte
 */
public class Producto {
    private int idProducto;
    private String codigo;
    private String descripcion;
    private double precioUnitario;
    private int stockActual;
    private int stockMinimo;
    private boolean activo;
    private Categoria categoria; //no puede ser null
    private Proveedor proveedor; //puede ser null
    
    public Producto(){
        this.activo = true;
    }

    public Producto(int idProducto, String codigo, String descripcion, double precioUnitario, int stockActual, int stockMinimo, boolean activo, Categoria categoria, Proveedor proveedor) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.activo = activo;
        this.categoria = categoria;
        this.proveedor = proveedor;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getStockActual() {
        return stockActual;
    }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }
    
    public boolean estaBajoStock(){
        return this.stockActual <= this.stockMinimo; // el stock actual tiene que ser menor o igual al minimo
    }
    
    public boolean tieneStockSuficiente(int cantidadSolicitada) {
        return cantidadSolicitada > 0 && this.stockActual >= cantidadSolicitada; // verificar stock suficiente antes de agregar a la venta 
    }
    
    public void descontarStock(int cantidadVendida) {
        if (!tieneStockSuficiente(cantidadVendida)) {
            throw new IllegalArgumentException("Stock insuficiente para el producto: " + descripcion);
        }
        this.stockActual -= cantidadVendida;
    }
}
