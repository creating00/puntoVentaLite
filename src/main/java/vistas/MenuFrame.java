/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import config.CommonMethods;
import config.ExcelReport;
import config.Github_Upload;
import config.JasperReportPDF;
import config.MenuPermisos;
import config.ValidacionDecimal;
import config.ValidacionEnteros;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JOptionPane;
import static javax.swing.JOptionPane.ERROR_MESSAGE;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import model.Caja;
import model.CarritoVenta;
import model.Cliente;
import model.Empleado;
import model.Producto;
import model.Venta;
import provider.ClienteProvider;
import provider.EmpleadoPermisoProvider;
import provider.ProductoProvider;
import provider.UsuarioEmpleadoProvider;
import provider.UsuarioSistemaProvider;
import provider.VentaProvider;
import vistas.JDialogs.AdminVentaCobradas;
import vistas.JDialogs.AdminVentaPedidos;
import vistas.JDialogs.AdminVentaPendientes;
import vistas.JDialogs.InputFrame;
import vistas.JDialogs.ListProductosPrecio;
import vistas.JDialogs.ListProductosSimplificada;
import vistas.JDialogs.SeleccionarCajaAbierta;
import vistas.JDialogs.SeleccionarCliente;
import vistas.JDialogs.VisualizadorDePrecios;

/**
 *
 * @author jonat
 */ //20403303462
public class MenuFrame extends javax.swing.JFrame {

    VentaProvider ventaProvider = new VentaProvider();
    ArrayList<CarritoVenta> lista;
    private Map<String, JMenu> permisosMap;
    private List<Integer> columnIndicesToHide = Arrays.asList(0, 9);
    private MenuPermisos mp;
    private Empleado emp;
    private Map<String, Long> mapPermisos;
    private DefaultTableModel modelo = new DefaultTableModel();
    private String numeroFormateado;
    private String resultado;
    private String input;
    private Producto prod;
    private Cliente client;
    private Caja caja;
    private boolean cerrar = false;
    private Long IdVenta;
    private String user;

    public MenuFrame() {
        initComponents();
        permisosMap = new HashMap<>();
        mp = new MenuPermisos();
        emp = new Empleado();
        emp.setId_empleado(1L);//Solo hasta que se valide el User
        mapearPermisos();
        //cargarMapPermisos();
        //validarItem();
        //config.Conexion.conectarFirebase();
        setSize(1200, 820);
        setLocationRelativeTo(null);
        tableColumnas();

        menorChb.setSelected(true);
        cantidadTxt.setValue(1);
        generarNumeroFac();
        codigoBarraTxt.requestFocus();
        listaCarrito();
        fechaChoD.setDate(new Date());
        tableVenta.setDefaultEditor(Object.class, null);
        clienteDefault();
        ((AbstractDocument) codigoBarraTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) descuentoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        //cajaDialog();
        accionF12();
        accionF9();
        cerrar();
        //jInternalVenta.requestFocus();
    }

    MenuFrame(Empleado empleado) {
    }

    public void setCerrar(boolean cerrar) {
        this.cerrar = cerrar;
    }

    public void setCaja(Caja caja) {
        this.caja = caja;
    }

    public void setUser(String user) {
        this.user = user;
    }

