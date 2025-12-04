// Ejercicio 2: Sistema de Autenticación Multi-Factor

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== SISTEMA DE AUTENTICACIÓN ===");
        System.out.println("--- Autenticación Básica ---");
        AutenticacionBasica admin = new AutenticacionBasica("admin", "admin123");

        // Login básico exitoso
        admin.autenticar("admin", "admin123");
        System.out.println();
        // Login básico fallido
        admin.autenticar("admin", "wrongpass");

        // Login con OTP (generar código, verificar)
        System.out.println("\n--- Autenticación OTP ---");
        AutenticacionOTP juan = new AutenticacionOTP("juan.gonzalez", "secure456");
        juan.autenticar("juan.gonzalez", "secure456");
        String codigoGenerado = juan.generarCodigoVerificacion();
        juan.verificarCodigo(codigoGenerado);

        // Login biométrico con huella
        System.out.println("\n--- Autenticación Biométrica ---");
        AutenticacionBiometrica maria = new AutenticacionBiometrica("maria.lopez", "huella_valida");
        maria.autenticar("maria.lopez", "huella_valida");

        // Mostrar historial de intentos
        admin.mostrarHistorial();

        // Intentar login después de 3 fallos (bloqueo)
        System.out.println("\n--- Prueba de Bloqueo ---");
        AutenticacionBasica usuarioBloqueo = new AutenticacionBasica("testuser", "password123");
        usuarioBloqueo.simularBloqueo();
    }
}