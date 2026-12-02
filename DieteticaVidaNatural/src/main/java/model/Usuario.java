/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author marte
 */
public class Usuario {
    private int idUsuario;
    private String nombre;
    private String username;
    private String password;
    private boolean activo;
    private Rol rol; //fk roles
    
    public Usuario(){
        this.activo = true;
    }

    public Usuario(int idUsuario, String nombre, String username, String password, boolean activo, Rol rol) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.username = username;
        this.password = password;
        this.activo = activo;
        this.rol = rol;
    }
    
    public boolean esGerente() {
        return rol != null && "gerente".equalsIgnoreCase(rol.getNombre());
    }

    public boolean esAdministrativo() {
        return rol != null && "administrativo".equalsIgnoreCase(rol.getNombre());
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    @Override
    public String toString() {
        return nombre + " (" + username + ")";
    }
}
