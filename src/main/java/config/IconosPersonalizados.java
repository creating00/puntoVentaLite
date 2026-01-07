/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.awt.Image;
import java.io.InputStream;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 *
 * @author Kevin
 */
public class IconosPersonalizados {

    InputStream stream = getClass().getResourceAsStream("/icono/success.png");

    //private ImageIcon iconoComprimido = new ImageIcon("icono/success.png");
    private ImageIcon iconoComprimido = new ImageIcon(getClass().getResource("/icono/success.png"));
    private Image imagenRedimensionada = iconoComprimido.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
    private Icon iconoRedimensionado = new ImageIcon(imagenRedimensionada);

    /*public IconosPersonalizados() {
        try {
            iconoComprimido = new ImageIcon(ImageIO.read(stream));
        } catch (IOException ex) {
            Logger.getLogger(IconosPersonalizados.class.getName()).log(Level.SEVERE, null, ex);
        }
    }*/

    public Icon getIconoRedimensionado() {
        return iconoRedimensionado;
    }
}
