/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import config.ConexionSqllite;
import java.awt.Frame;
import static java.lang.System.Logger.Level.ERROR;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.Empleado;
import model.Usuario;
import model.UsuarioEmpleado;
import vistas.JDialogs.SeleccionarCajaAbierta;
import vistas.MenuFrame;

/**
 *
 * @author jonat
 */
public class UsuarioProvider {
    ConexionSqllite conn;
    public UsuarioProvider() {
        conn = new ConexionSqllite();
    }
    CollectionReference reference;
    static Firestore db;
    Empleado emp;
    private java.awt.Frame parent;
    private boolean isEmpleado = false;

    public int obtenerDatosLogin(String user, String pass, String rool) {
        int b = 0;
        String i = "0";
        // future.get() blocks on response
        try {
            Usuario usuario = null;
            // asynchronously retrieve multiple documents
            CollectionReference docRef = config.Conexion.db.collection("Usuarios");
            ApiFuture<QuerySnapshot> future = docRef.get();
            // future.get() blocks on response
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            for (QueryDocumentSnapshot document : documents) {
                usuario = document.toObject(Usuario.class);
                if (user.equals(usuario.getUsuario()) && pass.equals(usuario.getPassword())) {
                    if (usuario.getEstado() == 3) {
                        JOptionPane.showMessageDialog(null, "Ingreso a la Vercion Demo: " + user);
                        //insertar usuario                     
                        UsuarioEmpleado usuarioEmpleado = new UsuarioEmpleado();
                        UsuarioProvider upv = new UsuarioProvider();
                        usuario.setUsuario("admin");
                        usuario.setPassword("admin");
                        usuario.setId_document(3L);
                        //insertar en usuarioSIstema                     
                        UsuarioSistemaProvider userSisProv = new UsuarioSistemaProvider();
                        Long id_usuario = userSisProv.buscarUsuarioExistente(usuario);
                        if (id_usuario > 0) {
                            System.out.println("Existe");
                            emp.setId_empleado(userSisProv.buscarUsuarioExistenteDocument(id_usuario));
                        } else {
                            userSisProv.agregarUsuario(usuario);
                            emp.setId_empleado(userSisProv.recuperarIdInsert());
                        }
                        inicio();
                        b = 1;
                    }
                    if (usuario.getEstado() == 2) {
                        //cambiar id de estado firebase al estar vencida la lic
                        Long id_usuario = 0L;
                        id_usuario = Long.parseLong(document.getId());
                        UsuarioEmpleado usuarioEmpleado = new UsuarioEmpleado();
                        usuarioEmpleado.setId_usuario(id_usuario);
                        usuarioEmpleado.setEstado(2);
                        UsuarioEmpleadoProvider usuarioEmpleadoProvider = new UsuarioEmpleadoProvider();
                        usuarioEmpleadoProvider.modificarEstado(usuarioEmpleado);
                        JOptionPane.showMessageDialog(null, "Usuario: " + user + " Tiene Licencia Vencidad comuniquese con su proveedor");
                        String url = "https://wa.me/message/LBGL2WHWVVAXF1";
                        Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
                    }
                    if (usuario.getEstado() == 1) {
                        Long id_usuario = 0L;
                        id_usuario = Long.parseLong(document.getId());
                        //insertar en tabla UsuarioEmpleado el id_usuario                     
                        UsuarioEmpleado usuarioEmpleado = new UsuarioEmpleado();
                        usuarioEmpleado.setId_usuario(id_usuario);
                        usuarioEmpleado.setId_empleado(0L);
                        UsuarioEmpleadoProvider usuarioEmpleadoProvider = new UsuarioEmpleadoProvider();                       
                        if (usuarioEmpleadoProvider.buscarIdExistente(usuarioEmpleado) > 0) {
                            System.out.println("existe");
                        } else {
                            usuarioEmpleadoProvider.agregarId_Usuario(usuarioEmpleado);
                        }
                        //insertar en usuarioSIstema
                        usuario.setId_document(id_usuario);
                        UsuarioSistemaProvider userSisProv = new UsuarioSistemaProvider();
                        if (userSisProv.buscarUsuarioExistente(usuario) > 0) {
                            System.out.println("Existe");
                            if (!isEmpleado) {
                                emp.setId_empleado(id_usuario);
                            }
                        } else {
                            userSisProv.agregarUsuario(usuario);
                            emp.setId_empleado(userSisProv.recuperarIdInsert());
                        }
                        System.out.println("id document: " + document.getId());
                        JOptionPane.showMessageDialog(null, "Bienvenido al Sistema " + user);
                        System.out.println(usuario);                     
                        inicio();
                        b = 1;
                    }
                }
            }
            if (b == 0) {

                JOptionPane.showMessageDialog(null, ERROR + " Usuario o Contraseña Incorrecta ");

            }

        } catch (Exception e) {
            System.err.println("Error: " + e);
        }
        return b;
    }
    
    public long buscarUsuarioExistente(Usuario usuario) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("Select id_Usuario from Usuario where user = ? and pass = ?");
            pstmt.setString(1, usuario.getUsuario());
            pstmt.setString(2, usuario.getPassword());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("id_Usuario");
            }           
            inicio();                   
                                                      
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    public void inicio() {
        try {
            parent.setVisible(false);
            /*MenuFrame menuFrame = new MenuFrame();
            menuFrame.setEmp(emp);
            menuFrame.setEmpleadoCajeroTxt(emp.getNombre());
            menuFrame.asignarPermisosPrueba();
            menuFrame.setVisible(true);*/
            SeleccionarCajaAbierta abierta = new SeleccionarCajaAbierta(parent, true);
            abierta.setEmp(emp);
            abierta.setAbierto(true);
            abierta.setVisible(true);
            abierta.repaint();
            parent.dispose();

        } catch (Exception e) {
            System.out.println("error abrir menu " + e);
            e.printStackTrace();
        }
    }

    public void setEmpleado(Empleado emp) {
        this.emp = emp;
    }

    public void setParent(Frame parent) {
        this.parent = parent;
    }

    public void setIsEmpleado(boolean isEmpleado) {
        this.isEmpleado = isEmpleado;
    }
}
