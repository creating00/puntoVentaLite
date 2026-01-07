package model;

public class DatosFactura {

    private String cae;
    private String fhCae;
    private String url;
    private String base64;
    private String voucher;

    public String getCae() {
        return cae;
    }

    public void setCae(String cae) {
        this.cae = cae;
    }

    public String getFhCae() {
        return fhCae;
    }

    public void setFhCae(String fhCae) {
        this.fhCae = fhCae;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getBase64() {
        return base64;
    }

    public void setBase64(String base64) {
        this.base64 = base64;
    }

    public String getVoucher() {
        return voucher;
    }

    public void setVoucher(String voucher) {
        this.voucher = voucher;
    }

}
