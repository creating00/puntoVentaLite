/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import model.Caja;
import model.CarritoVenta;
import model.Configuracion;
import model.DatosFactura;
import model.Producto;
import model.Venta;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import provider.CajaProvider;
import provider.ProductoProvider;
import provider.VentaProvider;

/**
 *
 * @author acer
 */
public class JasperReportPDF {

    public void print() {
        ArrayList<Producto> productos = new ProductoProvider().ListaProductoJasper();
        try {
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("total", new ProductoProvider().totalProducto());
            JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/prodReport.jrxml"));

            //JasperReport jasperReport = (JasperReport) JRLoader.loadObject(getClass().getResource("/report/ProductoReport.jasper"));
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, new JRBeanCollectionDataSource(productos));
            //JasperViewer jasperViewer = new JasperViewer(print, false);
            //jasperViewer.setTitle("Reporte de Producto");
            //jasperViewer.setVisible(true);
            guardar(print);
        } catch (JRException ex) {
            Logger.getLogger(JasperReportPDF.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void printVenta(Venta venta,String nroFactura,Configuracion conf) {

        // 🔹 Buscar carrito por nro de factura
        ArrayList<CarritoVenta> listaC =
                new VentaProvider().ListaCarritoVentaFactura(nroFactura);

        // 🔹 Reusar el método existente
        printVenta(venta, listaC, conf);
    }


    public void printVenta(Venta venta, ArrayList<CarritoVenta> listaC, Configuracion conf) {

        //Configuracion conf = new ConfiguracionProvider().Config();
        //ArrayList<CarritoVenta> listaC = new VentaProvider().ListaCarritoVentaFactura(venta.getNroFactura());
        try {
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("subtotalVenta", "$" + venta.getSubTotal());
            parametros.put("descuentoVenta", venta.getDescuento() + "%");
            parametros.put("recargoVenta", venta.getRecargo() + "%");
            parametros.put("total", "$" + venta.getTotal());
            parametros.put("cantidadProducto", listaC.size());
            parametros.put("detalle", venta.getObservacion());
            parametros.put("empleado", venta.getId_empleado().getNombre());
            parametros.put("importeEfectivo", "$" + venta.getImporte());
            parametros.put("importeCredito", "$" + venta.getImporteCredito());
            parametros.put("importeDebito", "$" + venta.getImporteDebito());
            parametros.put("nombreCliente", venta.getId_cliente().getNombre());
            parametros.put("dni", venta.getId_cliente().getDni());
            parametros.put("telefono", venta.getId_cliente().getTelefono());
            parametros.put("direccion", venta.getId_cliente().getEmail());
            parametros.put("nroFactura", venta.getNroFactura());
            parametros.put("fechaFactura", venta.getFecha());
            parametros.put("caja", venta.getId_caja().getDescripcion());
            parametros.put("nombreNegocio", conf.getNombreNegocio());
            parametros.put("cuit", conf.getCuit());
            parametros.put("telefonoNegocio", conf.getTelefono());
            parametros.put("direccionNegocio", conf.getDireccion());

            JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/ticketComun.jrxml"));
            //JasperReport jasperReport = (JasperReport) JRLoader.loadObject(getClass().getResource("/report/ticket.jasper"));
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, new JRBeanCollectionDataSource(listaC));
            JasperPrintManager.printReport(print, false);
            
            JasperViewer jasperViewer = new JasperViewer(print, false);
            jasperViewer.setTitle("Ticket de Venta");
            jasperViewer.setVisible(true);
            //guardar(print);
        } catch (JRException ex) {
            Logger.getLogger(JasperReportPDF.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private boolean validarExtension(String ruta) {
        int indicePunto = ruta.lastIndexOf(".");
        if (indicePunto > 0) {
            return true;
        } else {
            return false;
        }
    }

    private void guardar(JasperPrint jp) {
        JFileChooser fileChooser = new JFileChooser();
        int resultado = fileChooser.showSaveDialog(null);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            String rutaArchivo = fileChooser.getSelectedFile().getAbsolutePath();
            if (!validarExtension(rutaArchivo)) {
                rutaArchivo = rutaArchivo + ".pdf";
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(rutaArchivo)) {
                JasperExportManager.exportReportToPdfFile(jp, rutaArchivo);
                fileOutputStream.close();
                JOptionPane.showMessageDialog(null, "Guardado Correctamente", "Archivo Guardado", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
            } catch (IOException | JRException ex) {
                Logger.getLogger(JasperReportPDF.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public void printVenta(Venta venta, DatosFactura datosFactura, Configuracion conf, ArrayList<CarritoVenta> listaC) {

        try {
            //Configuracion conf = new ConfiguracionProvider().Config();
            //ArrayList<CarritoVenta> listaC = new VentaProvider().ListaCarritoVentaFactura(venta.getNroFactura());
            Map<String, Object> parametros = new HashMap<>();

            parametros.put("cae", datosFactura.getCae());
            parametros.put("fhCae", datosFactura.getFhCae());
            parametros.put("qrcode", generarQR(datosFactura.getUrl() + datosFactura.getBase64()));

            parametros.put("subtotalVenta", "$" + venta.getSubTotal());
            parametros.put("descuentoVenta", venta.getDescuento() + "%");
            parametros.put("recargoVenta", venta.getRecargo() + "%");
            parametros.put("total", "$" + venta.getTotal());
            parametros.put("cantidadProducto", listaC.size());
            parametros.put("detalle", venta.getObservacion());
            parametros.put("empleado", venta.getId_empleado().getNombre());
            parametros.put("importeEfectivo", "$" + venta.getImporte());
            parametros.put("importeCredito", "$" + venta.getImporteCredito());
            parametros.put("importeDebito", "$" + venta.getImporteDebito());
            parametros.put("nombreCliente", venta.getId_cliente().getNombre());
            parametros.put("dni", venta.getId_cliente().getDni());
            parametros.put("telefono", venta.getId_cliente().getTelefono());
            parametros.put("direccion", venta.getId_cliente().getEmail());
            parametros.put("nroFactura", venta.getNroFactura());
            parametros.put("fechaFactura", venta.getFecha());
            parametros.put("caja", venta.getId_caja().getDescripcion());
            parametros.put("nombreNegocio", conf.getNombreNegocio());
            parametros.put("cuit", conf.getCuit());
            parametros.put("telefonoNegocio", conf.getTelefono());
            parametros.put("direccionNegocio", conf.getDireccion());
            parametros.put("ptoventa", numeeroFormateado(conf.getPtoVenta()));
            parametros.put("afipcomprobante", datosFactura.getVoucher());

            //JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/ticket_v2.jrxml"));
            JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/factura_b.jrxml"));
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, new JRBeanCollectionDataSource(listaC));
            JasperViewer jasperViewer = new JasperViewer(print, false);
            jasperViewer.setTitle("FACTURA B");
            jasperViewer.setVisible(true);
            //guardar(print);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printVentaA(Venta venta, DatosFactura datosFactura, Configuracion conf, ArrayList<CarritoVenta> listaC, double sumaIva) {

        try {
            //Configuracion conf = new ConfiguracionProvider().Config();
            //ArrayList<CarritoVenta> listaC = new VentaProvider().ListaCarritoVentaFactura(venta.getNroFactura());
            Map<String, Object> parametros = new HashMap<>();

            parametros.put("cae", datosFactura.getCae());
            parametros.put("fhCae", datosFactura.getFhCae());
            parametros.put("qrcode", generarQR(datosFactura.getUrl() + datosFactura.getBase64()));

            parametros.put("subtotalVenta", "$" + venta.getSubTotal());
            parametros.put("descuentoVenta", venta.getDescuento() + "%");
            parametros.put("recargoVenta", venta.getRecargo() + "%");
            parametros.put("total", "$" + venta.getTotal());
            parametros.put("cantidadProducto", listaC.size());
            parametros.put("detalle", venta.getObservacion());
            parametros.put("empleado", venta.getId_empleado().getNombre());
            parametros.put("importeEfectivo", "$" + venta.getImporte());
            parametros.put("importeCredito", "$" + venta.getImporteCredito());
            parametros.put("importeDebito", "$" + venta.getImporteDebito());
            parametros.put("nombreCliente", venta.getId_cliente().getNombre());
            parametros.put("dni", venta.getId_cliente().getDni());
            parametros.put("telefono", venta.getId_cliente().getTelefono());
            parametros.put("direccion", venta.getId_cliente().getEmail());
            parametros.put("nroFactura", venta.getNroFactura());
            parametros.put("fechaFactura", venta.getFecha());
            parametros.put("caja", venta.getId_caja().getDescripcion());
            parametros.put("nombreNegocio", conf.getNombreNegocio());
            parametros.put("cuit", conf.getCuit());
            parametros.put("telefonoNegocio", conf.getTelefono());
            parametros.put("direccionNegocio", conf.getDireccion());
            parametros.put("ptoventa", numeeroFormateado(conf.getPtoVenta()));
            parametros.put("afipcomprobante", datosFactura.getVoucher());
            parametros.put("ivaSuma", sumaIva);

            //JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/ticket_v2.jrxml"));
            JasperReport jasperReport = JasperCompileManager.compileReport(getClass().getResourceAsStream("/report/factura_a.jrxml"));
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, new JRBeanCollectionDataSource(listaC));
            JasperViewer jasperViewer = new JasperViewer(print, false);
            jasperViewer.setTitle("FACTURA A");
            jasperViewer.setVisible(true);
            //guardar(print);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    private InputStream generarQR(String data) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.MARGIN, 0);
            BitMatrix matrix = new MultiFormatWriter().encode(data, BarcodeFormat.QR_CODE, 200, 200, hints);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return new ByteArrayInputStream(baos.toByteArray());
        } catch (WriterException | IOException ex) {
            ex.printStackTrace();
        }

        return null;
    }

    private String numeeroFormateado(String ptoVenta) {

        int numero = Integer.parseInt(ptoVenta); // Convierte la cadena a un entero

        // Formatea el número con ceros por delante (4 dígitos)
        String numeroFormateado = String.format("%04d", numero);
        return numeroFormateado;
    }

    private void viewer(JasperPrint print, String title) {
        JasperViewer jasperViewer = new JasperViewer(print, false);
        jasperViewer.setTitle(title);
        jasperViewer.setVisible(true);
    }

    public void printCajaCerrada(Long id) {
        ArrayList<Caja> cajas = new ArrayList<>();
        cajas = new CajaProvider().mostrarCajasCerradasID(id);
        try {
            double ti = 0.0, ie = 0.0, ide = 0.0, ic = 0.0;
            ie = cajas.get(0).getImporte();
            ide = cajas.get(0).getDebito();
            ic = cajas.get(0).getCredito();
            ti = ie + ide + ic;

            double tg = 0.0, ge = 0.0, gd = 0.0, gc = 0.0;
            ge = cajas.get(0).getSalidaefectivo();
            gd = cajas.get(0).getSalidaDebito();
            gc = cajas.get(0).getSalidaCredito();
            tg = ge + gd + gc;

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("total", ti);
            parametros.put("totalGasto", tg);
            /*parametros.put("descripcion", caja.getDescripcion());
            parametros.put("fechacerrada", caja.getFechacerrada());
            parametros.put("debito", caja.getDebito());
            parametros.put("credito", caja.getCredito());
            double totalIn = caja.getCredito() + caja.getDebito() + caja.getImporte();
            parametros.put("totalIngreso", totalIn);
            parametros.put("salidaefectivo", caja.getSalidaefectivo());
            parametros.put("salidaDebito", caja.getSalidaDebito());
            parametros.put("salidaCredito", caja.getSalidaCredito());
            parametros.put("importe", caja.getImporte());
            double totalgasto = caja.getSalidaCredito() + caja.getSalidaDebito() + caja.getSalidaefectivo();
            parametros.put("totalgasto", totalgasto);*/

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(getClass().getResource("/report/cajaTest.jasper"));
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, new JRBeanCollectionDataSource(cajas));
            viewer(print, "Informe Caja Cerrada");
            //guardar(print);
        } catch (JRException ex) {
            Logger.getLogger(JasperReportPDF.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
