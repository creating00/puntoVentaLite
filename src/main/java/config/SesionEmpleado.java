/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

/**
 *
 * @author jonat
 */
import model.Empleado;

public class SesionEmpleado {

    private static Empleado empleado;

    private SesionEmpleado() {
        // evita instancias
    }

    public static void setEmpleado(Empleado e) {
        empleado = e;
    }

    public static Empleado getEmpleado() {
        return empleado;
    }

    public static boolean isActiva() {
        return empleado != null;
    }

    public static void cerrar() {
        empleado = null;
    }
}