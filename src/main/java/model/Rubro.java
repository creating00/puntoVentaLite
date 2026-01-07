/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author jonat
 */
public class Rubro {
    private Long id_rubro;
    private String descripcion;
    private double iva;
    private int estado;

    public Long getId_rubro() {
        return id_rubro;
    }

    public void setId_rubro(Long id_rubro) {
        this.id_rubro = id_rubro;
    }
           
    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getIva() {
        return iva;
    }

    public void setIva(double iva) {
        this.iva = iva;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return descripcion;
    }
    
}
