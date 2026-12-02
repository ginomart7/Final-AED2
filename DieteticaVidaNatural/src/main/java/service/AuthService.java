package service;

import dao.UsuarioDAO;
import java.sql.SQLException;
import model.Usuario;

/**
 * Servicio de autenticacion y validacion de credenciales.
 */
public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Valida las credenciales de un usuario y devuelve el Usuario autenticado con su Rol.
     *
     * @throws IllegalArgumentException si los datos son invalidos o las credenciales no coinciden
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public Usuario login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el nombre de usuario.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar la contrasena.");
        }

        Usuario usuario = usuarioDAO.buscarPorUsername(username.trim());
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario o contrasena incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new IllegalArgumentException("El usuario se encuentra deshabilitado.");
        }

        if (!password.equals(usuario.getPassword())) {
            throw new IllegalArgumentException("Usuario o contrasena incorrectos.");
        }

        return usuario;
    }
}
