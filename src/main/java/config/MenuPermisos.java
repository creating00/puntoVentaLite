/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import io.grpc.netty.shaded.io.netty.util.Constant;

/**
 *
 * @author Kevin
 */
public class MenuPermisos {
    private final String adminCliente = "ADC"; 
    private final String adminEmpleado = "ADE"; 
    private final String adminProducto = "ADP"; 
    private final String adminProveedor = "APR"; 
    private final String adminVenta = "ADV"; 
    private final String adminCompra = "ACP"; 
    private final String adminInforme = "ADI"; 
    private final String adminCaja = "ACJ"; 
    private final String adminConfig = "ACG"; 

    public String getAdminCliente() {
        return adminCliente;
    }

    public String getAdminEmpleado() {
        return adminEmpleado;
    }

    public String getAdminProducto() {
        return adminProducto;
    }

    public String getAdminProveedor() {
        return adminProveedor;
    }

    public String getAdminVenta() {
        return adminVenta;
    }

    public String getAdminCompra() {
        return adminCompra;
    }

    public String getAdminInforme() {
        return adminInforme;
    }

    public String getAdminCaja() {
        return adminCaja;
    }

    public String getAdminConfig() {
        return adminConfig;
    }
    
    
}
