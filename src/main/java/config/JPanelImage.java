package config;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Blob;
import java.sql.SQLException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class JPanelImage extends JPanel {

    private int x, y;
    private File fileImg;
    private BufferedImage image;
    private Image img;

    public JPanelImage(JPanel panel, File file) {
        this.fileImg = file;
        img = new ImageIcon(fileImg.getAbsolutePath()).getImage();
        this.x = panel.getWidth();
        this.y = panel.getHeight();
        this.setSize(x, y);
    }

    public JPanelImage(JPanel panel, Blob imageBlob) {
        try {
            byte[] imageBytes = imageBlob.getBytes(1, (int) imageBlob.length());
            ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
            this.image = ImageIO.read(bis);
            this.x = panel.getWidth();
            this.y = panel.getHeight();
            this.setSize(x, y);
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paintComponent(g);
        if (img != null) {
            g.drawImage(img, 2, 2, x - 4, y - 4, null);
        } else {
            g.drawImage(image, 2, 2, x - 4, y - 4, null);
        }
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        setBackground(new Color(0, 0, 0, 0));
        setOpaque(false);
        updateUI();

    }
}
