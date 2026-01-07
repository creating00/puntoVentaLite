/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author jonat
 */
public class Conexion {

    public static Firestore db;

    public static void conectarFirebase() {
        try {
            FileInputStream sa = new FileInputStream("creating-e2771.json");
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(sa))
                    .setDatabaseUrl("https://<DATABASE_NAME>.firebaseio.com/")
                    .build();

            FirebaseApp.initializeApp(options);
            db = FirestoreClient.getFirestore();
            System.out.println("Conexion Exitosa");
        } catch (IOException e) {
            System.err.println("Error conexion: " + e.getMessage());
        }

    }

    public static void conectarFirebase2() {
        try {
            List<FirebaseApp> firebaseApps = FirebaseApp.getApps();
            boolean appExists = false;
            for (FirebaseApp app : firebaseApps) {
                if (app.getName().equals(FirebaseApp.DEFAULT_APP_NAME)) {
                    appExists = true;
                    break;
                }
            }

            if (!appExists) {
                FileInputStream sa = new FileInputStream("creating-e2771.json");
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(sa))
                        .setDatabaseUrl("https://<DATABASE_NAME>.firebaseio.com/")
                        .build();

                FirebaseApp.initializeApp(options);
                db = FirestoreClient.getFirestore();
                System.out.println("Conexión exitosa");
            } else {
                System.out.println("La aplicación Firebase ya está inicializada.");
            }
        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }

    }
}
