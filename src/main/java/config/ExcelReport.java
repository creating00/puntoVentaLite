package config;

import java.awt.Image;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import model.Producto;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import provider.ProductoProvider;

/**
 *
 * @author Kevin
 */
public class ExcelReport {

    int opcion, filaDatos = 5;
    String[] titulos;
    String titulo, hoja;
    ArrayList<Producto> excelProductos;

    ImageIcon iconoComprimido = new ImageIcon("icono/success.png");
    Image imagenRedimensionada = iconoComprimido.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
    Icon iconoRedimensionado = new ImageIcon(imagenRedimensionada);

    private void setBorder(CellStyle cell, HorizontalAlignment h, VerticalAlignment v) {
        cell.setAlignment(h);
        cell.setVerticalAlignment(v);
        cell.setBorderBottom(BorderStyle.THIN);
        cell.setBorderLeft(BorderStyle.THIN);
        cell.setBorderRight(BorderStyle.THIN);
        cell.setBorderTop(BorderStyle.THIN);
    }

    private void setFont(Font font, String fontName, boolean bold, short high, short color) {
        font.setFontName(fontName);
        font.setBold(bold);
        font.setFontHeightInPoints(high);
        font.setColor(color);
    }

    public void setDatos(ArrayList<Producto> lista, int opcion) {

        switch (opcion) {
            case 0 -> {
                excelProductos = lista;
                titulos = new String[]{"ID", "DESCRIPCION", "FECHA DE VENCIMIENTO", "DIAS ANTES"};
                titulo = "Reporte Productos por Vencer";
                hoja = "Lista de Productos";
                this.opcion = opcion;
            }
            case 1 -> {
                excelProductos = lista;
                titulos = new String[]{"ID", "DESCRIPCION", "IVA", "TIPO PRECIO", "PRECIO MENOR", "PRECIO MAYOR", "STOCK", "RUBRO", "FECHA DE VENCIMIENTO"};
                titulo = "Productos";
                hoja = "Lista de Productos";
                this.opcion = opcion;
            }
            case 2 -> {
                excelProductos = lista;
                titulos = new String[]{"ID", "DESCRIPCION", "IVA", "TIPO PRECIO", "PRECIO MENOR", "PRECIO MAYOR", "STOCK", "RUBRO", "FECHA DE VENCIMIENTO"};
                titulo = "Productos por Rubro";
                hoja = "Lista de Productos";
                this.opcion = 1;
            }
        }
    }

