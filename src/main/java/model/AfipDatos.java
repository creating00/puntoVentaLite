package model;

import java.util.List;

/**
 *
 * @author Kevin
 */
public class AfipDatos {
    private int cantReg;
    private int ptoVta;
    private int cbteTipo;
    private int concepto;
    private int docTipo;
    private long docNro;
    private int cbteDesde;
    private int cbteHasta;
    private int cbteFch;
    private double impTotal;
    private double impTotConc;
    private double impNeto;
    private double impOpEx;
    private double impIVA;
    private double impTrib;
    private String monId;
    private double monCotiz;
    private List<Iva> iva;
    private Iva ivaObj;
    
    public int getCantReg() {
        return cantReg;
    }

    public void setCantReg(int cantReg) {
        this.cantReg = cantReg;
    }

    public int getPtoVta() {
        return ptoVta;
    }

    public void setPtoVta(int ptoVta) {
        this.ptoVta = ptoVta;
    }

    public int getCbteTipo() {
        return cbteTipo;
    }

    public void setCbteTipo(int cbteTipo) {
        this.cbteTipo = cbteTipo;
    }

    public int getConcepto() {
        return concepto;
    }

    public void setConcepto(int concepto) {
        this.concepto = concepto;
    }

    public int getDocTipo() {
        return docTipo;
    }

    public void setDocTipo(int docTipo) {
        this.docTipo = docTipo;
    }

    public long getDocNro() {
        return docNro;
    }

    public void setDocNro(long docNro) {
        this.docNro = docNro;
    }

    public int getCbteDesde() {
        return cbteDesde;
    }

    public void setCbteDesde(int cbteDesde) {
        this.cbteDesde = cbteDesde;
    }

    public int getCbteHasta() {
        return cbteHasta;
    }

    public void setCbteHasta(int cbteHasta) {
        this.cbteHasta = cbteHasta;
    }

    public int getCbteFch() {
        return cbteFch;
    }

    public void setCbteFch(int cbteFch) {
        this.cbteFch = cbteFch;
    }

    public double getImpTotal() {
        return impTotal;
    }

    public void setImpTotal(double impTotal) {
        this.impTotal = impTotal;
    }

    public double getImpTotConc() {
        return impTotConc;
    }

    public void setImpTotConc(double impTotConc) {
        this.impTotConc = impTotConc;
    }

    public double getImpNeto() {
        return impNeto;
    }

    public void setImpNeto(double impNeto) {
        this.impNeto = impNeto;
    }

    public double getImpOpEx() {
        return impOpEx;
    }

    public void setImpOpEx(double impOpEx) {
        this.impOpEx = impOpEx;
    }

    public double getImpIVA() {
        return impIVA;
    }

    public void setImpIVA(double impIVA) {
        this.impIVA = impIVA;
    }

    public double getImpTrib() {
        return impTrib;
    }

    public void setImpTrib(double impTrib) {
        this.impTrib = impTrib;
    }

    public String getMonId() {
        return monId;
    }

    public void setMonId(String monId) {
        this.monId = monId;
    }

    public double getMonCotiz() {
        return monCotiz;
    }

    public void setMonCotiz(double monCotiz) {
        this.monCotiz = monCotiz;
    }

    public List<Iva> getIva() {
        return iva;
    }
    
    public void setIva(List<Iva> iva) {
        this.iva = iva;
    }

    public Iva getIvaObj() {
        return ivaObj;
    }

    public void setIvaObj(Iva ivaObj) {
        this.ivaObj = ivaObj;
    }

    //Clase IVA para Afip
    public static class Iva {
        private int id;
        private double baseImp;
        private double importe;

        // Constructor, getters y setters

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public double getBaseImp() {
            return baseImp;
        }

        public void setBaseImp(double baseImp) {
            this.baseImp = baseImp;
        }

        public double getImporte() {
            return importe;
        }

        public void setImporte(double importe) {
            this.importe = importe;
        }    
    }
   
}
