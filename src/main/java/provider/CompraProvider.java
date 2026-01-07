/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Caja;
import model.Compra;
import model.Empleado;
import model.Producto;
import model.Proveedor;

/**
 *
 * @author jonat
 */
public class CompraProvider {

    private ConexionSqllite conn;

    public CompraProvider() {
        conn = new ConexionSqllite();
    }

    public ArrayList<Producto> ListaProducto(Proveedor proveedor) {
        ArrayList<Producto> lista = new ArrayList<Producto>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM Producto WHERE ESTADO = 0 and ID_PROVEEDOR = ?");
            pstmt.setLong(1, proveedor.getId_proveedor());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Producto producto = new Producto();
                producto.setId_producto(rs.getLong("id_producto"));
                producto.setDescripcion(rs.getString("descripcion"));
                lista.add(producto);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public boolean agregarCompra(Compra compra) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO compra (ID_PRODUCTO, "
                    + "ID_PROVEEDOR, "
                    + "FECHA, "
                    + "IMPORTE, "
                    + "TIPOCOMPRA, "
                    + "DEBITO, "
                    + "CREDITO, "
                    + "CANTIDAD, "
                    + "UNIDAD, "
                    + "TOTAL, "
                    + "ID_EMPLEADO, "
                    + "DETALLE, NROCOMPRA, ID_CAJA) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
            pstmt.setLong(1, compra.getId_producto().getId_producto());
            pstmt.setLong(2, compra.getId_proveedor().getId_proveedor());
            pstmt.setString(3, compra.getFecha());
            pstmt.setDouble(4, compra.getImporte());
            pstmt.setString(5, compra.getTipoCompra());
            pstmt.setDouble(6, compra.getDebito());
            pstmt.setDouble(7, compra.getCredito());
            pstmt.setInt(8, compra.getCantidad());
            pstmt.setString(9, compra.getUnidad());
            pstmt.setDouble(10, compra.getTotal());
            pstmt.setLong(11, compra.getId_empleado().getId_empleado());
            pstmt.setString(12, compra.getDetalle());
            pstmt.setString(13, compra.getNroCompra());
            pstmt.setLong(14, compra.getId_caja_abieta().getId_caja());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public ArrayList<Compra> ListaCompra() {
        ArrayList<Compra> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_COMPRA,CAJA.DESCRIPCION AS CAJADES, PRODUCTO.DESCRIPCION AS PRODESCRI, "
                    + "PROVEEDOR.DESCRIPCION AS PROVEEDESCRI, FECHA, COMPRA.IMPORTE AS COMPIMPO, TIPOCOMPRA, "
                    + "COMPRA.DEBITO AS COMPDEB, COMPRA.CREDITO AS COMPCRED, CANTIDAD, COMPRA.UNIDAD AS COMPUNID, "
                    + "COMPRA.TOTAL AS COMPTOT, ID_EMPLEADO, "
                    + "DETALLE, NROCOMPRA, COMPRA.ESTADO AS COMPEST "
                    + "FROM COMPRA "
                    + "LEFT JOIN PRODUCTO ON COMPRA.ID_PRODUCTO = PRODUCTO.ID_PRODUCTO "
                    + "LEFT JOIN PROVEEDOR ON COMPRA.ID_PROVEEDOR = PROVEEDOR.ID_PROVEEDOR "
                    //+ "LEFT JOIN EMPLEADO ON COMPRA.ID_EMPLEADO = EMPLEADO.ID_EMPLEADO "
                    + "LEFT JOIN CAJA ON COMPRA.ID_CAJA = CAJA.ID_CAJA "
                    + "WHERE COMPEST  = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Compra comp = new Compra();
                Producto prod = new Producto();
                prod.setDescripcion(rs.getString("PRODESCRI"));
                Proveedor provee = new Proveedor();
                provee.setDescripcion(rs.getString("PROVEEDESCRI"));
                Empleado emp = new Empleado();
                Long idD = rs.getLong("ID_EMPLEADO");
                
                if (idD < 0) {
                    String user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(idD * -1) + " - Administrador";
                    emp.setNombre(user);
                    emp.setDni("---");
                } else {
                    emp = new EmpleadoProvider().buscarEmpleado(idD);
                }

                Caja caja = new Caja();
                caja.setDescripcion(rs.getString("CAJADES"));

                comp.setId_compra(rs.getLong("ID_COMPRA"));
                comp.setFecha(rs.getString("FECHA"));
                comp.setImporte(rs.getDouble("COMPIMPO"));
                comp.setTipoCompra(rs.getString("TIPOCOMPRA"));
                comp.setDebito(rs.getDouble("COMPDEB"));
                comp.setCredito(rs.getDouble("COMPCRED"));
                comp.setCantidad(rs.getInt("CANTIDAD"));
                comp.setUnidad(rs.getString("COMPUNID"));
                comp.setTotal(rs.getDouble("COMPTOT"));
                comp.setDetalle(rs.getString("DETALLE"));
                comp.setNroCompra(rs.getString("NROCOMPRA"));
                comp.setId_empleado(emp);
                comp.setId_producto(prod);
                comp.setId_proveedor(provee);
                comp.setId_caja_abieta(caja);
                lista.add(comp);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public Compra RecuperarCompra(Long id) {
        Compra comp = new Compra();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_COMPRA,ID_CAJA , PRODUCTO.ID_PRODUCTO AS PRODESCRI, "
                    + "PROVEEDOR.ID_PROVEEDOR AS PROVEEDESCRI, FECHA, IMPORTE, TIPOCOMPRA, "
                    + "DEBITO, CREDITO, CANTIDAD, COMPRA.UNIDAD AS COMPUNID, "
                    + "TOTAL, DETALLE, NROCOMPRA, COMPRA.ESTADO AS COMPEST, EMPLEADO.ID_EMPLEADO AS IDEMP "
                    + "FROM COMPRA "
                    + "LEFT JOIN PRODUCTO ON COMPRA.ID_PRODUCTO = PRODUCTO.ID_PRODUCTO "
                    + "LEFT JOIN PROVEEDOR ON COMPRA.ID_PROVEEDOR = PROVEEDOR.ID_PROVEEDOR "
                    + "LEFT JOIN EMPLEADO ON COMPRA.ID_EMPLEADO = EMPLEADO.ID_EMPLEADO "
                    + "WHERE ID_COMPRA  = ?");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {

                Producto prod = new Producto();
                prod.setId_producto(rs.getLong("PRODESCRI"));
                Proveedor provee = new Proveedor();
                provee.setId_proveedor(rs.getLong("PROVEEDESCRI"));
                Empleado emp = new Empleado();
                emp.setId_empleado(rs.getLong("IDEMP"));
                Caja caja = new Caja();
                caja.setId_caja(rs.getLong("ID_CAJA"));

                comp.setId_compra(rs.getLong("ID_COMPRA"));
                comp.setFecha(rs.getString("FECHA"));
                comp.setImporte(rs.getDouble("IMPORTE"));
                comp.setTipoCompra(rs.getString("TIPOCOMPRA"));
                comp.setDebito(rs.getDouble("DEBITO"));
                comp.setCredito(rs.getDouble("CREDITO"));
                comp.setCantidad(rs.getInt("CANTIDAD"));
                comp.setUnidad(rs.getString("COMPUNID"));
                comp.setTotal(rs.getDouble("TOTAL"));
                comp.setDetalle(rs.getString("DETALLE"));
                comp.setNroCompra(rs.getString("NROCOMPRA"));
                comp.setId_empleado(emp);
                comp.setId_producto(prod);
                comp.setId_proveedor(provee);
                comp.setId_caja_abieta(caja);
            }
            return comp;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return comp;
    }

    public boolean eliminarCompra(Long comp) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE COMPRA SET ESTADO = 1 WHERE ID_COMPRA = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, comp);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        } finally {
            conn.desconectar();
        }
    }

    public boolean actualizarCompra(Compra compra) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE COMPRA "
                + "SET ID_PRODUCTO = ?, "
                + "ID_PROVEEDOR = ?, "
                + "FECHA = ?, "
                + "IMPORTE = ?, "
                + "TIPOCOMPRA = ?, "
                + "DEBITO = ?, "
                + "CREDITO = ?, "
                + "CANTIDAD = ?, "
                + "UNIDAD = ?, "
                + "TOTAL = ?, "
                + "ID_EMPLEADO = ?, "
                + "DETALLE = ?, "
                + "NROCOMPRA = ?, "
                + "ID_CAJA = ? "
                + "WHERE ID_COMPRA = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, compra.getId_producto().getId_producto());
            pstmt.setLong(2, compra.getId_proveedor().getId_proveedor());
            pstmt.setString(3, compra.getFecha());
            pstmt.setDouble(4, compra.getImporte());
            pstmt.setString(5, compra.getTipoCompra());
            pstmt.setDouble(6, compra.getDebito());
            pstmt.setDouble(7, compra.getCredito());
            pstmt.setInt(8, compra.getCantidad());
            pstmt.setString(9, compra.getUnidad());
            pstmt.setDouble(10, compra.getTotal());
            pstmt.setLong(11, compra.getId_empleado().getId_empleado());
            pstmt.setString(12, compra.getDetalle());
            pstmt.setString(13, compra.getNroCompra());
            pstmt.setLong(14, compra.getId_caja_abieta().getId_caja());
            pstmt.setLong(15, compra.getId_compra());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }
}
