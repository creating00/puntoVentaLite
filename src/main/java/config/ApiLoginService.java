package config;

import java.io.*;
import java.net.*;
import javax.swing.JOptionPane;
import org.json.JSONObject;

public class ApiLoginService {

    private static final String LOGIN_URL = "https://api-login.creatingsoft.net/login.php";

    public boolean login(String usuario, String password) {
        try {
            // Construimos JSON
            JSONObject json = new JSONObject();
            json.put("username", usuario);
            json.put("password", password);

            // Conexión
            URL url = new URL(LOGIN_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setDoOutput(true);

            // Enviamos JSON
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = json.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Leemos respuesta
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "utf-8")
            );

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line.trim());
            }

            // Parseamos JSON
            JSONObject respJson = new JSONObject(response.toString());

            // Debug
            System.out.println("Respuesta API: " + respJson.toString());

            // Validamos
            if (respJson.has("status") && respJson.getString("status").equals("success")) {
                return true;
            } else {
                String msg = respJson.optString("message", "Error en login");
                JOptionPane.showMessageDialog(null, msg, "Login API", JOptionPane.ERROR_MESSAGE);
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error de conexión con el servidor", "Login API", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