    private void accionF12() {
        Action f12Action = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cobrar();
            }
        };
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("F12"), "f12Action");
        getRootPane().getActionMap().put("f12Action", f12Action);
    }

    private void accionF9() {
        Action f9Action = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //cobrar();
                if (tableVenta.getModel().getRowCount() > 0) {
                    nuevaVenta();
                } else {
                    System.out.println("ERROR");
                }

            }
        };
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("F9"), "f9Action");
        getRootPane().getActionMap().put("f9Action", f9Action);
    }

    public void setIdVenta(Long IdVenta) {
        this.IdVenta = IdVenta;
    }

    public void setCantidadTxt(JSpinner cantidadTxt) {
        this.cantidadTxt = cantidadTxt;
    }

    public void cliente(Long id) {
        //Long id = 1L;
        client = new ClienteProvider().buscarClienteExistente(id);
        clienteNombreTxt.setText(client.getNombre());
        clienteDniTxt.setText(client.getDni());
        clienteDirTxt.setText(client.getEmail());
        clienteTelTxt.setText(client.getTelefono());
    }

    private void clienteDefault() {
        Long id = 1L;
        client = new ClienteProvider().buscarClienteExistente(id);
        clienteNombreTxt.setText(client.getNombre());
        clienteDniTxt.setText(client.getDni());
        clienteDirTxt.setText(client.getEmail());
        clienteTelTxt.setText(client.getTelefono());
    }

    public void generarNumeroFac() {
        numeroFormateado = String.format("%08d", asignarCodigoVenta());
        resultado = "A" + numeroFormateado;
        nroComprobante.setText(resultado);
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    private void sumar() {
        double sumaTotal = 0.0;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            double precio = Double.parseDouble(modelo.getValueAt(i, 7).toString());
            sumaTotal += precio;
        }

        if (modelo.getRowCount() > 0) {
            double roundedNum = Math.round(sumaTotal * 10.0) / 10.0;
            subTotalTxt.setText(String.valueOf(roundedNum));
            sumarTotal();
        }
    }

    private void sumarTotal() {
        double subTotal = Double.parseDouble(subTotalTxt.getText());
        double descuento = Double.parseDouble(descuentoTxt.getText());
        descuento = (subTotal * ((descuento / 100)));

        double res = subTotal - descuento;
        double TotalFinal = Math.round(res * 100.0) / 100.0;

        if (modelo.getRowCount() > 0) {
            totalTxt.setText(String.valueOf(TotalFinal));
        }
        //Prueba
    }

    public void asignarPermisosPrueba() {
        String nombreCompleto = emp.getNombre();
        int indiceGuion = nombreCompleto.indexOf(" - ");
        String rol = nombreCompleto.substring(indiceGuion + 3); // Esto contendrá "Administrador"
        if (!rol.equalsIgnoreCase("Administrador")) {
            cargarMapPermisos();
            validarItem();
        } else {
            Long id = emp.getId_empleado() * -1;
            emp.setId_empleado(id);
        }
    }

    private void validarItem() {

        for (String clave : permisosMap.keySet()) {
            if (mapPermisos.containsKey(clave)) {
                permisosMap.get(clave).setEnabled(true);
            } else {
                permisosMap.get(clave).setEnabled(false);
            }
        }
    }

    private Long asignarCodigoVenta() {
        try {
            return (new VentaProvider().obtenerUltimoCodigo() + 1);
        } catch (Exception ex) {
            Logger.getLogger(MenuFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        return 0L;
    }

    public void cargarMapPermisos() {
        mapPermisos = new EmpleadoPermisoProvider().ListaPermisoCH(emp.getId_empleado());
    }

    private void mapearPermisos() {
        permisosMap.put(mp.getAdminCliente(), clienteMenu);
        permisosMap.put(mp.getAdminEmpleado(), empleadoMenu);
        permisosMap.put(mp.getAdminProducto(), productoMenu);
        permisosMap.put(mp.getAdminProveedor(), proveedorMenu);
        permisosMap.put(mp.getAdminVenta(), ventaMenu);
        permisosMap.put(mp.getAdminCompra(), compraMenu);
        permisosMap.put(mp.getAdminInforme(), informeMenu);
        permisosMap.put(mp.getAdminCaja(), cajaMenu);
        permisosMap.put(mp.getAdminConfig(), configMenu);
    }

    public void setEmp(Empleado emp) {
        this.emp = emp;
    }

    private CarritoVenta asignarCarritoVenta(String descripcion,
            double precio,
            String tipoPago, Long idProducto, int cantidad,
            double descuento,
            double recargo,
            double subTotalFinal,
            Long IdCarrito) {
        String fecha = ((JTextField) fechaChoD.getDateEditor().getUiComponent()).getText();
        CarritoVenta carritoVenta = new CarritoVenta();

        carritoVenta.setDescripcion(descripcion);
        carritoVenta.setPrecioVenta(precio);
        carritoVenta.setTipoPago(tipoPago);
        carritoVenta.setId_producto(idProducto);
        carritoVenta.setCantidad(cantidad);
        carritoVenta.setNroFactura(resultado);
        carritoVenta.setFecha(fecha);
        carritoVenta.setDescuento(descuento);
        carritoVenta.setRecargo(recargo);
        carritoVenta.setSubTotal(subTotalFinal);
        carritoVenta.setId_carrito(IdCarrito);

        return carritoVenta;
    }

    public String validarBackup() throws SQLException {
        String nombreCompleto = empleadoCajeroTxt.getText();
        int indiceGuion = nombreCompleto.indexOf(" - ");
        String rol = nombreCompleto.substring(indiceGuion + 3); // Esto contendrá "Administrador"
        String user = "Nulo";
        if (rol.equalsIgnoreCase("Administrador")) {
            user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(emp.getId_empleado() * -1);
        } else {
            Long id = new UsuarioEmpleadoProvider().buscarUsuarioEmpleado(emp.getId_empleado());
            user = new UsuarioSistemaProvider().buscarUsuarioExistenteString(id);
            //new GitUpload().backup(user);
        }
        System.out.println(user + "Validar");
        return user;
    }

    public void ventaRapida(int num) {
        try {
            VentaProvider venta = new VentaProvider();
            Double precio = 0D, subt = 0D, subtotal = 0D, recargo = 0D, Descuento = 0D;
            String descripcion = "";
            CarritoVenta carritoVenta = new CarritoVenta();
            String tipoPago = String.valueOf(cmbTipoPago.getSelectedItem());
            int cantidad = Integer.parseInt("1");
            if (num == 1) {
                descripcion = "LIBRERIA";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 2) {
                descripcion = "COTILLON";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 3) {
                descripcion = "MERCERIA";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 4) {
                descripcion = "JUGUETERIA";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 5) {
                descripcion = "BAZAR";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 6) {
                descripcion = "CALZADO";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 7) {
                descripcion = "PERFUMERIA";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (num == 8) {
                descripcion = "ART VARIOS";
                precio = Double.parseDouble(JOptionPane.showInputDialog(descripcion, "Ingrese el Total"));
                carritoVenta.setDescripcion(descripcion);
                carritoVenta.setPrecioVenta(precio);
                carritoVenta.setTipoPago(tipoPago);
                carritoVenta.setNroFactura(resultado);
            }
            if (precio != 0.0 && !descripcion.isEmpty()) {
                if (tipoPago.equals("CREDITO")) {
                    String m = "Recargo por Creadito ";
                    recargo = Double.parseDouble(JOptionPane.showInputDialog(m + descripcion, "Ingrese el recargo %"));
                    subt = (precio * recargo) / 100;
                    subtotal = subt + precio;
                    carritoVenta.setRecargo(recargo);
                    carritoVenta.setPrecioVenta(precio);
                    carritoVenta.setSubTotal(subtotal);
                    carritoVenta.setDescuento(Descuento);
                    carritoVenta.setNroFactura(resultado);
                } else {
                    carritoVenta.setDescuento(Descuento);
                    carritoVenta.setRecargo(recargo);
                    carritoVenta.setSubTotal(precio);
                }
                carritoVenta.setCantidad(cantidad);
                venta.CarritoVentaRapida(carritoVenta);
                JOptionPane.showMessageDialog(null, "Se agrego al carrito");
                listaCarrito();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void tableColumnas() {
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        modelo.addColumn("ID");
        modelo.addColumn("N°");
        modelo.addColumn("DESCRIPCION");
        modelo.addColumn("CANTIDAD");
        modelo.addColumn("PRECIO VENTA");
        modelo.addColumn("DESCUENTO");
        modelo.addColumn("RECARGO");
        modelo.addColumn("SUBTOTAL");
        modelo.addColumn("TIPO PAGO");
        modelo.addColumn("IdProd");
        tableVenta.setModel(modelo);
        for (int columnIndex : columnIndicesToHide) {
            tableVenta.getColumnModel().getColumn(columnIndex).setMinWidth(0);
            tableVenta.getColumnModel().getColumn(columnIndex).setMaxWidth(0);
        }
        tableVenta.getTableHeader().setReorderingAllowed(false);
    }

    public void listaCarrito() {

        try {
            while (modelo.getRowCount() > 0) {
                modelo.removeRow(0);
            }
            lista = ventaProvider.ListaCarritoVentaFactura(resultado);
            int num = 1;
            for (CarritoVenta carrito : lista) {
                Object ObjVenta[] = new Object[10];
                ObjVenta[0] = carrito.getId_carrito();
                ObjVenta[1] = num++;
                ObjVenta[2] = carrito.getDescripcion();
                ObjVenta[3] = carrito.getCantidad();
                ObjVenta[4] = carrito.getPrecioVenta();
                ObjVenta[5] = carrito.getDescuento();
                ObjVenta[6] = carrito.getRecargo();
                ObjVenta[7] = carrito.getSubTotal();
                ObjVenta[8] = carrito.getTipoPago();
                ObjVenta[9] = carrito.getId_producto();
                modelo.addRow(ObjVenta);
            }
            totalProducto.setText("" + lista.size());
            sumar();
            //btnEditar.setEnabled(false);
            //btnEliminar.setEnabled(false);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void setEmpleadoCajeroTxt(String empleadoCajeroTxt) {
        this.empleadoCajeroTxt.setText(empleadoCajeroTxt);
    }

    public void setInput(String input) {
        this.input = input;
    }

    public void recibirDatosTablaListaProd(Object[] obj) {
        CarritoVenta carritoVenta = new CarritoVenta();
        String tipoPago = String.valueOf(cmbTipoPago.getSelectedItem());
        Double subt = 0D, subtotal = 0D, recargo = 0D, Descuento = 0D;
        String descripcion = obj[1].toString();
        Double precio = Double.valueOf(obj[2].toString());
        Long idProducto = Long.valueOf(obj[0].toString());
        int cantidad = Integer.parseInt(cantidadTxt.getValue().toString());
        subtotal = (precio * cantidad);

        if (precio != 0.0 && !descripcion.isEmpty()) {
            if (tipoPago.equals("CREDITO")) {
                InputFrame inputFrame = new InputFrame(this, true, "Ingrese el Recargo %", 1);
                inputFrame.setMenuFrame(this);
                inputFrame.setLocationRelativeTo(this);
                inputFrame.show();

                recargo = Double.valueOf(input);
                //subt = ((precio* cantidad) * recargo) / 100;
                subtotal = (precio * cantidad) * (1 + (recargo / 100));
            }
        }

        carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, idProducto, cantidad, Descuento, recargo, subtotal, idProducto);
        codigoBarraTxt.setText("");
        new VentaProvider().CarritoVentaRapida(carritoVenta);
        listaCarrito();
    }

    public static double calcularPrecioFinal(double precioBase, double recargo, double descuento) {
        // Aplica el recargo al precio base
        double precioConRecargo = precioBase * (1 + recargo);

        // Aplica el descuento al precio con recargo
        double precioFinal = precioConRecargo * (1 - descuento);

        return precioFinal;
    }

    public void limpiar() {
        menorChb.setSelected(true);
        mayorChb.setSelected(false);
        codigoBarraTxt.setText("");
        client = null;
        prod = null;
        cmbTipoPago.setSelectedIndex(0);
        totalProducto.setText("");
        cantidadTxt.setValue(1);
        obsTxP.setText("");
        subTotalTxt.setText("0");
        descuentoTxt.setText("0");
        totalTxt.setText("0");
        //cajaTxt.setText("");
        //empleadoCajeroTxt.setText(input);
        generarNumeroFac();
        clienteDefault();
        listaCarrito();
    }

    public void setNroComprobante(String nroComprobante) {
        this.nroComprobante.setText(nroComprobante);
    }

    private void cajaDialog() {
        SeleccionarCajaAbierta sca = new SeleccionarCajaAbierta(this, true);
        caja = sca.obtenerValor();
        if (caja != null) {
            cajaTxt.setText(caja.getDescripcion());
        }
    }

    public void cajaLogin() {
        if (caja != null) {
            cajaTxt.setText(caja.getDescripcion());
        }
    }

    private void cobrar() {
        /*if (client.getIdCliente() == 1L && tipoTicketCbm.getSelectedIndex() == 0) {
            String mensaje = "¡Atención!\n";
            mensaje += "Para efecutar facturas de Tipo A debe seleccionar a un cliente Responsable Inscripto: ";
            String mensaje2 = "\n No corresponde a un Responsable Inscripto";
            String nombre = CommonMethods.convetirNegrita(clienteNombreTxt.getText());
            CommonMethods.mostrarAlertaConNombre(mensaje, nombre, mensaje2);
        } else {*/
            CobrarVentaFrame cvf = new CobrarVentaFrame();

            Venta venta = new Venta();

            venta.setObservacion(obsTxP.getText());
            venta.setNroFactura(resultado);
            venta.setId_cliente(client);
            venta.setId_empleado(emp);
            venta.setTipoTicket(tipoTicketCbm.getSelectedItem().toString());
            venta.setEstado(0);
            venta.setId_caja(caja);
            venta.setPendiente(0);
            //venta.setSubTotal(Double.valueOf(totalTxt.getText()));
            venta.setSubTotal(Double.valueOf(subTotalTxt.getText()));
            venta.setId_venta(IdVenta);
            venta.setDescuento(Double.valueOf(descuentoTxt.getText()));

            cvf.setVenta(venta);
            cvf.setParent(this);
            cvf.cargarDatosVenta();
            cvf.setVisible(true);
        //}

        //limpiar();
    }

    private void nuevaVenta() {
        String fecha = ((JTextField) fechaChoD.getDateEditor().getUiComponent()).getText();
        Venta venta = new Venta();
        venta.setFecha(fecha);
        venta.setObservacion(obsTxP.getText());
        venta.setNroFactura(resultado);
        venta.setId_cliente(client);
        venta.setId_empleado(emp);
        venta.setTipoTicket(tipoTicketCbm.getSelectedItem().toString());
        venta.setEstado(0);
        venta.setId_caja(caja);
        venta.setImporte(0.0);
        venta.setImporteCredito(0.0);
        venta.setImporteDebito(0.0);
        venta.setRecargo(0.0);
        venta.setSubTotal(Double.parseDouble(subTotalTxt.getText()));
        venta.setTotal(Double.parseDouble(totalTxt.getText()));
        venta.setPendiente(1);
        new VentaProvider().agregarVenta(venta);
        limpiar();
    }

    public void cerrar() {
        try {
            this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    abrirListaProducto();
                }
            });
        } catch (Exception e) {
        }
    }

    public void abrirListaProducto() {
        caja = null;
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        this.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jInternalVenta = new javax.swing.JInternalFrame();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        codigoBarraTxt = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        mayorChb = new javax.swing.JCheckBox();
        menorChb = new javax.swing.JCheckBox();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableVenta = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        descuentoBtn = new javax.swing.JButton();
        recargoBtn = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        nroComprobante = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tipoTicketCbm = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        fechaChoD = new com.toedter.calendar.JDateChooser();
        jScrollPane3 = new javax.swing.JScrollPane();
        obsTxP = new javax.swing.JTextPane();
        jLabel8 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        totalProducto = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        clienteNombreTxt = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        clienteDniTxt = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        clienteTelTxt = new javax.swing.JTextField();
        clienteDirTxt = new javax.swing.JTextField();
        jButton7 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        subTotalTxt = new javax.swing.JTextField();
        descuentoTxt = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        totalTxt = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jButton9 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        carniceriaBtn = new javax.swing.JButton();
        panaderiaBtn = new javax.swing.JButton();
        fiambreriaBtn = new javax.swing.JButton();
        verduleriaBtn = new javax.swing.JButton();
        sueltosBtn = new javax.swing.JButton();
        variosBtn = new javax.swing.JButton();
        cerialesBtn1 = new javax.swing.JButton();
        variosBtn1 = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        cajaTxt = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        empleadoCajeroTxt = new javax.swing.JTextField();
        jButton14 = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        cmbTipoPago = new javax.swing.JComboBox<>();
        cantidadTxt = new javax.swing.JSpinner();
        nuevaVentaInerFrame = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        clienteMenu = new javax.swing.JMenu();
        nuevoClienteBtn = new javax.swing.JMenuItem();
        listaClienteBtn = new javax.swing.JMenuItem();
        empleadoMenu = new javax.swing.JMenu();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        productoMenu = new javax.swing.JMenu();
        adminProductosBtn = new javax.swing.JMenuItem();
        listaProductoBtn = new javax.swing.JMenuItem();
        adminRubroBtn = new javax.swing.JMenuItem();
        modStockRaBtn = new javax.swing.JMenuItem();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem16 = new javax.swing.JMenuItem();
        proveedorMenu = new javax.swing.JMenu();
        agregarProveedorBtn = new javax.swing.JMenuItem();
        adminProveedorBtn = new javax.swing.JMenuItem();
        ventaMenu = new javax.swing.JMenu();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenuItem17 = new javax.swing.JMenuItem();
        compraMenu = new javax.swing.JMenu();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuItem9 = new javax.swing.JMenuItem();
        informeMenu = new javax.swing.JMenu();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        cajaMenu = new javax.swing.JMenu();
        agregarCaja = new javax.swing.JMenuItem();
        adminCajacer = new javax.swing.JMenuItem();
        adminCajaAb = new javax.swing.JMenuItem();
        jMenuItem14 = new javax.swing.JMenuItem();
        configMenu = new javax.swing.JMenu();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenuItem15 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        setResizable(false);
        addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                formKeyPressed(evt);
            }
        });

        jInternalVenta.setBackground(new java.awt.Color(255, 255, 255));
        jInternalVenta.setClosable(true);
        jInternalVenta.setForeground(new java.awt.Color(255, 255, 255));
        jInternalVenta.setTitle("Nueva Venta");
        jInternalVenta.setVisible(true);
        jInternalVenta.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jInternalVentaMouseClicked(evt);
            }
        });
        jInternalVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jInternalVentaKeyPressed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel1.setText("     Código de Barras");
        jLabel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(51, 204, 255), null));

        codigoBarraTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        codigoBarraTxt.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                codigoBarraTxtFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                codigoBarraTxtFocusLost(evt);
            }
        });
        codigoBarraTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                codigoBarraTxtKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                codigoBarraTxtKeyTyped(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel2.setText("   Cantidad");
        jLabel2.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(51, 204, 255), null));

        mayorChb.setBackground(new java.awt.Color(51, 204, 255));
        mayorChb.setText("Mayorista");
        mayorChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mayorChbActionPerformed(evt);
            }
        });

        menorChb.setBackground(new java.awt.Color(51, 204, 255));
        menorChb.setText("Minorista");
        menorChb.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                menorChbItemStateChanged(evt);
            }
        });
        menorChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menorChbActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(51, 204, 255));
        jButton1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton1.setText("Lista de Productos");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        tableVenta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));
        tableVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tableVenta.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_NEXT_COLUMN);
        tableVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jScrollPane1.setViewportView(tableVenta);

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel3.setText("Total productos");

        descuentoBtn.setBackground(new java.awt.Color(51, 204, 255));
        descuentoBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        descuentoBtn.setText("Descuento");
        descuentoBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                descuentoBtnActionPerformed(evt);
            }
        });

        recargoBtn.setBackground(new java.awt.Color(51, 204, 255));
        recargoBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        recargoBtn.setText("Recargo");
        recargoBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recargoBtnActionPerformed(evt);
            }
        });

        jButton4.setBackground(new java.awt.Color(51, 204, 255));
        jButton4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton4.setText("Cambiar Precio");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setBackground(new java.awt.Color(51, 204, 255));
        jButton5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton5.setText("Quitar de la Lista");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setBackground(new java.awt.Color(51, 204, 255));
        jButton6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton6.setText("Cambiar Cantidad");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel5.setText("Tipo");

        nroComprobante.setEditable(false);
        nroComprobante.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel6.setText("N°Comprobante");

        tipoTicketCbm.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        tipoTicketCbm.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ticket Comun", "Factura A", "Factura B" }));

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel7.setText("Fecha");

        fechaChoD.setBackground(new java.awt.Color(255, 255, 255));
        fechaChoD.setDateFormatString("yyyy-MM-dd");

        jScrollPane3.setViewportView(obsTxP);

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel8.setText("Observacion");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(nroComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(tipoTicketCbm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(fechaChoD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 535, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(nroComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel6)
                        .addComponent(tipoTicketCbm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel7))
                    .addComponent(fechaChoD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 13, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel4.setText("Datos del Comprobante");
        jLabel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        totalProducto.setEditable(false);
        totalProducto.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel9.setText("Datos del Cliente");
        jLabel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel10.setText("Cliente");

        clienteNombreTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel11.setText("CUIL/CUIT");

        clienteDniTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel12.setText("Telefono");

        jLabel13.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel13.setText("Direccion");

        clienteTelTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        clienteDirTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jButton7.setBackground(new java.awt.Color(51, 204, 255));
        jButton7.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton7.setText("Cambiar Cliente");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(clienteDniTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(clienteNombreTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(clienteDirTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(clienteTelTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jButton7)
                .addGap(86, 86, 86))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(jLabel13)
                            .addComponent(clienteDirTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(jLabel10)
                            .addComponent(clienteNombreTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(jLabel11)
                            .addComponent(clienteDniTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jButton7))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(jLabel12)
                            .addComponent(clienteTelTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255))));

        jLabel18.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel18.setText("SubTotal");

        jLabel19.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel19.setText("Descuento");

        subTotalTxt.setEditable(false);
        subTotalTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        subTotalTxt.setText("0");

        descuentoTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        descuentoTxt.setText("0");
        descuentoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                descuentoTxtKeyReleased(evt);
            }
        });

        jLabel21.setBackground(new java.awt.Color(0, 204, 51));
        jLabel21.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel21.setText("Total Venta");
        jLabel21.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        totalTxt.setBackground(new java.awt.Color(0, 204, 51));
        totalTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        totalTxt.setText("0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel21)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(48, 48, 48)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(descuentoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(subTotalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(totalTxt))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(subTotalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(descuentoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(totalTxt, javax.swing.GroupLayout.DEFAULT_SIZE, 46, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jButton9.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton9.setText("NUEVA VENTA F9");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton8.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton8.setText("COBRAR F12");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap(28, Short.MAX_VALUE)
                .addComponent(jButton8)
                .addGap(18, 18, 18)
                .addComponent(jButton9)
                .addGap(18, 18, 18))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9)
                    .addComponent(jButton8))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel14.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel14.setText("Sectores de Venta Rapida");
        jLabel14.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        carniceriaBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        carniceriaBtn.setText("1- Libreria");
        carniceriaBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                carniceriaBtnActionPerformed(evt);
            }
        });

        panaderiaBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        panaderiaBtn.setText("2- Cotillon");
        panaderiaBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                panaderiaBtnActionPerformed(evt);
            }
        });

        fiambreriaBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        fiambreriaBtn.setText("5- Bazar");
        fiambreriaBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fiambreriaBtnActionPerformed(evt);
            }
        });

        verduleriaBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        verduleriaBtn.setText("6- Calzado");
        verduleriaBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                verduleriaBtnActionPerformed(evt);
            }
        });

        sueltosBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        sueltosBtn.setText("7- Perfumeria");
        sueltosBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sueltosBtnActionPerformed(evt);
            }
        });

        variosBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        variosBtn.setText("8- Art Varios");
        variosBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                variosBtnActionPerformed(evt);
            }
        });

        cerialesBtn1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        cerialesBtn1.setText("3- Merceria");
        cerialesBtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cerialesBtn1ActionPerformed(evt);
            }
        });

        variosBtn1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        variosBtn1.setText("4- Jugueteria");
        variosBtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                variosBtn1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap(25, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(carniceriaBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panaderiaBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cerialesBtn1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(variosBtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(verduleriaBtn, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(fiambreriaBtn, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sueltosBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(variosBtn, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(27, 27, 27))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addGap(73, 73, 73))))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jLabel14)
                .addGap(12, 12, 12)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(carniceriaBtn)
                    .addComponent(fiambreriaBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panaderiaBtn)
                    .addComponent(verduleriaBtn))
                .addGap(14, 14, 14)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(sueltosBtn)
                    .addComponent(cerialesBtn1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 10, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(variosBtn)
                    .addComponent(variosBtn1))
                .addContainerGap())
        );

        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/creating_corto.png"))); // NOI18N

        jLabel16.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel16.setText("    Caja");
        jLabel16.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        cajaTxt.setEditable(false);
        cajaTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel17.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel17.setText("   Cajero");
        jLabel17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        empleadoCajeroTxt.setEditable(false);
        empleadoCajeroTxt.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jButton14.setBackground(new java.awt.Color(51, 204, 255));
        jButton14.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jButton14.setText("Cambiar Caja");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cajaTxt))
                    .addComponent(jButton14)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(empleadoCajeroTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(cajaTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(empleadoCajeroTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton14)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel22.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel22.setText("PUNTO VENTA S.P ver. 1.1");

        jLabel23.setText("telefono: +54 9 3888604355");

        jLabel24.setText("web: https://creatingsoft.net/");

        cmbTipoPago.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "EFECTIVO", "TRANSFERENCIA", "DEBITO\t", "CREDITO" }));

        cantidadTxt.setFocusable(false);
        cantidadTxt.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                cantidadTxtStateChanged(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(codigoBarraTxt)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
                                    .addComponent(cantidadTxt))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(menorChb, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(cmbTipoPago, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(mayorChb, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jButton1))))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(totalProducto)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(descuentoBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(recargoBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jButton4))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel4)
                                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel9))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel15)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(jLabel24, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(jLabel23, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(mayorChb)
                                .addComponent(jButton1))
                            .addComponent(codigoBarraTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cantidadTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(descuentoBtn)
                            .addComponent(recargoBtn)
                            .addComponent(jButton4)
                            .addComponent(jButton5)
                            .addComponent(jButton6)
                            .addComponent(totalProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(14, 14, 14)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel15)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel22)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel23)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel24))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(menorChb)
                            .addComponent(cmbTipoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jInternalVentaLayout = new javax.swing.GroupLayout(jInternalVenta.getContentPane());
        jInternalVenta.getContentPane().setLayout(jInternalVentaLayout);
        jInternalVentaLayout.setHorizontalGroup(
            jInternalVentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jInternalVentaLayout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jInternalVentaLayout.setVerticalGroup(
            jInternalVentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        nuevaVentaInerFrame.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jMenu1.setText("Inicio");
        nuevaVentaInerFrame.add(jMenu1);

        clienteMenu.setText("Clientes");

        nuevoClienteBtn.setText("Agregar Cliente");
        nuevoClienteBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nuevoClienteBtnActionPerformed(evt);
            }
        });
        clienteMenu.add(nuevoClienteBtn);

        listaClienteBtn.setText("Administrar Clientes");
        listaClienteBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                listaClienteBtnActionPerformed(evt);
            }
        });
        clienteMenu.add(listaClienteBtn);

        nuevaVentaInerFrame.add(clienteMenu);

        empleadoMenu.setText("Empleado");

        jMenuItem6.setText("Agregar Empleado");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        empleadoMenu.add(jMenuItem6);

        jMenuItem7.setText("Administrar Empleados");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        empleadoMenu.add(jMenuItem7);

        nuevaVentaInerFrame.add(empleadoMenu);

        productoMenu.setText("Productos");

        adminProductosBtn.setText("Agregar Producto");
        adminProductosBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminProductosBtnActionPerformed(evt);
            }
        });
        productoMenu.add(adminProductosBtn);

        listaProductoBtn.setText("Administrador de Productos");
        listaProductoBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                listaProductoBtnActionPerformed(evt);
            }
        });
        productoMenu.add(listaProductoBtn);

        adminRubroBtn.setText("Administrador de Rubros");
        adminRubroBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminRubroBtnActionPerformed(evt);
            }
        });
        productoMenu.add(adminRubroBtn);

        modStockRaBtn.setText("Modificar Stock Rapido");
        modStockRaBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modStockRaBtnActionPerformed(evt);
            }
        });
        productoMenu.add(modStockRaBtn);

        jMenuItem1.setText("Actulizacion de precio Masivo");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        productoMenu.add(jMenuItem1);

        jMenuItem16.setText("Visualizar Precio");
        jMenuItem16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem16ActionPerformed(evt);
            }
        });
        productoMenu.add(jMenuItem16);

        nuevaVentaInerFrame.add(productoMenu);

        proveedorMenu.setText("Proveedores");

        agregarProveedorBtn.setText("Agregar Proveedor");
        agregarProveedorBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarProveedorBtnActionPerformed(evt);
            }
        });
        proveedorMenu.add(agregarProveedorBtn);

        adminProveedorBtn.setText("Administrador de Proveedores");
        adminProveedorBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminProveedorBtnActionPerformed(evt);
            }
        });
        proveedorMenu.add(adminProveedorBtn);

        nuevaVentaInerFrame.add(proveedorMenu);

        ventaMenu.setText("Ventas");
        ventaMenu.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                ventaMenuItemStateChanged(evt);
            }
        });

        jMenuItem10.setText("Nueva Venta");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        ventaMenu.add(jMenuItem10);

        jMenuItem11.setText("Lista de Ventas Pendientes");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        ventaMenu.add(jMenuItem11);

        jMenuItem13.setText("Lista de Ventas Cobradas");
        jMenuItem13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem13ActionPerformed(evt);
            }
        });
        ventaMenu.add(jMenuItem13);

        jMenuItem17.setText("Pedidos Disponibles");
        jMenuItem17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem17ActionPerformed(evt);
            }
        });
        ventaMenu.add(jMenuItem17);

        nuevaVentaInerFrame.add(ventaMenu);

        compraMenu.setText("Compras");

        jMenuItem8.setText("Agregar Compra");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        compraMenu.add(jMenuItem8);

        jMenuItem9.setText("Administrar Compras");
        jMenuItem9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem9ActionPerformed(evt);
            }
        });
        compraMenu.add(jMenuItem9);

        nuevaVentaInerFrame.add(compraMenu);

        informeMenu.setText("Informes");

        jMenuItem2.setText("Informe Producto");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        informeMenu.add(jMenuItem2);

        jMenuItem5.setText("Exportar Excel Lista de Productos");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        informeMenu.add(jMenuItem5);

        jMenuItem3.setText("Exportar Excel Productos por Vencer");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        informeMenu.add(jMenuItem3);

        jMenuItem4.setText("Exportar Excel Productos por Rubro");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        informeMenu.add(jMenuItem4);

        nuevaVentaInerFrame.add(informeMenu);

        cajaMenu.setText("Cajas");
        cajaMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cajaMenuActionPerformed(evt);
            }
        });

        agregarCaja.setText("Agregar Nueva Caja");
        agregarCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarCajaActionPerformed(evt);
            }
        });
        cajaMenu.add(agregarCaja);

        adminCajacer.setText("Administrador de Caja Abierta");
        adminCajacer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminCajacerActionPerformed(evt);
            }
        });
        cajaMenu.add(adminCajacer);

        adminCajaAb.setText("Administrador de Caja Cerrada");
        adminCajaAb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminCajaAbActionPerformed(evt);
            }
        });
        cajaMenu.add(adminCajaAb);

        jMenuItem14.setText("Cerrar Caga");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        cajaMenu.add(jMenuItem14);

        nuevaVentaInerFrame.add(cajaMenu);

        configMenu.setText("Configuracion");

        jMenuItem12.setText("Datos del Sistema");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        configMenu.add(jMenuItem12);

        jMenuItem15.setText("Generar Backup");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        configMenu.add(jMenuItem15);

        nuevaVentaInerFrame.add(configMenu);

        setJMenuBar(nuevaVentaInerFrame);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jInternalVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jInternalVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    private void nuevoClienteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nuevoClienteBtnActionPerformed
        AgregarClienteFrame clienteFrame = new AgregarClienteFrame();
        clienteFrame.setVisible(true);
    }//GEN-LAST:event_nuevoClienteBtnActionPerformed

    private void listaClienteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_listaClienteBtnActionPerformed
        AdminClienteFrame listaClienteFrame = new AdminClienteFrame();
        listaClienteFrame.setVisible(true);
    }//GEN-LAST:event_listaClienteBtnActionPerformed

    private void listaProductoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_listaProductoBtnActionPerformed
        AdminProductoFrame listaProductoFrame = new AdminProductoFrame();
        listaProductoFrame.setVisible(true);
    }//GEN-LAST:event_listaProductoBtnActionPerformed

    private void adminProductosBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminProductosBtnActionPerformed
        AgregarProductoFrame agregarProductoFrame = new AgregarProductoFrame();
        agregarProductoFrame.setVisible(true);
    }//GEN-LAST:event_adminProductosBtnActionPerformed

    private void adminRubroBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminRubroBtnActionPerformed
        // TODO add your handling code here:
        AdminRubroFrame listaRubroFrame = new AdminRubroFrame();
        listaRubroFrame.setVisible(true);
    }//GEN-LAST:event_adminRubroBtnActionPerformed

    private void agregarProveedorBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_agregarProveedorBtnActionPerformed
        AgregarProveedorFrame agregarProveedorFrame = new AgregarProveedorFrame();
        agregarProveedorFrame.setVisible(true);
    }//GEN-LAST:event_agregarProveedorBtnActionPerformed

    private void adminProveedorBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminProveedorBtnActionPerformed
        AdminProveedorFrame adminProveedorFrame = new AdminProveedorFrame();
        adminProveedorFrame.setVisible(true);
    }//GEN-LAST:event_adminProveedorBtnActionPerformed

    private void modStockRaBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modStockRaBtnActionPerformed
        // TODO add your handling code here:
        ModificarStockRapido msr = new ModificarStockRapido();
        msr.setVisible(true);
    }//GEN-LAST:event_modStockRaBtnActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        ActualizacionPrecioMasivo actualizacionPrecioMasivo = new ActualizacionPrecioMasivo();
        actualizacionPrecioMasivo.setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:
        ProductoProvider pp = new ProductoProvider();
        ExcelReport excelReport = new ExcelReport();
        excelReport.setDatos(pp.ListaProductoFecha(), 0);
        excelReport.excel();
        excelReport = null;
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        // TODO add your handling code here:
        ProductoProvider pp = new ProductoProvider();
        ExcelReport excelReport = new ExcelReport();
        excelReport.setDatos(pp.ListaProducto(), 1);
        excelReport.excel();
        excelReport = null;
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        // TODO add your handling code here:
        SeleccionarRubro seleccionarRubro = new SeleccionarRubro();
        seleccionarRubro.setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        JasperReportPDF jrpdf = new JasperReportPDF();
        jrpdf.print();
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        // TODO add your handling code here:
        AgregarEmpleadoFrame aef = new AgregarEmpleadoFrame();
        aef.setIdDocument(emp.getId_empleado() * -1);
        aef.setVisible(true);
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
        // TODO add your handling code here:
        AdminEmpleadoFrame aef = new AdminEmpleadoFrame();
        aef.setVisible(true);
    }//GEN-LAST:event_jMenuItem7ActionPerformed


    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        nuevaVenta();

    }//GEN-LAST:event_jButton9ActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
        // TODO add your handling code here:
        AgregarCompraFrame acf = new AgregarCompraFrame();
        acf.setIdEmpleado(emp.getId_empleado());
        acf.show();
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenuItem9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem9ActionPerformed
        // TODO add your handling code here:
        AdminCompraFrame acf = new AdminCompraFrame();
        acf.setIdEmpleado(emp.getId_empleado());
        acf.show();
    }//GEN-LAST:event_jMenuItem9ActionPerformed

    private void carniceriaBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_carniceriaBtnActionPerformed
        ventaRapida(1);
    }//GEN-LAST:event_carniceriaBtnActionPerformed

    private void panaderiaBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_panaderiaBtnActionPerformed
        ventaRapida(2);
    }//GEN-LAST:event_panaderiaBtnActionPerformed

    private void variosBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_variosBtnActionPerformed
        ventaRapida(8);
    }//GEN-LAST:event_variosBtnActionPerformed

    private void fiambreriaBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fiambreriaBtnActionPerformed
        ventaRapida(5);
    }//GEN-LAST:event_fiambreriaBtnActionPerformed

    private void verduleriaBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verduleriaBtnActionPerformed
        ventaRapida(6);
    }//GEN-LAST:event_verduleriaBtnActionPerformed

    private void sueltosBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sueltosBtnActionPerformed
        ventaRapida(7);
    }//GEN-LAST:event_sueltosBtnActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        ListProductosSimplificada lps = new ListProductosSimplificada(this, true);
        lps.setPrec(menorChb.isSelected());
        lps.show();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void descuentoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_descuentoBtnActionPerformed
        // TODO add your handling code here:

        int fila = tableVenta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "No ha seleccionado un producto", "ERROR!!!...", ERROR_MESSAGE);
        } else {

            InputFrame inputFrame = new InputFrame(this, true, "Ingrese el Descuento", 1);
            inputFrame.setMenuFrame(this);
            inputFrame.setLocationRelativeTo(this);
            inputFrame.show();

            int cantidad = Integer.parseInt(modelo.getValueAt(fila, 3).toString());
            double descuento = Double.parseDouble(input);
            double recargo = Double.parseDouble(modelo.getValueAt(fila, 6).toString());
            double precio = Double.parseDouble(modelo.getValueAt(fila, 4).toString());
            double subTotal = (precio * cantidad) * (1 - (descuento / 100));

            if (recargo > 0) {
                subTotal = calcularPrecioFinal(precio * cantidad, recargo / 100, descuento / 100);
            }
            double subTotalFinal = Math.round(subTotal * 100.0) / 100.0;
            String descripcion = modelo.getValueAt(fila, 2).toString();
            String tipoPago = modelo.getValueAt(fila, 8).toString();

            Long idCarrito = Long.valueOf(modelo.getValueAt(fila, 0).toString());
            Long idProd = Long.valueOf(modelo.getValueAt(fila, 9).toString());

            CarritoVenta carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, idProd, cantidad, descuento, recargo, subTotalFinal, idCarrito);
            new VentaProvider().actualizarProducto(carritoVenta);
            listaCarrito();
        }
    }//GEN-LAST:event_descuentoBtnActionPerformed

    private void codigoBarraTxtKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_codigoBarraTxtKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            // Realizar la acción deseada aquí
            ProductoProvider pp = new ProductoProvider();
            prod = pp.buscarProductoCodigo(codigoBarraTxt.getText().trim());
            if (prod == null) {
                prod = new Producto();
                prod.setEstado(1);
            }
            if (prod.getEstado() == 1) {
                prod = null;
                JOptionPane.showMessageDialog(null, "No existe el producto", "Alerta", JOptionPane.WARNING_MESSAGE);
            } else {

                prod = new ProductoProvider().buscarProductoCodigo(codigoBarraTxt.getText());
                CarritoVenta carritoVenta;
                String tipoPago = String.valueOf(cmbTipoPago.getSelectedItem());

                String descripcion = prod.getDescripcion();
                Double precio = menorChb.isSelected() ? prod.getPrecioMenor() : prod.getPrecioMayor();
                Double subtotal = 0D, recargo = 0D, Descuento = 0D;
                int cantidad = Integer.parseInt(cantidadTxt.getValue().toString());
                subtotal = (precio * cantidad);

                if (precio != 0.0 && !descripcion.isEmpty()) {
                    if (tipoPago.equals("CREDITO")) {
                        InputFrame inputFrame = new InputFrame(this, true, "Ingrese el Recargo %", 1);
                        inputFrame.setMenuFrame(this);
                        inputFrame.setLocationRelativeTo(this);
                        inputFrame.show();

                        recargo = Double.valueOf(input);
                        //subt = ((precio * cantidad) * recargo) / 100;
                        subtotal = (precio * cantidad) * (1 + (recargo / 100));
                    }
                }

                carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, prod.getId_producto(), cantidad, Descuento, recargo, subtotal, null);
                codigoBarraTxt.setText("");
                cantidadTxt.setValue(1);

                carritoVenta.setIva(prod.getIva());
                new VentaProvider().CarritoVentaRapida(carritoVenta);
                listaCarrito();
            }
        }

    }//GEN-LAST:event_codigoBarraTxtKeyPressed

    private void recargoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recargoBtnActionPerformed
        int fila = tableVenta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "No ha seleccionado un producto", "ERROR!!!...", ERROR_MESSAGE);
        } else {

            InputFrame inputFrame = new InputFrame(this, true, "Ingrese el Recargo %", 1);
            inputFrame.setMenuFrame(this);
            inputFrame.setLocationRelativeTo(this);
            inputFrame.show();
            int cantidad = Integer.parseInt(modelo.getValueAt(fila, 3).toString());
            double descuento = Double.parseDouble(modelo.getValueAt(fila, 5).toString());
            double recargo = Double.parseDouble(input);
            double precio = Double.parseDouble(modelo.getValueAt(fila, 4).toString());
            double subTotal = (precio * cantidad) * (1 + (recargo / 100));

            if (descuento > 0) {
                subTotal = calcularPrecioFinal(precio * cantidad, recargo / 100, descuento / 100);
            }
            double subTotalFinal = Math.round(subTotal * 100.0) / 100.0;

            String descripcion = modelo.getValueAt(fila, 2).toString();
            String tipoPago = modelo.getValueAt(fila, 8).toString();

            Long idCarrito = Long.valueOf(modelo.getValueAt(fila, 0).toString());
            Long idProd = Long.valueOf(modelo.getValueAt(fila, 9).toString());

            CarritoVenta carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, idProd, cantidad, descuento, recargo, subTotalFinal, idCarrito);
            new VentaProvider().actualizarProducto(carritoVenta);
            listaCarrito();
        }
    }//GEN-LAST:event_recargoBtnActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        int fila = tableVenta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "No ha seleccionado un producto", "ERROR!!!...", ERROR_MESSAGE);
        } else {
            Long id = Long.valueOf(modelo.getValueAt(fila, 0).toString());
            new VentaProvider().eliminar(id);
            listaCarrito();
        }

    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        int fila = tableVenta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "No ha seleccionado un producto", "ERROR!!!...", ERROR_MESSAGE);
        } else {
            InputFrame inputFrame = new InputFrame(this, true, "Ingrese la nueva Cantidad", 0);
            inputFrame.setMenuFrame(this);
            inputFrame.setLocationRelativeTo(this);
            inputFrame.show();
            String tipoPago = modelo.getValueAt(fila, 8).toString();
            String descripcion = modelo.getValueAt(fila, 2).toString();
            double descuento = Double.parseDouble(modelo.getValueAt(fila, 5).toString());
            double recargo = Double.parseDouble(modelo.getValueAt(fila, 6).toString());
            double precio = Double.parseDouble(modelo.getValueAt(fila, 4).toString());
            double subTotal = 0;
            int cantidad = Integer.parseInt(input);
            Long idCarrito = Long.valueOf(modelo.getValueAt(fila, 0).toString());
            Long idProd = Long.valueOf(modelo.getValueAt(fila, 9).toString());

            if (precio > 0) {
                if (recargo > 0 && descuento > 0) {
                    subTotal = calcularPrecioFinal(precio * cantidad, recargo / 100, descuento / 100);
                } else if (recargo > 0) {
                    subTotal = (precio * cantidad) * (1 + (recargo / 100));
                } else if (descuento > 0) {
                    subTotal = (precio * cantidad) * (1 - (descuento / 100));
                } else {
                    subTotal = (precio * cantidad);
                }
            }
            double subTotalFinal = Math.round(subTotal * 100.0) / 100.0;
            CarritoVenta carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, idProd, cantidad, descuento, recargo, subTotalFinal, idCarrito);
            new VentaProvider().actualizarProducto(carritoVenta);
            listaCarrito();
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void cantidadTxtStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_cantidadTxtStateChanged
        // TODO add your handling code here:
        codigoBarraTxt.requestFocus();
    }//GEN-LAST:event_cantidadTxtStateChanged

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        int fila = tableVenta.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "No ha seleccionado un producto", "ERROR!!!...", ERROR_MESSAGE);
        } else {
            InputFrame inputFrame = new InputFrame(this, true, "Ingrese el nuevo Precio", 0);
            inputFrame.setMenuFrame(this);
            inputFrame.setLocationRelativeTo(this);
            inputFrame.show();
            String tipoPago = modelo.getValueAt(fila, 8).toString();
            String descripcion = modelo.getValueAt(fila, 2).toString();
            double descuento = Double.parseDouble(modelo.getValueAt(fila, 5).toString());
            double recargo = Double.parseDouble(modelo.getValueAt(fila, 6).toString());
            double precio = Double.parseDouble(input);
            double subTotal = 0;
            //int cantidad = Integer.parseInt(input);
            int cantidad = Integer.parseInt(modelo.getValueAt(fila, 3).toString());
            Long idCarrito = Long.valueOf(modelo.getValueAt(fila, 0).toString());
            Long idProd = Long.valueOf(modelo.getValueAt(fila, 9).toString());

            if (precio > 0) {
                if (recargo > 0 && descuento > 0) {
                    subTotal = calcularPrecioFinal(precio * cantidad, recargo / 100, descuento / 100);
                } else if (recargo > 0) {
                    subTotal = (precio * cantidad) * (1 + (recargo / 100));
                } else if (descuento > 0) {
                    subTotal = (precio * cantidad) * (1 - (descuento / 100));
                } else {
                    subTotal = (precio * cantidad);
                }
            }
            double subTotalFinal = Math.round(subTotal * 100.0) / 100.0;
            CarritoVenta carritoVenta = asignarCarritoVenta(descripcion, precio, tipoPago, idProd, cantidad, descuento, recargo, subTotalFinal, idCarrito);
            new VentaProvider().actualizarProducto(carritoVenta);
            listaCarrito();
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        SeleccionarCliente cliente = new SeleccionarCliente(this, true);
        client = cliente.obtenerValor();
        if (client != null) {
            clienteNombreTxt.setText(client.getNombre());
            clienteDniTxt.setText(client.getDni());
            clienteDirTxt.setText(client.getEmail());
            clienteTelTxt.setText(client.getTelefono());
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void menorChbItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_menorChbItemStateChanged
        // TODO add your handling code here:

    }//GEN-LAST:event_menorChbItemStateChanged

    private void menorChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menorChbActionPerformed
        // TODO add your handling code here:
        if (menorChb.isSelected()) {
            mayorChb.setSelected(false);
        }
    }//GEN-LAST:event_menorChbActionPerformed

    private void mayorChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mayorChbActionPerformed
        // TODO add your handling code here:
        if (mayorChb.isSelected()) {
            menorChb.setSelected(false);
        }
    }//GEN-LAST:event_mayorChbActionPerformed

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem10ActionPerformed
        if (!jInternalVenta.isVisible()) {
            //jInternalVenta = new JInternalFrame();
            jInternalVenta.setVisible(true);
            limpiar();
        }
    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void codigoBarraTxtKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_codigoBarraTxtKeyTyped
        if (codigoBarraTxt.getText().length() >= 12) {
            evt.consume();
        }
    }//GEN-LAST:event_codigoBarraTxtKeyTyped

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        AdminVentaPendientes avp = new AdminVentaPendientes(this, true);
        if (jInternalVenta.isClosed()) {
            //jInternalVenta = new JInternalFrame();
            jInternalVenta.setVisible(true);
            limpiar();
        }
        avp.show();
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        cajaDialog();
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
        cobrar();
    }//GEN-LAST:event_jButton8ActionPerformed

    private void descuentoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_descuentoTxtKeyReleased
        // TODO add your handling code here:
        if (!descuentoTxt.getText().isEmpty()) {
            sumarTotal();
        }

    }//GEN-LAST:event_descuentoTxtKeyReleased

    private void jInternalVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jInternalVentaKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_F12) {
            cobrar();
        }

        if (evt.getKeyCode() == KeyEvent.VK_F9) {
            cobrar();
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            codigoBarraTxt.requestFocus();
        }
    }//GEN-LAST:event_jInternalVentaKeyPressed

    private void formKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_formKeyPressed
        // TODO add your handling code here:

    }//GEN-LAST:event_formKeyPressed

    private void codigoBarraTxtFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_codigoBarraTxtFocusGained

    }//GEN-LAST:event_codigoBarraTxtFocusGained

    private void codigoBarraTxtFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_codigoBarraTxtFocusLost
        // jInternalVenta.requestFocus();
    }//GEN-LAST:event_codigoBarraTxtFocusLost

    private void jInternalVentaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jInternalVentaMouseClicked
        // TODO add your handling code here:
        //jInternalVenta.requestFocus();
    }//GEN-LAST:event_jInternalVentaMouseClicked

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
        AgregarConfigFrame agreConfig = new AgregarConfigFrame();
        agreConfig.setVisible(true);
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void agregarCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_agregarCajaActionPerformed
        AgregarCajaFrame agregarCajaFrame = new AgregarCajaFrame();
        agregarCajaFrame.setVisible(true);
    }//GEN-LAST:event_agregarCajaActionPerformed

    private void adminCajacerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminCajacerActionPerformed
        AdminCajaAbiertaFrame adminCajaAbiertaFrame = new AdminCajaAbiertaFrame();
        adminCajaAbiertaFrame.setVisible(true);
    }//GEN-LAST:event_adminCajacerActionPerformed

    private void jMenuItem13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem13ActionPerformed
        // TODO add your handling code here:
        AdminVentaCobradas avc = new AdminVentaCobradas(this, true);
        avc.setVisible(true);
    }//GEN-LAST:event_jMenuItem13ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed
        CerrarCajaFrame cc = new CerrarCajaFrame();
        cc.setVisible(true);
    }//GEN-LAST:event_jMenuItem14ActionPerformed

    private void cajaMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cajaMenuActionPerformed

    }//GEN-LAST:event_cajaMenuActionPerformed

    private void adminCajaAbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminCajaAbActionPerformed
        AdminiCajaCerradaFrame adc = new AdminiCajaCerradaFrame();
        adc.setVisible(true);
    }//GEN-LAST:event_adminCajaAbActionPerformed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed
        try {
            // TODO add your handling code here:
            user = validarBackup();
            new Github_Upload().backup(user);
        } catch (SQLException ex) {
            Logger.getLogger(MenuFrame.class.getName()).log(Level.SEVERE, null, ex);
        }

    }//GEN-LAST:event_jMenuItem15ActionPerformed


    private void cerialesBtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cerialesBtn1ActionPerformed
        ventaRapida(3);
    }//GEN-LAST:event_cerialesBtn1ActionPerformed

    private void variosBtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_variosBtn1ActionPerformed
        ventaRapida(4);
    }//GEN-LAST:event_variosBtn1ActionPerformed

    private void jMenuItem16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem16ActionPerformed
        //new VisualizadorDePrecios(this, true).show();
        new ListProductosPrecio(this, true).show();
    }//GEN-LAST:event_jMenuItem16ActionPerformed

    private void ventaMenuItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ventaMenuItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_ventaMenuItemStateChanged

    private void jMenuItem17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem17ActionPerformed
       AdminVentaPedidos avp = new AdminVentaPedidos(this, true);
        if (jInternalVenta.isClosed()) {
            //jInternalVenta = new JInternalFrame();
            jInternalVenta.setVisible(true);
            limpiar();
        }
        avp.show();
    }//GEN-LAST:event_jMenuItem17ActionPerformed


    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MenuFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MenuFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MenuFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MenuFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MenuFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem adminCajaAb;
    private javax.swing.JMenuItem adminCajacer;
    private javax.swing.JMenuItem adminProductosBtn;
    private javax.swing.JMenuItem adminProveedorBtn;
    private javax.swing.JMenuItem adminRubroBtn;
    private javax.swing.JMenuItem agregarCaja;
    private javax.swing.JMenuItem agregarProveedorBtn;
    private javax.swing.JMenu cajaMenu;
    private javax.swing.JTextField cajaTxt;
    private javax.swing.JSpinner cantidadTxt;
    private javax.swing.JButton carniceriaBtn;
    private javax.swing.JButton cerialesBtn1;
    private javax.swing.JTextField clienteDirTxt;
    private javax.swing.JTextField clienteDniTxt;
    private javax.swing.JMenu clienteMenu;
    private javax.swing.JTextField clienteNombreTxt;
    private javax.swing.JTextField clienteTelTxt;
    private javax.swing.JComboBox<String> cmbTipoPago;
    private javax.swing.JTextField codigoBarraTxt;
    private javax.swing.JMenu compraMenu;
    private javax.swing.JMenu configMenu;
    private javax.swing.JButton descuentoBtn;
    private javax.swing.JTextField descuentoTxt;
    public javax.swing.JTextField empleadoCajeroTxt;
    private javax.swing.JMenu empleadoMenu;
    private com.toedter.calendar.JDateChooser fechaChoD;
    private javax.swing.JButton fiambreriaBtn;
    private javax.swing.JMenu informeMenu;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JInternalFrame jInternalVenta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem12;
    private javax.swing.JMenuItem jMenuItem13;
    private javax.swing.JMenuItem jMenuItem14;
    private javax.swing.JMenuItem jMenuItem15;
    private javax.swing.JMenuItem jMenuItem16;
    private javax.swing.JMenuItem jMenuItem17;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JMenuItem listaClienteBtn;
    private javax.swing.JMenuItem listaProductoBtn;
    private javax.swing.JCheckBox mayorChb;
    private javax.swing.JCheckBox menorChb;
    private javax.swing.JMenuItem modStockRaBtn;
    private javax.swing.JTextField nroComprobante;
    private javax.swing.JMenuBar nuevaVentaInerFrame;
    private javax.swing.JMenuItem nuevoClienteBtn;
    private javax.swing.JTextPane obsTxP;
    private javax.swing.JButton panaderiaBtn;
    private javax.swing.JMenu productoMenu;
    private javax.swing.JMenu proveedorMenu;
    private javax.swing.JButton recargoBtn;
    private javax.swing.JTextField subTotalTxt;
    private javax.swing.JButton sueltosBtn;
    private javax.swing.JTable tableVenta;
    private javax.swing.JComboBox<String> tipoTicketCbm;
    private javax.swing.JTextField totalProducto;
    private javax.swing.JTextField totalTxt;
    private javax.swing.JButton variosBtn;
    private javax.swing.JButton variosBtn1;
    private javax.swing.JMenu ventaMenu;
    private javax.swing.JButton verduleriaBtn;
    // End of variables declaration//GEN-END:variables

}
