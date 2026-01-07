package config;

import com.toedter.calendar.JDateChooser;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Blob;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.sql.rowset.serial.SerialBlob;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.UIManager;

/**
 *
 * @author Kevin
 */
public class CommonMethods {

    public static double obtenerIva(double precioProducto, double porcentajeIva) {
        double iva = precioProducto * porcentajeIva / 100;
        return redondear(iva, 2);
    }

    public static double obtenerPorcentaje(double precio, double porcentaje) {
        double iva = precio * porcentaje / 100;
        return redondear(iva, 2);
    }

    public static double redondear(double valor, int decimales) {
        BigDecimal bd = new BigDecimal(valor);
        bd = bd.setScale(decimales, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    //Metodo para Convetir Blob a Byte[]
    public static byte[] convertBlobToBytes(Blob blob) throws SQLException {
        int blobLength = (int) blob.length();
        byte[] bytes = blob.getBytes(1, blobLength);
        blob.free(); // Libera el Blob una vez que los datos han sido leídos
        return bytes;
    }
    //Metodo para convertir bytes en blob

    public static Blob convertBytesToBlob(byte[] bytes) throws SQLException {
        Blob blob = new SerialBlob(bytes);
        return blob;
    }

    //Metodo para convertir bytes en blob Alternativo
    //Obtener fecha para JDateChooser
    public static Date obtenerFechaJDC(String fecha) {
        Date fechaDate = null;
        try {
            if (fecha == null) {
                fechaDate = new Date();
            } else {
                fechaDate = new SimpleDateFormat("yyyy-MM-dd").parse(fecha);
            }
        } catch (ParseException ex) {
            Logger.getLogger(CommonMethods.class.getName()).log(Level.SEVERE, null, ex);
        }
        return fechaDate;
    }

    //Convetir Double a String
    public static String convertDoubleToString(double value) {
        BigDecimal bigDecimal = new BigDecimal(value);
        return bigDecimal.stripTrailingZeros().toPlainString();
    }

    //Obtener String de un JDateChooser
    public static String obtenerTexto(JDateChooser dateChooser) {
        return ((JTextField) dateChooser.getDateEditor().getUiComponent()).getText();
    }

    //Crear imgen para base de datos
    public static Blob imagenByte(File fileImg) {

        try {
            BufferedImage bufferedImage = ImageIO.read(fileImg);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (isPng(fileImg)) {
                ImageIO.write(bufferedImage, "png", baos);
            } else {
                ImageIO.write(bufferedImage, "jpg", baos);
            }
            byte[] icono = baos.toByteArray();
            return new SerialBlob(icono);
        } catch (IOException | SQLException e) {

            return null;
        }
    }

    private static boolean isPng(File file) {
        return file.getName().toLowerCase().endsWith(".png");
    }

    public static String convertBlobToBase64String(Blob blob) throws SQLException {
        // Reutiliza el primer método para obtener los bytes del Blob
        byte[] blobBytes = convertBlobToBytes(blob);

        // Convierte los bytes a Base64
        return Base64.getEncoder().encodeToString(blobBytes);
    }

    //Mensaje de Alerta
    public static void mostrarAlertaConNombre(String... mensaje) {
        // Configurar el estilo de fuente para el nombre en negrita
        Font fontNegrita = new Font("Arial", Font.PLAIN, 14);

        // Crear el JOptionPane con el icono de alerta
        UIManager.put("OptionPane.messageFont", fontNegrita);
        JOptionPane.showMessageDialog(null, mensaje, "Alerta", JOptionPane.WARNING_MESSAGE);
    }

    public static String convetirNegrita(String texto) {
        return "<html><b>" + texto + "</b></html>";
    }

    //Convetir fecha a Entero
    public static int parsearFechaInt(String fecha) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date date = inputFormat.parse(fecha);

            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd");
            String formattedDate = outputFormat.format(date);

            return Integer.parseInt(formattedDate);
        } catch (NumberFormatException | ParseException e) {
            e.printStackTrace();
            return -1; // Manejo de errores: devuelve un valor negativo si hay un problema
        }
    }
}
