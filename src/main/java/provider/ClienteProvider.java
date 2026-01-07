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
import model.Cliente;

/**
 *
 * @author jonat
 */
public class ClienteProvider {

    ConexionSqllite conn;

    public ClienteProvider() {
        conn = new ConexionSqllite();
    }

    public void agregarCliente(Cliente cliente) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO cliente VALUES(null,?,?,?,?,?)");
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getTelefono());
            pstmt.setString(3, cliente.getEmail());
            pstmt.setString(4, cliente.getDni());
            pstmt.setInt(5, cliente.getEstado());
            pstmt.executeUpdate();
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Cliente> ListaCliente() {
        ArrayList<Cliente> lista = new ArrayList<Cliente>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CLIENTE, DNI, NOMBRE,TELEFONO, EMAIL FROM CLIENTE WHERE ESTADO = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente();
                cliente.setIdCliente(rs.getLong("id_cliente"));
                cliente.setDni(rs.getString("dni"));
                cliente.setNombre(rs.getString("nombre"));
                cliente.setTelefono(rs.getString("telefono"));
                cliente.setEmail(rs.getString("email"));
                lista.add(cliente);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public boolean modificarCliente(Cliente cliente) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE CLIENTE SET DNI = ?, NOMBRE = ?, TELEFONO = ?, EMAIL = ? WHERE ID_CLIENTE = ?");
            pstmt.setString(1, cliente.getDni());
            pstmt.setString(2, cliente.getNombre());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getEmail());
            pstmt.setLong(5, cliente.getIdCliente());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

    public boolean eliminarCliente(Long id) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE CLIENTE SET ESTADO = 1 WHERE ID_CLIENTE = ?");
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public long buscarClienteExistente(Cliente cliente) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CLIENTE FROM CLIENTE WHERE DNI = ?");
            pstmt.setString(1, cliente.getDni());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("id_cliente");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }

    public Cliente buscarClienteExistente(Long id) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        Cliente cliente = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CLIENTE, DNI, NOMBRE,TELEFONO, EMAIL FROM CLIENTE WHERE ID_CLIENTE = ?");

            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                cliente = new Cliente();
                cliente.setIdCliente(rs.getLong("ID_CLIENTE"));
                cliente.setDni(rs.getString("DNI"));
                cliente.setNombre(rs.getString("NOMBRE"));
                cliente.setTelefono(rs.getString("TELEFONO"));
                cliente.setEmail(rs.getString("EMAIL"));
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return cliente;
    }

}
