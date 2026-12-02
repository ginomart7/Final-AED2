package service;

import dao.CategoriaDAO;
import dao.ProductoDAO;
import dao.ProveedorDAO;
import java.sql.SQLException;
import java.util.List;
import model.Categoria;
import model.Producto;
import model.Proveedor;

/**
 * Logica de negocio y validaciones para la gestion de productos y stock.
 */
public class ProductoService {

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;
    private final ProveedorDAO proveedorDAO;

    public ProductoService() {
        this.productoDAO = new ProductoDAO();
        this.categoriaDAO = new CategoriaDAO();
        this.proveedorDAO = new ProveedorDAO();
    }

    /**
     * Registra un producto nuevo luego de validar reglas de negocio y unicidad del codigo.
     */
    public Producto registrarProducto(Producto producto) throws SQLException {
        validarDatosProducto(producto);

        String codigoNormalizado = producto.getCodigo().trim().toUpperCase();
        producto.setCodigo(codigoNormalizado);
        producto.setDescripcion(producto.getDescripcion().trim());

        Producto existente = productoDAO.buscarPorCodigo(codigoNormalizado);
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el codigo: " + codigoNormalizado);
        }

        producto.setActivo(true);
        productoDAO.insertar(producto);
        return producto;
    }

    /**
     * Modifica los datos de un producto existente.
     */
    public void modificarProducto(Producto producto) throws SQLException {
        if (producto == null || producto.getIdProducto() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un producto valido para modificar.");
        }
        validarDatosProducto(producto);

        String codigoNormalizado = producto.getCodigo().trim().toUpperCase();
        producto.setCodigo(codigoNormalizado);
        producto.setDescripcion(producto.getDescripcion().trim());

        Producto existenteConMismoCodigo = productoDAO.buscarPorCodigo(codigoNormalizado);
        if (existenteConMismoCodigo != null && existenteConMismoCodigo.getIdProducto() != producto.getIdProducto()) {
            throw new IllegalArgumentException("Otro producto ya utiliza el codigo: " + codigoNormalizado);
        }

        boolean actualizado = productoDAO.actualizar(producto);
        if (!actualizado) {
            throw new IllegalArgumentException("No se encontro el producto a modificar.");
        }
    }

    /**
     * Realiza la baja logica de un producto (activo = false).
     */
    public void darDeBajaProducto(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("ID de producto invalido.");
        }
        boolean ok = productoDAO.bajaLogica(idProducto);
        if (!ok) {
            throw new IllegalArgumentException("No se encontro el producto para dar de baja.");
        }
    }

    /**
     * Reactiva un producto dado de baja logicamente (activo = true).
     */
    public void reactivarProducto(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("ID de producto invalido.");
        }
        boolean ok = productoDAO.reactivar(idProducto);
        if (!ok) {
            throw new IllegalArgumentException("No se encontro el producto para reactivar.");
        }
    }

    /**
     * Busca un producto por su codigo identificador (normalizado a mayusculas).
     */
    public Producto buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un codigo para buscar.");
        }
        return productoDAO.buscarPorCodigo(codigo.trim().toUpperCase());
    }

    /**
     * Busca un producto por su ID interno.
     */
    public Producto buscarPorId(int idProducto) throws SQLException {
        return productoDAO.buscarPorId(idProducto);
    }

    /**
     * Lista todos los productos activos.
     */
    public List<Producto> listarProductosActivos() throws SQLException {
        return productoDAO.listar(true);
    }

    /**
     * Lista todos los productos registrados (activos e inactivos).
     */
    public List<Producto> listarTodosLosProductos() throws SQLException {
        return productoDAO.listar(false);
    }

    /**
     * Reporte para Gerente: productos activos cuyo stock actual es menor o igual al stock minimo.
     */
    public List<Producto> obtenerReporteBajoStock() throws SQLException {
        return productoDAO.listarBajoStock();
    }

    public List<Categoria> listarCategorias() throws SQLException {
        return categoriaDAO.listarTodas();
    }

    public List<Proveedor> listarProveedoresActivos() throws SQLException {
        return proveedorDAO.listarActivos();
    }

    private void validarDatosProducto(Producto p) {
        if (p == null) {
            throw new IllegalArgumentException("Los datos del producto son obligatorios.");
        }
        if (p.getCodigo() == null || p.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del producto es obligatorio.");
        }
        if (p.getCodigo().trim().length() > 45) {
            throw new IllegalArgumentException("El codigo no puede superar los 45 caracteres.");
        }
        if (p.getDescripcion() == null || p.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion del producto es obligatoria.");
        }
        if (p.getDescripcion().trim().length() > 150) {
            throw new IllegalArgumentException("La descripcion no puede superar los 150 caracteres.");
        }
        if (Double.isNaN(p.getPrecioUnitario()) || Double.isInfinite(p.getPrecioUnitario()) || p.getPrecioUnitario() <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser un numero valido mayor a cero.");
        }
        if (p.getPrecioUnitario() > 99_999_999.99) {
            throw new IllegalArgumentException("El precio unitario supera el limite maximo permitido.");
        }
        if (p.getStockActual() < 0) {
            throw new IllegalArgumentException("El stock actual no puede ser negativo.");
        }
        if (p.getStockMinimo() < 0) {
            throw new IllegalArgumentException("El stock minimo no puede ser negativo.");
        }
        if (p.getCategoria() == null || p.getCategoria().getIdCategoria() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una categoria valida.");
        }
    }
}
