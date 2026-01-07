package provider;

import config.CommonMethods;
import config.ConexionSqllite;
import java.sql.Blob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Producto;
import model.Proveedor;
import model.Rubro;

/**
 *
 * @author Kevin
 */
public class ProductoProvider {

    private ConexionSqllite conn;

    public ProductoProvider() {
        conn = new ConexionSqllite();
    }

    public boolean agregarProducto(Producto prod) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO producto (codigo, "
                    + "descripcion, imagen ) "
                    + "VALUES(?, ?, ?);");
            pstmt.setString(1, prod.getCodigo());
            pstmt.setString(2, prod.getDescripcion());
            if (prod.getImagen() == null) {
                pstmt.setNull(3, java.sql.Types.BLOB);
            } else {
                //int blobLength = (int) prod.getImagen().length();
                //byte[] blobAsBytes = prod.getImagen().getBytes(1, blobLength);

                pstmt.setBytes(3, CommonMethods.convertBlobToBytes(prod.getImagen()));
            }
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Long recuperarIdInsert() {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT id_producto FROM producto ORDER BY id_producto DESC LIMIT 1");
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getLong("id_producto");
            }
        } catch (SQLException ex) {
            Logger.getLogger(ProductoProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            // Cierra el ResultSet
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException ex) {
                    Logger.getLogger(ProductoProvider.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    /* ignored */
                }
            }
            // Cierra la conexión
            if (conn != null) {
                conn.desconectar();
            }
        }
        return null;
    }

    public boolean actualizarProducto(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET codigo = ?, "
                + "descripcion = ?, "
                + "imagen = ? "
                + "WHERE id_producto = ? AND estado = 0 ";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, prod.getCodigo());
            pstmt.setString(2, prod.getDescripcion());

            if (prod.getImagen() == null) {
                pstmt.setNull(3, java.sql.Types.BLOB);
            } else {
                pstmt.setBytes(3, CommonMethods.convertBlobToBytes(prod.getImagen()));
            }
            pstmt.setLong(4, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarProductoUnidad(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET unidad = ?, "
                + "id_proveedor = ?, "
                + "id_rubro = ?, "
                + "enoferta = ?, "
                + "fechaCarga = ? "
                + "WHERE id_producto = ? AND estado = 0 ";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, prod.getUnidad());
            pstmt.setLong(2, prod.getId_proveedor().getId_proveedor());
            pstmt.setLong(3, prod.getId_rubro().getId_rubro());
            pstmt.setInt(4, prod.getEnOferta());
            pstmt.setString(5, prod.getFechaCarga());
            pstmt.setLong(6, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarProductoTipoPrecio(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET tipoprecio = ?, "
                + "preciocosto = ?, "
                + "iva = ?, "
                + "utilidad = ?, "
                + "preciomenor = ?, "
                + "preciomayor = ?, "
                + "fechaactualizacion = ? "
                + "WHERE id_producto = ? AND estado = 0 ";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, prod.getTipoPrecio());
            pstmt.setDouble(2, prod.getPrecioCosto());
            pstmt.setDouble(3, prod.getIva());
            pstmt.setDouble(4, prod.getUtilidad());
            pstmt.setDouble(5, prod.getPrecioMenor());
            pstmt.setDouble(6, prod.getPrecioMayor());
            pstmt.setString(7, prod.getFechaActualizacion());
            pstmt.setLong(8, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarProductoStock(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET stockactual = ?, "
                + "stockminimo = ?, "
                + "stockmaximo = ? "
                + "WHERE id_producto = ? AND estado = 0";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setInt(1, prod.getStockActual());
            pstmt.setInt(2, prod.getStockMinimo());
            pstmt.setInt(3, prod.getStockMaximo());
            pstmt.setLong(4, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarProductoVencimiento(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET fechavencimiento = ?, "
                + "alertavencimiento = ? "
                + "WHERE id_producto = ? AND estado = 0";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, prod.getFechaVencimiento());
            pstmt.setInt(2, prod.getAlertaVencimiento());
            pstmt.setLong(3, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean actualizarProductoStockRapido(Producto prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET STOCKACTUAL = ?, "
                + "FECHAACTUALIZACION = ?, "
                + "STOCKMAXIMO = ?, "
                + "STOCKMINIMO = ? "
                + "WHERE ID_PRODUCTO = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setInt(1, prod.getStockActual());
            pstmt.setString(2, prod.getFechaActualizacion());
            pstmt.setInt(3, prod.getStockMaximo());
            pstmt.setInt(4, prod.getStockMinimo());
            pstmt.setLong(5, prod.getId_producto());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public boolean eliminarProducto(Long prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE producto SET estado = 1 WHERE id_producto = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, prod);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        } finally {
            conn.desconectar();
        }
    }

    public long buscarProveedorExistente(Producto prod) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO FROM PRODUCTO WHERE CODIGO = ?");
            pstmt.setString(1, prod.getCodigo());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("id_producto");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    public Producto buscarProductoModificar(Long id) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rubro r;
        Proveedor prov;
        Producto prod = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM PRODUCTO WHERE ID_PRODUCTO = ?");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                prod = new Producto();
                r = new Rubro();
                prov = new Proveedor();

                prod.setId_producto(rs.getLong("id_producto"));
                prod.setCodigo(rs.getString("codigo"));
                prod.setDescripcion(rs.getString("descripcion"));
                prod.setUnidad(rs.getString("unidad"));
                prod.setStockActual(rs.getInt("stockactual"));
                prod.setStockMinimo(rs.getInt("stockminimo"));
                prod.setStockMaximo(rs.getInt("stockmaximo"));
                prod.setTipoPrecio(rs.getString("tipoprecio"));
                prod.setPrecioCosto(rs.getDouble("preciocosto"));
                prod.setIva(rs.getDouble("iva"));
                prod.setUtilidad(rs.getDouble("utilidad"));
                prod.setPrecioMenor(rs.getDouble("precioMenor"));
                prod.setPrecioMayor(rs.getDouble("precioMayor"));
                prod.setFechaActualizacion(rs.getString("fechaactualizacion"));
                prod.setFechaVencimiento(rs.getString("fechavencimiento"));
                prod.setAlertaVencimiento(rs.getInt("alertavencimiento"));
                prod.setEnOferta(rs.getInt("enoferta"));
                prov.setId_proveedor(rs.getLong("id_proveedor"));
                prod.setId_proveedor(prov);
                r.setId_rubro(rs.getLong("id_rubro"));
                prod.setId_rubro(r);

                if (rs.getBytes("imagen") != null) {
                    byte[] byt = rs.getBytes("imagen");
                    Blob blob = new javax.sql.rowset.serial.SerialBlob(byt);
                    prod.setImagen(blob);
                }

                prod.setFechaCarga(rs.getString("fechacarga"));
                return prod;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return prod;
    }

    public ArrayList<Producto> ListaProducto() {
        ArrayList<Producto> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rubro rubro;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, "
                    + "PRODUCTO.DESCRIPCION AS PRODDES, PRODUCTO.IVA AS PRODIVA,TIPOPRECIO, PRECIOMENOR,PRECIOMAYOR ,STOCKACTUAL, PRODUCTO.ID_RUBRO, "
                    + "FECHAVENCIMIENTO,RUBRO.DESCRIPCION AS RUBRODES, CODIGO "
                    + "FROM PRODUCTO LEFT JOIN RUBRO ON PRODUCTO.ID_RUBRO = RUBRO.ID_RUBRO "
                    + "WHERE PRODUCTO.ESTADO = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Producto prod = new Producto();

                rubro = new Rubro();
                rubro.setId_rubro(rs.getLong("id_rubro"));
                rubro.setDescripcion(rs.getString("RUBRODES"));

                prod.setId_producto(rs.getLong("id_producto"));
                prod.setCodigo(rs.getString("CODIGO"));
                prod.setDescripcion(rs.getString("PRODDES"));
                prod.setIva(rs.getDouble("PRODIVA"));
                prod.setTipoPrecio(rs.getString("tipoprecio"));
                prod.setPrecioMenor(rs.getDouble("PRECIOMENOR"));

                prod.setPrecioMayor(rs.getDouble("PRECIOMAYOR"));
                prod.setStockActual(rs.getInt("stockactual"));
                prod.setId_rubro(rubro);
                prod.setFechaVencimiento(rs.getString("fechavencimiento"));
                lista.add(prod);
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public ArrayList<Producto> ListaProductoJasper() {
        ArrayList<Producto> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rubro rubro;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, "
                    + "PRODUCTO.DESCRIPCION AS PRODDES, PRODUCTO.IVA AS PRODIVA,TIPOPRECIO, PRECIOMENOR,PRECIOMAYOR ,STOCKACTUAL, PRODUCTO.ID_RUBRO, "
                    + "FECHAVENCIMIENTO,RUBRO.DESCRIPCION AS RUBRODES "
                    + "FROM PRODUCTO LEFT JOIN RUBRO ON PRODUCTO.ID_RUBRO = RUBRO.ID_RUBRO "
                    + "WHERE PRODUCTO.ESTADO = 0");
            rs = pstmt.executeQuery();
            Long i = 0L;
            while (rs.next()) {
                Producto prod = new Producto();
                rubro = new Rubro();

                String rub = rs.getString("RUBRODES") == null ? "---" : rs.getString("RUBRODES");
                rubro.setDescripcion(rub);

                prod.setId_producto(i++);

                String prove = rs.getString("PRODDES") == null ? "---" : rs.getString("PRODDES");
                prod.setDescripcion(prove);

                prod.setIva(rs.getDouble("PRODIVA"));

                String tp = rs.getString("tipoprecio") == null ? "---" : rs.getString("tipoprecio");
                prod.setTipoPrecio(tp);

                prod.setPrecioMenor(rs.getDouble("precioMenor"));
                prod.setPrecioMayor(rs.getDouble("precioMayor"));
                prod.setStockActual(rs.getInt("stockactual"));
                prod.setId_rubro(rubro);

                String fecha = rs.getString("fechavencimiento") == null ? "---" : rs.getString("fechavencimiento");
                prod.setFechaVencimiento(fecha);
                lista.add(prod);
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public ArrayList<Producto> ListaProductoRubro(Long idRubro) {
        ArrayList<Producto> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rubro rubro;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, "
                    + "PRODUCTO.DESCRIPCION AS PRODDES, PRODUCTO.IVA AS PRODIVA,TIPOPRECIO, PRECIOVENTA, STOCKACTUAL, PRODUCTO.ID_RUBRO, "
                    + "FECHAVENCIMIENTO,RUBRO.DESCRIPCION AS RUBRODES "
                    + "FROM PRODUCTO LEFT JOIN RUBRO ON PRODUCTO.ID_RUBRO = RUBRO.ID_RUBRO "
                    + "WHERE PRODUCTO.ID_RUBRO= ? AND PRODUCTO.ESTADO = 0");
            pstmt.setLong(1, idRubro);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Producto prod = new Producto();

                rubro = new Rubro();
                rubro.setId_rubro(rs.getLong("id_rubro"));
                rubro.setDescripcion(rs.getString("RUBRODES"));

                prod.setId_producto(rs.getLong("id_producto"));
                prod.setDescripcion(rs.getString("PRODDES"));
                prod.setIva(rs.getDouble("PRODIVA"));
                prod.setTipoPrecio(rs.getString("tipoprecio"));
                prod.setPrecioMenor(rs.getDouble("precioMenor"));
                prod.setPrecioMayor(rs.getDouble("precioMayor"));
                prod.setStockActual(rs.getInt("stockactual"));
                prod.setId_rubro(rubro);
                prod.setFechaVencimiento(rs.getString("fechavencimiento"));
                lista.add(prod);
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public ArrayList<Producto> ListaProductoFecha() {
        ArrayList<Producto> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rubro rubro;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, DESCRIPCION, "
                    + "FECHAVENCIMIENTO, ALERTAVENCIMIENTO "
                    + "FROM PRODUCTO  WHERE ESTADO = 0 AND ALERTAVENCIMIENTO <> NULL OR ALERTAVENCIMIENTO <> 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Producto prod = new Producto();

                prod.setId_producto(rs.getLong("id_producto"));
                prod.setDescripcion(rs.getString("DESCRIPCION"));
                prod.setFechaVencimiento(rs.getString("fechavencimiento"));
                prod.setAlertaVencimiento(rs.getInt("ALERTAVENCIMIENTO"));
                lista.add(prod);
            }
            return lista;

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public String totalProducto() {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT COUNT(*) AS total FROM producto WHERE estado <> 1;");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                return rs.getString("total");
            }

        } catch (SQLException e) {
            return null;
        } finally {
            conn.desconectar();
        }
        return null;
    }

    public Producto buscarProveedorStock(String buscar, boolean valor) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String where = valor ? "CODIGO = ?;" : "DESCRIPCION = ?;";
        Producto p;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, STOCKMINIMO, STOCKMAXIMO, STOCKACTUAL, ESTADO FROM PRODUCTO WHERE " + where);
            pstmt.setString(1, buscar);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                p = new Producto();
                p.setStockActual(rs.getInt("STOCKACTUAL"));
                p.setStockMinimo(rs.getInt("STOCKMINIMO"));
                p.setStockMaximo(rs.getInt("STOCKMAXIMO"));
                p.setEstado(rs.getInt("ESTADO"));
                p.setId_producto(rs.getLong("ID_PRODUCTO"));
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return null;
    }

    public Producto buscarProductoCodigo(String buscar) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String where = "CODIGO = ?;";
        Producto p;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PRODUCTO, "
                    + "DESCRIPCION, "
                    + "PRECIOMENOR, "
                    + "PRECIOMAYOR, "
                    + "STOCKACTUAL, "
                    + "ESTADO, "
                    + "IVA "
                    + "FROM PRODUCTO WHERE " + where);
            pstmt.setString(1, buscar);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                p = new Producto();
                p.setStockActual(rs.getInt("STOCKACTUAL"));
                p.setPrecioMenor(rs.getDouble("PRECIOMENOR"));
                p.setPrecioMayor(rs.getDouble("PRECIOMAYOR"));
                p.setDescripcion(rs.getString("DESCRIPCION"));
                p.setEstado(rs.getInt("ESTADO"));
                p.setIva(rs.getDouble("IVA"));
                p.setId_producto(rs.getLong("ID_PRODUCTO"));
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return null;
    }

    //metodo para modificar el precio del producto masivo
    public boolean modificarPrecioMasivo(Producto producto, Rubro rubro) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE PRODUCTO SET PRECIOMENOR = ? WHERE ID_PRODUCTO = ? and ID_RUBRO = ?");
            pstmt.setDouble(1, producto.getPrecioMenor());
            pstmt.setLong(2, producto.getId_producto());
            pstmt.setLong(3, rubro.getId_rubro());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

    //Añadido por Kevin
    public boolean modificarPrecioMasivoMayor(Producto producto, Rubro rubro) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE PRODUCTO SET PRECIOMAYOR = ? WHERE ID_PRODUCTO = ? and ID_RUBRO = ?");
            pstmt.setDouble(1, producto.getPrecioMayor());
            pstmt.setLong(2, producto.getId_producto());
            pstmt.setLong(3, rubro.getId_rubro());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

    //metodo para modificar el stock actual
    public boolean modificarStock(Producto producto) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE PRODUCTO SET "
                    + "STOCKACTUAL = ? "
                    + "WHERE ID_PRODUCTO = ?");
            pstmt.setDouble(1, producto.getStockActual());
            pstmt.setLong(2, producto.getId_producto());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //Buscar Stock Actuak
    public int buscarProductoStock(Long buscar) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT STOCKACTUAL "
                    + "FROM PRODUCTO WHERE ID_PRODUCTO = ?");
            pstmt.setLong(1, buscar);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                return rs.getInt("STOCKACTUAL");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return 0;
    }
}
