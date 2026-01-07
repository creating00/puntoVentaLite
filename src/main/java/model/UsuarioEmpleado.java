/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author jonat
 */
public class UsuarioEmpleado {
    private Long id_usuarioEmpleado;
    private Long id_usuario;
    private Long id_empleado;
    private int estado;
    
    public Long getId_usuarioEmpleado() {
        return id_usuarioEmpleado;
    }

    public void setId_usuarioEmpleado(Long id_usuarioEmpleado) {
        this.id_usuarioEmpleado = id_usuarioEmpleado;
    }

    public Long getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(Long id_usuario) {
        this.id_usuario = id_usuario;
    }

    public Long getId_empleado() {
        return id_empleado;
    }

    public void setId_empleado(Long id_empleado) {
        this.id_empleado = id_empleado;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }
    
}
