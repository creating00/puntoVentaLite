package model;

import java.sql.Blob;

/**
 *
 * @author jonat
 */
public class Configuracion {

    private Long id_configuracion;
    private String nombreNegocio;
    private String cuit;
    private String telefono;
    private String direccion;
    private String ptoVenta;
    private Blob cert;
    private Blob key;

    public Long getId_configuracion() {
        return id_configuracion;
    }

    public void setId_configuracion(Long id_configuracion) {
        this.id_configuracion = id_configuracion;
    }

    public String getNombreNegocio() {
        return nombreNegocio;
    }

    public void setNombreNegocio(String nombreNegocio) {
        this.nombreNegocio = nombreNegocio;
    }

    public String getCuit() {
        return cuit;
    }

    public void setCuit(String cuit) {
        this.cuit = cuit;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Blob getCert() {
        return cert;
    }

    public void setCert(Blob cert) {
        this.cert = cert;
    }

    public Blob getKey() {
        return key;
    }

    public void setKey(Blob key) {
        this.key = key;
    }

    public String getPtoVenta() {
        return ptoVenta;
    }

    public void setPtoVenta(String ptoVenta) {
        this.ptoVenta = ptoVenta;
    }
}
