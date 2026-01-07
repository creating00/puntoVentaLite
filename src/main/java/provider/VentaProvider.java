/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.CommonMethods;
import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import model.Caja;
import model.CarritoVenta;
import model.Cliente;
import model.Empleado;
import model.Venta;

/**
 *
 * @author jonat
 */
public class VentaProvider {

    private ConexionSqllite conn;

    public VentaProvider() {
        conn = new ConexionSqllite();
    }

    public boolean CarritoVentaRapida(CarritoVenta carrito) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO CARRITOVENTA (DESCRIPCION,PRECIOVENTA,"
                    + "DESCUENTO,RECARGO,SUBTOTAL, TIPOPAGO, NROFACTURA, ID_PRODUCTO, CANTIDAD, FECHA) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?)");
            pstmt.setString(1, carrito.getDescripcion());
            pstmt.setDouble(2, carrito.getPrecioVenta());
            pstmt.setDouble(3, carrito.getDescuento());
            pstmt.setDouble(4, carrito.getRecargo());
            pstmt.setDouble(5, carrito.getSubTotal());
            pstmt.setString(6, carrito.getTipoPago());
            pstmt.setString(7, carrito.getNroFactura());
            if (carrito.getId_producto() == null) {
                pstmt.setNull(8, Types.NULL);
            } else {
                pstmt.setLong(8, carrito.getId_producto());
            }
            pstmt.setInt(9, carrito.getCantidad());
            pstmt.setString(10, carrito.getFecha());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean agregarVenta(Venta venta) { //Provisorio
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO VENTA (OBSERVACION,"
                    + "NROFACTURA, FECHA, ID_CLIENTE, ID_EMPLEADO, TIPOTICKET, ESTADO, "
                    + "PENDIENTE, ID_CAJA, IMPORTE, IMPORTEDEBITO, IMPORTECREDITO, SUBTOTAL, RECARGO, TOTAL) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
            pstmt.setString(1, venta.getObservacion());
            pstmt.setString(2, venta.getNroFactura());
            pstmt.setString(3, venta.getFecha());
            pstmt.setLong(4, venta.getId_cliente().getIdCliente());
            pstmt.setLong(5, venta.getId_empleado().getId_empleado());
            pstmt.setString(6, venta.getTipoTicket());
            pstmt.setInt(7, venta.getEstado());
            pstmt.setInt(8, venta.getPendiente());
            pstmt.setLong(9, venta.getId_caja().getId_caja());
            pstmt.setDouble(10, venta.getImporte());
            pstmt.setDouble(11, venta.getImporteDebito());
            pstmt.setDouble(12, venta.getImporteCredito());
            pstmt.setDouble(13, venta.getSubTotal());
            pstmt.setDouble(14, venta.getRecargo());
            pstmt.setDouble(15, venta.getTotal());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public ArrayList<CarritoVenta> ListaCarritoVenta() {
        ArrayList<CarritoVenta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CARRITOVENTA");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                CarritoVenta carrito = new CarritoVenta();
                carrito.setId_carrito(rs.getLong("ID_CARRITO"));
                carrito.setDescripcion(rs.getString("DESCRIPCION"));
                carrito.setCantidad(rs.getInt("CANTIDAD"));
                carrito.setPrecioVenta(rs.getDouble("PRECIOVENTA"));
                carrito.setDescuento(rs.getDouble("DESCUENTO"));
                carrito.setRecargo(rs.getDouble("RECARGO"));
                carrito.setSubTotal(rs.getDouble("SUBTOTAL"));
                carrito.setTipoPago(rs.getString("TIPOPAGO"));
                lista.add(carrito);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public ArrayList<CarritoVenta> ListaCarritoVentaFactura(String nroF) {
        ArrayList<CarritoVenta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CARRITOVENTA "
                    + "WHERE ESTADO = 0 AND NROFACTURA = '" + nroF + "';");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                CarritoVenta carrito = new CarritoVenta();
                carrito.setId_carrito(rs.getLong("ID_CARRITO"));
                carrito.setId_producto(rs.getLong("ID_PRODUCTO"));
                carrito.setDescripcion(rs.getString("DESCRIPCION"));
                carrito.setCantidad(rs.getInt("CANTIDAD"));
                carrito.setPrecioVenta(rs.getDouble("PRECIOVENTA"));
                carrito.setDescuento(rs.getDouble("DESCUENTO"));
                carrito.setRecargo(rs.getDouble("RECARGO"));
                carrito.setSubTotal(rs.getDouble("SUBTOTAL"));
                carrito.setTipoPago(rs.getString("TIPOPAGO"));
                lista.add(carrito);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public ArrayList<CarritoVenta> ListaCarritoVentaFacturaA(String nroF) {
        ArrayList<CarritoVenta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CARRITOVENTA "
                    + "WHERE ESTADO = 0 AND NROFACTURA = '" + nroF + "';");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                double precioVenta = rs.getDouble("PRECIOVENTA");
                double ivaPercent = rs.getDouble("IVA");
                double iva = new CommonMethods().obtenerIva(precioVenta, ivaPercent);

                CarritoVenta carrito = new CarritoVenta();
                carrito.setId_carrito(rs.getLong("ID_CARRITO"));
                carrito.setId_producto(rs.getLong("ID_PRODUCTO"));
                carrito.setDescripcion(rs.getString("DESCRIPCION"));
                carrito.setCantidad(rs.getInt("CANTIDAD"));
                carrito.setPrecioVenta(precioVenta - iva);
                carrito.setDescuento(rs.getDouble("DESCUENTO"));
                carrito.setRecargo(rs.getDouble("RECARGO"));
                carrito.setSubTotal(rs.getDouble("SUBTOTAL"));
                carrito.setTipoPago(rs.getString("TIPOPAGO"));
                carrito.setIva(ivaPercent);
                lista.add(carrito);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public ArrayList<Venta> ListaVentaFactura(String pendiente) {
        ArrayList<Venta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_VENTA, NROFACTURA, "
                    + "VENTA.ID_EMPLEADO AS VENTA_ID_EMPLEADO, "
                    + "CLI.ID_CLIENTE AS CLI_ID_CLIENTE, CLI.NOMBRE AS CLI_NOMBRE, CLI.DNI AS CLI_DNI "
                    + "FROM VENTA "
                    //+ "LEFT JOIN EMPLEADO EMP ON EMP.ID_EMPLEADO = VENTA.ID_EMPLEADO "
                    + "LEFT JOIN CLIENTE CLI ON CLI.ID_CLIENTE = VENTA.ID_CLIENTE "
                    + "WHERE VENTA.ESTADO = 0 AND VENTA.PENDIENTE = '" + pendiente + "';");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Venta carrito = new Venta();
                Cliente c = new Cliente();
                Empleado e = new Empleado();

                Long idD = rs.getLong("VENTA_ID_EMPLEADO");

                if (idD < 0) {
                    String user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(idD * -1) + " - Administrador";
                    e.setNombre(user);
                    e.setDni("---");
                } else {
                    e = new EmpleadoProvider().buscarEmpleado(idD);
                }

                c.setIdCliente(rs.getLong("CLI_ID_CLIENTE"));
                c.setNombre(rs.getString("CLI_NOMBRE"));
                c.setDni(rs.getString("CLI_DNI"));

                carrito.setId_venta(rs.getLong("ID_VENTA"));
                carrito.setNroFactura(rs.getString("NROFACTURA"));
                carrito.setId_empleado(e);
                carrito.setId_cliente(c);
                lista.add(carrito);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }
    
    public ArrayList<Venta> ListaVentaFacturaPedidos(String pedido) {
        ArrayList<Venta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_VENTA, NROFACTURA, "
                    + "VENTA.ID_EMPLEADO AS VENTA_ID_EMPLEADO, "
                    + "CLI.ID_CLIENTE AS CLI_ID_CLIENTE, CLI.NOMBRE AS CLI_NOMBRE, CLI.DNI AS CLI_DNI "
                    + "FROM VENTA "
                    //+ "LEFT JOIN EMPLEADO EMP ON EMP.ID_EMPLEADO = VENTA.ID_EMPLEADO "
                    + "LEFT JOIN CLIENTE CLI ON CLI.ID_CLIENTE = VENTA.ID_CLIENTE "
                    + "WHERE VENTA.ESTADO = 0 AND VENTA.PEDIDO = '" + pedido + "';");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Venta carrito = new Venta();
                Cliente c = new Cliente();
                Empleado e = new Empleado();

                Long idD = rs.getLong("VENTA_ID_EMPLEADO");

                if (idD < 0) {
                    String user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(idD * -1) + " - Administrador";
                    e.setNombre(user);
                    e.setDni("---");
                } else {
                    e = new EmpleadoProvider().buscarEmpleado(idD);
                }

                c.setIdCliente(rs.getLong("CLI_ID_CLIENTE"));
                c.setNombre(rs.getString("CLI_NOMBRE"));
                c.setDni(rs.getString("CLI_DNI"));

                carrito.setId_venta(rs.getLong("ID_VENTA"));
                carrito.setNroFactura(rs.getString("NROFACTURA"));
                carrito.setId_empleado(e);
                carrito.setId_cliente(c);
                lista.add(carrito);
            }
            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public Long obtenerUltimoCodigo() throws Exception {
        ResultSet rs = null;
        //PreparedStatement stmt = conn.connect().prepareStatement("SELECT DISTINCT ID_VENTA FROM VENTA "
        PreparedStatement stmt = conn.connect().prepareStatement("SELECT DISTINCT ID_VENTA FROM VENTA "
                + "ORDER BY ID_VENTA DESC LIMIT 1");
        try {
            rs = stmt.executeQuery();
            if (rs.next()) {
                //String resultado = rs.getString("NROFACTURA");
                //resultado = resultado.replace("[^A-Za-z]", "");
                return rs.getLong("ID_VENTA");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return 0L;
    }

    public void eliminar(Long id) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CARRITOVENTA SET ESTADO = 1 "
                + "WHERE ID_CARRITO = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            //return true;
        } catch (SQLException e) {
            //return false;
        } finally {
            conn.desconectar();
        }
    }

    public void eliminarCarrito(String id) {
        PreparedStatement pstmt = null;
        String sql = "DELETE FROM CARRITOVENTA "
                + "WHERE NROFACTURA = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            //return true;
        } catch (SQLException e) {
            //return false;
        } finally {
            conn.desconectar();
        }
    }