    private void escribirDatos(Sheet sheet, int filaD, CellStyle estilo) {
        switch (opcion) {
            case 0 -> {
                for (Producto producto : excelProductos) {
                    Row fila = sheet.createRow(filaD);

                    fila.createCell(1).setCellValue(producto.getId_producto());
                    fila.createCell(2).setCellValue(producto.getDescripcion());
                    fila.createCell(3).setCellValue(producto.getFechaVencimiento());
                    fila.createCell(4).setCellValue(producto.getAlertaVencimiento());
                    for (int i = 0; i < 4; i++) {
                        fila.getCell(i + 1).setCellStyle(estilo);
                        sheet.autoSizeColumn(i);
                    }
                    filaD++;
                }
            }
            case 1 -> {
                for (Producto producto : excelProductos) {
                    Row fila = sheet.createRow(filaD);

                    fila.createCell(1).setCellValue(producto.getId_producto());
                    fila.createCell(2).setCellValue(producto.getDescripcion());
                    fila.createCell(3).setCellValue(producto.getIva());
                    fila.createCell(4).setCellValue(producto.getTipoPrecio());
                    fila.createCell(5).setCellValue(producto.getPrecioMenor());
                    fila.createCell(6).setCellValue(producto.getPrecioMayor());
                    fila.createCell(7).setCellValue(producto.getStockActual());
                    fila.createCell(8).setCellValue(producto.getId_rubro().getDescripcion());
                    fila.createCell(9).setCellValue(producto.getFechaVencimiento());
                    for (int i = 0; i < 8; i++) {
                        fila.getCell(i + 1).setCellStyle(estilo);
                        sheet.autoSizeColumn(i);
                    }
                    filaD++;
                }
            }
            default ->
                throw new AssertionError();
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

    public static void excelFechasProximas() {
        Workbook book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Fechas Proximas");
        CellRangeAddress mergedRegion = new CellRangeAddress(1, 2, 1, 6);
        try {
            sheet.addMergedRegion(mergedRegion);
            CellStyle cellStyle = book.createCellStyle();
            cellStyle.setAlignment(HorizontalAlignment.CENTER);
            cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font font = book.createFont();
            font.setFontName("Arial");
            font.setBold(true);
            font.setFontHeightInPoints((short) 14);
            cellStyle.setFont(font);

            Row filaTitulo = sheet.createRow(1);
            Cell celdaTitulo = filaTitulo.createCell(1);

            celdaTitulo.setCellValue("Reporte Producto Fechas Proximas");
            celdaTitulo.setCellStyle(cellStyle);
            // Ajusta automáticamente el ancho de la columna
            //sheet.autoSizeColumn(0);

            String[] cabecera = new String[]{"ID", "DESCRIPCION", "FECHA DE VENCIMIENTO", "DIAS ANTES"};

            CellStyle contenido = book.createCellStyle();
            contenido.setFillBackgroundColor(IndexedColors.ORANGE.getIndex());
            contenido.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            contenido.setBorderBottom(BorderStyle.THIN);
            contenido.setBorderLeft(BorderStyle.THIN);
            contenido.setBorderRight(BorderStyle.THIN);
            contenido.setBorderTop(BorderStyle.THIN);

            Font fontCont = book.createFont();
            fontCont.setFontName("Arial");
            fontCont.setBold(true);
            fontCont.setColor(IndexedColors.WHITE.getIndex());
            font.setFontHeightInPoints((short) 12);
            contenido.setFont(fontCont);

            Row encabezados = sheet.createRow(4);

            for (int i = 0; i < cabecera.length; i++) {
                Cell celdaEnca = encabezados.createCell(i + 1);
                celdaEnca.setCellStyle(contenido);
                celdaEnca.setCellValue(cabecera[i]);

            }

            ProductoProvider pp = new ProductoProvider();
            ArrayList<Producto> productos = pp.ListaProductoFecha();

            int numFilaDatos = 5;

            CellStyle productoStyle = book.createCellStyle();
            productoStyle.setBorderBottom(BorderStyle.THIN);
            productoStyle.setBorderLeft(BorderStyle.THIN);
            productoStyle.setBorderRight(BorderStyle.THIN);
            productoStyle.setBorderTop(BorderStyle.THIN);

            for (Producto producto : productos) {
                Row fila = sheet.createRow(numFilaDatos);

                fila.createCell(1).setCellValue(producto.getId_producto());
                fila.createCell(2).setCellValue(producto.getDescripcion());
                fila.createCell(3).setCellValue(producto.getFechaVencimiento());
                fila.createCell(4).setCellValue(producto.getAlertaVencimiento());
                for (int i = 0; i < 4; i++) {
                    fila.getCell(i + 1).setCellStyle(productoStyle);
                    sheet.autoSizeColumn(i);
                }
                numFilaDatos++;
            }

            JFileChooser fileChooser = new JFileChooser();
            int resultado = fileChooser.showSaveDialog(null);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                String rutaArchivo = fileChooser.getSelectedFile().getAbsolutePath();
                try (FileOutputStream fileOutputStream = new FileOutputStream(rutaArchivo + ".xlsx")) {
                    book.write(fileOutputStream);
                }
            }

        } catch (FileNotFoundException ex) {
            Logger.getLogger(ExcelReport.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ExcelReport.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void excel() {
        Workbook book = new XSSFWorkbook();
        Sheet sheet = book.createSheet(hoja);
        CellRangeAddress mergedRegion = new CellRangeAddress(1, 2, 1, 6);
        try {
            sheet.addMergedRegion(mergedRegion);
            CellStyle cellStyle = book.createCellStyle();
            cellStyle.setAlignment(HorizontalAlignment.CENTER);
            cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font font = book.createFont();
            setFont(font, "Arial", true, (short) 14, IndexedColors.AUTOMATIC.getIndex());
            cellStyle.setFont(font);

            Row filaTitulo = sheet.createRow(1);
            Cell celdaTitulo = filaTitulo.createCell(1);

            celdaTitulo.setCellValue(titulo);
            celdaTitulo.setCellStyle(cellStyle);

            CellStyle contenido = book.createCellStyle();
            contenido.setFillForegroundColor(IndexedColors.ORANGE.getIndex());
            contenido.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorder(contenido, HorizontalAlignment.LEFT, VerticalAlignment.CENTER);

            Font fontCont = book.createFont();
            setFont(fontCont, "Arial", true, (short) 12, IndexedColors.WHITE.getIndex());

            contenido.setFont(fontCont);

            Row encabezados = sheet.createRow(4);

            for (int i = 0; i < titulos.length; i++) {
                Cell celdaEnca = encabezados.createCell(i + 1);
                celdaEnca.setCellStyle(contenido);
                celdaEnca.setCellValue(titulos[i]);
            }

            CellStyle productoStyle = book.createCellStyle();
            setBorder(productoStyle, HorizontalAlignment.LEFT, VerticalAlignment.TOP);
            escribirDatos(sheet, filaDatos, productoStyle);

            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);
            sheet.autoSizeColumn(4);

            //UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            JFileChooser fileChooser = new JFileChooser();
            int resultado = fileChooser.showSaveDialog(null);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                String rutaArchivo = fileChooser.getSelectedFile().getAbsolutePath();
                if (!validarExtension(rutaArchivo)) {
                    rutaArchivo = rutaArchivo + ".xlsx";
                }
                try (FileOutputStream fileOutputStream = new FileOutputStream(rutaArchivo)) {
                    book.write(fileOutputStream);
                    fileOutputStream.close();
                    JOptionPane.showMessageDialog(null, "Guardado Correctamente", "Archivo Guardado", JOptionPane.INFORMATION_MESSAGE, iconoRedimensionado);
                }
            }

        } catch (FileNotFoundException ex) {
            Logger.getLogger(ExcelReport.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ExcelReport.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
