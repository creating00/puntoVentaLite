/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Objects;

/**
 *
 * @author jonat
 */
public class Usuario {
    private String usuario;
    private String password;
    private String email;
    private String telefono;
    private int estado;
    private Long id_document;
    private String ruta;
    public Usuario() {

    }

    public Usuario(String usuario, String password, String email, String telefono, int estado, Long id_document, String ruta) {
        this.usuario = usuario;
        this.password = password;
        this.email = email;
        this.telefono = telefono;
        this.estado = estado;
        this.id_document = id_document;
        this.ruta = ruta;
    }
    
    
    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
 
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public Long getId_document() {
        return id_document;
    }

    public void setId_document(Long id_document) {
        this.id_document = id_document;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }
    
    
    
    @Override
    public String toString() {
        return "Usuario{" + "usuario=" + usuario + ", password=" + password + ", email=" + email + ", telefono=" + telefono + ", estado=" + estado + "id_document=" +id_document+ "ruta=" +ruta+ '}';
    }
    
  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof Usuario)) {
      return false;
    }
    Usuario user = (Usuario) obj;
    return Objects.equals(usuario, user.usuario)
        && Objects.equals(password, user.usuario)
        && Objects.equals(email, user.email)
        && Objects.equals(telefono, user.telefono)
        && Objects.equals(estado, user.estado)
        && Objects.equals(estado, user.id_document)
        && Objects.equals(ruta, user.ruta);
  }

}
