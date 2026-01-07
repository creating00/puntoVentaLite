package config;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import model.AfipDatos;
import model.Configuracion;
import model.DatosFactura;
import org.json.JSONException;
import org.json.JSONObject;

/**
 *
 * @author Kevin
 */
public class Afip_Conn {

    private StringBuilder response;
    private int cbteFch;
    private AfipDatos afipDatos;
    private Configuracion configuracion;

    public void iniciar() throws SQLException {
        try {

            // Crear datos en formato JSON
            JSONObject data = crearJson();

            // Abrir conexión
            HttpURLConnection conn = connection();

            // Enviar datos
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = data.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Leer respuesta
            try (java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(conn.getInputStream(), "utf-8"))) {
                response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                    System.out.println(response);
                }
            }
        } catch (IOException | NumberFormatException | JSONException e) {
            e.printStackTrace();
        }
    }

    private HttpURLConnection connection() throws MalformedURLException, IOException {
        // URL del script PHP
        //URL url = new URL("http://localhost/apiAfip/index.php");
        URL url = new URL("https://afip2.creatingsoft.net/index.php");

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; utf-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        return conn;
    }

    private JSONObject crearJson() throws IOException, SQLException {

        Date currentDate = new Date();

        // Formatea la fecha como "yyyyMMdd"
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = dateFormat.format(currentDate);
        cbteFch = Integer.parseInt(formattedDate);

        //Crear Objetos Json
        //Datos de la factura
        JSONObject data = generarJsonFacturaElectronica();
        //Datos para Autenticar
        JSONObject authentication = generarJsonAutenticacion();

        JSONObject finalJson = new JSONObject();

        //Objeto de prueba
        //afipDatos = objetoPrueba();
        //Combinar Json
        finalJson.put("afipAuth", authentication);
        finalJson.put("afipFactura", data);

        System.out.println(finalJson);
        return finalJson;
    }

    //Obtener datos Json
    public Object[] datosJson(StringBuilder json) {
        //System.out.println(json.toString());
        JSONObject jObj = new JSONObject(json.toString());
        String cae = jObj.getString("CAE");
        String fhCae = jObj.getString("fhCAE");
        String url = jObj.getString("url");
        String base64 = jObj.getString("path");
        String voucher = jObj.getString("voucher");

        System.out.println(url);
        Object[] objs = new Object[5];
        objs[0] = cae;
        objs[1] = fhCae;
        objs[2] = url;
        objs[3] = base64;
        objs[4] = voucher;
        return objs;
    }

    public JSONObject generarJsonFacturaElectronica() {

        JSONObject data = new JSONObject();
        data.put("CantReg", afipDatos.getCantReg());
        data.put("PtoVta", afipDatos.getPtoVta());
        data.put("CbteTipo", afipDatos.getCbteTipo());
        data.put("Concepto", afipDatos.getConcepto());
        data.put("DocTipo", afipDatos.getDocTipo());
        data.put("DocNro", afipDatos.getDocNro());
        data.put("CbteDesde", afipDatos.getCbteDesde());
        data.put("CbteHasta", afipDatos.getCbteHasta());
        //data.put("CbteFch", afipDatos.getCbteFch());
        data.put("CbteFch", afipDatos.getCbteFch());
        data.put("ImpTotal", afipDatos.getImpTotal());
        data.put("ImpTotConc", afipDatos.getImpTotConc());
        data.put("ImpNeto", afipDatos.getImpNeto());
        data.put("ImpOpEx", afipDatos.getImpOpEx());
        data.put("ImpIVA", afipDatos.getImpIVA());
        data.put("ImpTrib", afipDatos.getImpTrib());
        data.put("FchServDesde", JSONObject.NULL);
        data.put("FchServHasta", JSONObject.NULL);
        data.put("FchVtoPago", JSONObject.NULL);
        data.put("MonId", afipDatos.getMonId());
        data.put("MonCotiz", afipDatos.getMonCotiz());
        data.put("Iva", JSONObject.NULL);
        return data;
    }

    public JSONObject generarJsonNotaCredito() {

        JSONObject data = new JSONObject();
        data.put("CantReg", afipDatos.getCantReg());
        data.put("PtoVta", afipDatos.getPtoVta());
        data.put("CbteTipo", afipDatos.getCbteTipo());
        data.put("Concepto", afipDatos.getConcepto());
        data.put("DocTipo", afipDatos.getDocTipo());
        data.put("DocNro", afipDatos.getDocNro());
        data.put("CbteDesde", afipDatos.getCbteDesde());
        data.put("CbteHasta", afipDatos.getCbteHasta());
        data.put("CbteFch", afipDatos.getCbteFch());
        data.put("ImpTotal", afipDatos.getImpTotal());
        data.put("ImpTotConc", afipDatos.getImpTotConc());
        data.put("ImpNeto", afipDatos.getImpNeto());
        data.put("ImpOpEx", afipDatos.getImpOpEx());
        data.put("ImpIVA", afipDatos.getImpIVA());
        data.put("ImpTrib", afipDatos.getImpTrib());
        data.put("FchServDesde", JSONObject.NULL);
        data.put("FchServHasta", JSONObject.NULL);
        data.put("FchVtoPago", JSONObject.NULL);
        data.put("MonId", afipDatos.getMonId());
        data.put("MonCotiz", afipDatos.getMonCotiz());
        data.put("CbtesAsoc", afipDatos.getMonCotiz());
        data.put("Iva", JSONObject.NULL);
        return data;
    }

    public JSONObject generarJsonAutenticacion() throws SQLException {
        //Cargar certificado
        //File fileCert = new File("wsaa_homologacion.pem");
        //byte[] fileContentCert = Files.readAllBytes(fileCert.toPath());
        String encodedCert = CommonMethods.convertBlobToBase64String(configuracion.getCert());

        //Cargar key
        //File fileKey = new File("clave-antonio.key");
        //byte[] fileContentKey = Files.readAllBytes(fileKey.toPath());
        String encodedKey = CommonMethods.convertBlobToBase64String(configuracion.getKey());
        JSONObject authentication = new JSONObject();
        //authentication.put("cuil", 20409378472L);
        authentication.put("cuil", Long.parseLong(configuracion.getCuit()));
        authentication.put("token", encodedCert);
        authentication.put("key", encodedKey);
        return authentication;
    }

    public DatosFactura parsearJson(StringBuilder json) {
        try {
            JSONObject jObj = new JSONObject(json.toString());

            DatosFactura datosFactura = new DatosFactura();
            datosFactura.setCae(jObj.getString("CAE"));
            datosFactura.setFhCae(jObj.getString("fhCAE"));
            datosFactura.setUrl(jObj.getString("url"));
            datosFactura.setBase64(jObj.getString("path"));
            datosFactura.setVoucher(jObj.getString("voucher"));

            return datosFactura;
        } catch (JSONException e) {
            System.err.println("Error al parsear el JSON: " + e.getMessage());
            return null;
        }
    }

    public DatosFactura notaCreditoDatos(StringBuilder json) {
        try {
            JSONObject jObj = new JSONObject(json.toString());

            DatosFactura datosFactura = new DatosFactura();
            datosFactura.setCae(jObj.getString("CAE"));
            datosFactura.setFhCae(jObj.getString("fhCAE"));
            datosFactura.setVoucher(jObj.getString("voucher"));

            return datosFactura;
        } catch (JSONException e) {
            System.err.println("Error al parsear el JSON: " + e.getMessage());
            return null;
        }
    }

    public StringBuilder getResponse() {
        return response;
    }

    public void setAfipDatos(AfipDatos afipDatos) {
        this.afipDatos = afipDatos;
    }

    public void setConfiguracion(Configuracion configuracion) {
        this.configuracion = configuracion;
    }

    private AfipDatos objetoPrueba() {
        AfipDatos ad = new AfipDatos();
        ad.setCantReg(1);
        ad.setPtoVta(1);
        ad.setCbteTipo(6);
        ad.setConcepto(1);
        ad.setDocTipo(99);
        ad.setDocNro(0); // estaba en 0 : 20000000001
        ad.setCbteDesde(1);
        ad.setCbteHasta(1);
        ad.setCbteFch(cbteFch);
        ad.setImpTotal(121);
        ad.setImpTotConc(0);
        ad.setImpNeto(100);
        ad.setImpOpEx(0);
        ad.setImpIVA(21);
        ad.setImpTrib(0);
        //ad.setFchServDesde(null);
        //ad.setFchServHasta(null);
        //ad.setFchVtoPago(null);
        ad.setMonId("PES");
        ad.setMonCotiz(1);
        return ad;
    }
}