    public void eliminaVenta(Long id) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE VENTA SET ESTADO = 1,PEDIDO = 0 "
                + "WHERE ID_VENTA = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            //return true;
        } catch (SQLException e) {
            //return false;
        } finally {
            conn.desconectar();
        }
    }

    public boolean actualizarProducto(CarritoVenta prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CARRITOVENTA SET "
                + "ID_PRODUCTO= ?, "
                + "DESCRIPCION= ?, "
                + "CANTIDAD= ?, "
                + "PRECIOVENTA= ?, "
                + "DESCUENTO= ?, "
                + "RECARGO= ?, "
                + "SUBTOTAL= ?, "
                + "TIPOPAGO= ?, "
                + "FECHA= ? "
                + "WHERE ID_CARRITO = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            if (prod.getId_producto() == null) {
                pstmt.setNull(1, Types.NULL);
            } else {
                pstmt.setLong(1, prod.getId_producto());
            }
            //pstmt.setLong(1, prod.getId_producto());
            pstmt.setString(2, prod.getDescripcion());
            pstmt.setInt(3, prod.getCantidad());
            pstmt.setDouble(4, prod.getPrecioVenta());
            pstmt.setDouble(5, prod.getDescuento());
            pstmt.setDouble(6, prod.getRecargo());
            pstmt.setDouble(7, prod.getSubTotal());
            pstmt.setString(8, prod.getTipoPago());
            pstmt.setString(9, prod.getFecha());
            pstmt.setLong(10, prod.getId_carrito());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarCantidad(CarritoVenta prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CARRITOVENTA SET "
                + "CANTIDAD= ?, "
                + "PRECIOVENTA= ?, "
                + "DESCUENTO= ?, "
                + "RECARGO= ?, "
                + "SUBTOTAL= ?, "
                + "FECHA= ? "
                + "WHERE ID_CARRITO = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setInt(1, prod.getCantidad());
            pstmt.setDouble(2, prod.getPrecioVenta());
            pstmt.setDouble(3, prod.getDescuento());
            pstmt.setDouble(4, prod.getRecargo());
            pstmt.setDouble(5, prod.getSubTotal());
            pstmt.setString(6, prod.getFecha());
            pstmt.setLong(7, prod.getId_carrito());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarVenta(Venta venta) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE VENTA SET OBSERVACION = ?, "
                + "NROFACTURA = ?, FECHA = ?, "
                + "ID_CLIENTE = ?, ID_EMPLEADO = ?, "
                + "TIPOTICKET = ?, ESTADO = ?, PENDIENTE = ?, "
                + "ID_CAJA = ?, IMPORTE = ?, IMPORTEDEBITO = ?, "
                + "IMPORTECREDITO = ?, SUBTOTAL = ?, RECARGO = ?, TOTAL = ? "
                + "WHERE ID_VENTA = ?; ";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, venta.getObservacion());
            pstmt.setString(2, venta.getNroFactura());
            pstmt.setString(3, venta.getFecha());
            pstmt.setLong(4, venta.getId_cliente().getIdCliente());
            pstmt.setLong(5, venta.getId_empleado().getId_empleado());
            pstmt.setString(6, venta.getTipoTicket());
            pstmt.setInt(7, venta.getEstado());
            pstmt.setInt(8, venta.getPendiente());
            pstmt.setLong(9, venta.getId_caja().getId_caja());
            pstmt.setDouble(10, venta.getImporte());
            pstmt.setDouble(11, venta.getImporteDebito());
            pstmt.setDouble(12, venta.getImporteCredito());
            pstmt.setDouble(13, venta.getSubTotal());
            pstmt.setDouble(14, venta.getRecargo());
            pstmt.setDouble(15, venta.getTotal());
            pstmt.setLong(16, venta.getId_venta());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarVentaAfip(Venta venta) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE VENTA SET "
                + "CAE = ?, "
                + "VTOCAE = ?, "
                + "COMPROBANTE_AFIP = ? "
                + "WHERE NROFACTURA = ?;";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, venta.getCae());
            pstmt.setString(2, venta.getVtocae());
            pstmt.setString(3, venta.getComprobante_afip());
            pstmt.setString(4, venta.getNroFactura());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public Venta VentaFactura(Long id) {
        ArrayList<Venta> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Venta carrito = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_VENTA, "
                    + "VENTA.IMPORTE AS VENTA_IMPORTE, "
                    + "VENTA.IMPORTEDEBITO AS VENTA_IMPORTEDEBITO, "
                    + "VENTA.IMPORTECREDITO AS VENTA_IMPORTECREDITO, "
                    + "VENTA.SUBTOTAL AS VENTA_SUBTOTAL, "
                    + "VENTA.DESCUENTO AS VENTA_DESCUENTO, "
                    + "VENTA.RECARGO AS VENTA_RECARGO, "
                    + "VENTA.TOTAL AS VENTA_TOTAL, "
                    + "VENTA.OBSERVACION AS VENTA_OBSERVACION, "
                    + "VENTA.FECHA AS VENTA_FECHA, "
                    + "CAJ.ID_CAJA AS CAJ_ID_CAJA, "
                    + "CAJ.DESCRIPCION AS CAJ_DESCRIPCION, "
                    + "NROFACTURA, "
                    + "ID_EMPLEADO AS EMP_ID_EMPLEADO, "
                    + "CLI.ID_CLIENTE AS CLI_ID_CLIENTE, CLI.NOMBRE AS CLI_NOMBRE, CLI.DNI AS CLI_DNI, "
                    + "CLI.TELEFONO AS CLI_TELEFONO, CLI.EMAIL AS CLI_EMAIL "
                    + "FROM VENTA "
                    //+ "LEFT JOIN EMPLEADO EMP ON EMP.ID_EMPLEADO = VENTA.ID_EMPLEADO "
                    + "LEFT JOIN CLIENTE CLI ON CLI.ID_CLIENTE = VENTA.ID_CLIENTE "
                    + "LEFT JOIN CAJA CAJ ON CLI.ID_CLIENTE = VENTA.ID_CLIENTE "
                    + "WHERE ID_VENTA= ?;");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                carrito = new Venta();
                Cliente c = new Cliente();
                Empleado e = new Empleado();
                Caja caja = new Caja();

                c.setIdCliente(rs.getLong("CLI_ID_CLIENTE"));
                c.setNombre(rs.getString("CLI_NOMBRE"));
                c.setDni(rs.getString("CLI_DNI"));
                c.setTelefono(rs.getString("CLI_TELEFONO"));
                c.setEmail(rs.getString("CLI_EMAIL"));
                Long idD = rs.getLong("EMP_ID_EMPLEADO");
                System.out.println(idD);
                if (rs.getLong("EMP_ID_EMPLEADO") < 0) {

                    String user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(idD * -1) + " - Administrador";
                    e.setNombre(user);
                    e.setDni("---");
                } else {
                    e = new EmpleadoProvider().buscarEmpleado(idD);
                }

                caja.setId_caja(rs.getLong("CAJ_ID_CAJA"));
                caja.setDescripcion(rs.getString("CAJ_DESCRIPCION"));

                carrito.setId_venta(rs.getLong("ID_VENTA"));
                carrito.setNroFactura(rs.getString("NROFACTURA"));
                carrito.setId_empleado(e);
                carrito.setId_cliente(c);
                carrito.setId_caja(caja);
                carrito.setImporte(rs.getDouble("VENTA_IMPORTE"));
                carrito.setImporteCredito(rs.getDouble("VENTA_IMPORTECREDITO"));
                carrito.setImporteDebito(rs.getDouble("VENTA_IMPORTEDEBITO"));
                carrito.setSubTotal(rs.getDouble("VENTA_SUBTOTAL"));
                carrito.setTotal(rs.getDouble("VENTA_TOTAL"));
                carrito.setDescuento(rs.getDouble("VENTA_DESCUENTO"));
                carrito.setRecargo(rs.getDouble("VENTA_RECARGO"));
                carrito.setObservacion(rs.getString("VENTA_OBSERVACION"));
                carrito.setFecha(rs.getString("VENTA_FECHA"));
                lista.add(carrito);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return carrito;
    }
}
