/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kevin
 */
public class Caja {

    private Long id_caja;
    private String descripcion;
    private String fechaabierta;
    private String fechacerrada;
    private double debito;
    private double importe;
    private double salidaefectivo;
    private double total;
    double credito;
    private int estado;
    private double salidaDebito;
    private double salidaCredito;

    public Long getId_caja() {
        return id_caja;
    }

    public void setId_caja(Long id_caja) {
        this.id_caja = id_caja;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFechaabierta() {
        return fechaabierta;
    }

    public void setFechaabierta(String fechaabierta) {
        this.fechaabierta = fechaabierta;
    }

    public String getFechacerrada() {
        return fechacerrada;
    }

    public void setFechacerrada(String fechacerrada) {
        this.fechacerrada = fechacerrada;
    }

    public double getImporte() {
        return importe;
    }

    public void setImporte(double importe) {
        this.importe = importe;
    }

    public double getSalidaefectivo() {
        return salidaefectivo;
    }

    public void setSalidaefectivo(double salidaefectivo) {
        this.salidaefectivo = salidaefectivo;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getDebito() {
        return debito;
    }

    public void setDebito(double debito) {
        this.debito = debito;
    }

    public double getCredito() {
        return credito;
    }

    public void setCredito(double credito) {
        this.credito = credito;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public double getSalidaDebito() {
        return salidaDebito;
    }

    public void setSalidaDebito(double salidaDebito) {
        this.salidaDebito = salidaDebito;
    }

    public double getSalidaCredito() {
        return salidaCredito;
    }

    public void setSalidaCredito(double salidaCredito) {
        this.salidaCredito = salidaCredito;
    }
    
    

    @Override
    public String toString() {
        return descripcion.toUpperCase();
    }
}
