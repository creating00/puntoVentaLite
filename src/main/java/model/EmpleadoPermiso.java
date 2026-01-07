package model;

/**
 *
 * @author Kevin
 */
public class EmpleadoPermiso {

    private Long id_empleadoPermiso;
    private Empleado id_empleado;
    private Permiso id_permiso;
    private String rol;

    public Long getId_empleadoPermiso() {
        return id_empleadoPermiso;
    }

    public void setId_empleadoPermiso(Long id_empleadoPermiso) {
        this.id_empleadoPermiso = id_empleadoPermiso;
    }

    public Empleado getId_empleado() {
        return id_empleado;
    }

    public void setId_empleado(Empleado id_empleado) {
        this.id_empleado = id_empleado;
    }

    public Permiso getId_permiso() {
        return id_permiso;
    }

    public void setId_permiso(Permiso id_permiso) {
        this.id_permiso = id_permiso;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
