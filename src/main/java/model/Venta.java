package model;

/**
 *
 * @author jonat
 */
public class Venta {

    private Long id_venta;
    private String descripcion;
    private int cantidad;
    private Double importe;
    private Double importeDebito;
    private Double importeCredito;
    private Double subTotal;
    private Double descuento;
    private Double recargo;
    private Double total;
    private String tipoTicket;
    private String fecha;
    private String nroFactura;
    private String nroRemito;
    private String observacion;
    private Producto id_producto;
    private Cliente id_cliente;
    private Empleado id_empleado;
    private Caja id_caja;
    private int estado;
    private int pendiente;
    private String cae = "cae";
    private String vtoCae = "vtocae";
    private String comprobante_afip;

    public Long getId_venta() {
        return id_venta;
    }

    public void setId_venta(Long id_venta) {
        this.id_venta = id_venta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Double getImporte() {
        return importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

    public Double getImporteDebito() {
        return importeDebito;
    }

    public void setImporteDebito(Double importeDebito) {
        this.importeDebito = importeDebito;
    }

    public Double getImporteCredito() {
        return importeCredito;
    }

    public void setImporteCredito(Double importeCredito) {
        this.importeCredito = importeCredito;
    }

    public Double getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(Double subTotal) {
        this.subTotal = subTotal;
    }

    public Double getDescuento() {
        return descuento;
    }

    public void setDescuento(Double descuento) {
        this.descuento = descuento;
    }

    public Double getRecargo() {
        return recargo;
    }

    public void setRecargo(Double recargo) {
        this.recargo = recargo;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getTipoTicket() {
        return tipoTicket;
    }

    public void setTipoTicket(String tipoTicket) {
        this.tipoTicket = tipoTicket;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getNroFactura() {
        return nroFactura;
    }

    public void setNroFactura(String nroFactura) {
        this.nroFactura = nroFactura;
    }

    public String getNroRemito() {
        return nroRemito;
    }

    public void setNroRemito(String nroRemito) {
        this.nroRemito = nroRemito;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Producto getId_producto() {
        return id_producto;
    }

    public void setId_producto(Producto id_producto) {
        this.id_producto = id_producto;
    }

    public Cliente getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(Cliente id_cliente) {
        this.id_cliente = id_cliente;
    }

    public Empleado getId_empleado() {
        return id_empleado;
    }

    public void setId_empleado(Empleado id_empleado) {
        this.id_empleado = id_empleado;
    }

    public Caja getId_caja() {
        return id_caja;
    }

    public void setId_caja(Caja id_caja) {
        this.id_caja = id_caja;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public int getPendiente() {
        return pendiente;
    }

    public void setPendiente(int pendiente) {
        this.pendiente = pendiente;
    }

    public String getCae() {
        return cae;
    }

    public void setCae(String cae) {
        this.cae = cae;
    }

    public String getVtocae() {
        return vtoCae;
    }

    public void setVtocae(String vtoCae) {
        this.vtoCae = vtoCae;
    }

    public String getComprobante_afip() {
        return comprobante_afip;
    }

    public void setComprobante_afip(String comprobante_afip) {
        this.comprobante_afip = comprobante_afip;
    }
}
