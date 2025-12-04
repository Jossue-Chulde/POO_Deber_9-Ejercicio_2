import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;

public class AutenticacionOTP implements Autenticable, MultiFactor, Auditable{
    // Atributos
    private String usuario;
    private String password;
    private String codigoOTP;
    private int intentos;
    private boolean sesionActiva;
    public boolean credencialesValidadas;
    private List<String> historial;

    // Constructor
    public AutenticacionOTP(String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
        this.historial = new ArrayList<>();
        this.intentos = 3;
        this.credencialesValidadas = false;
    }

    // Metodos
    @Override
    public String generarCodigoVerificacion() {
        // Genera número aleatorio de 6 dígitos
        codigoOTP = String.format("%06d", (int)(Math.random() * 1000000));
        intentos = 3;
        System.out.println("Código OTP generado: " + codigoOTP);
        System.out.println("Código enviado por SMS");
        System.out.println("Ingresando código: "+codigoOTP);
        return codigoOTP;
    }

    @Override
    public boolean verificarCodigo(String codigo) {
        if (codigoOTP != null && codigoOTP.equals(codigo)) {
            System.out.println("✓ Código verificado correctamente");
            System.out.println("✓ Autenticación OTP exitosa");
            sesionActiva = true;
            registrarIntento(usuario, true, "OTP");
            return true;
        } else {
            intentos --;
            System.out.println("✗ Código incorrecto - Intentos restantes: " + intentos);
            return false;
        }
    }

    @Override
    public int intentosRestantes() {
        return intentos;
    }

    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        registrarIntento(usuario, exitoso, "");
    }

    public void registrarIntento(String usuario, boolean exitoso, String tipo) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        if (exitoso) {
            if (tipo.equals("OTP")) {
                System.out.println("[AUDIT] Intento exitoso: " + usuario + " (OTP) - " + timestamp);
            } else {
                System.out.println("[AUDIT] Intento exitoso: " + usuario + " - " + timestamp);
            }
        } else {
            System.out.println("[AUDIT] Intento fallido: " + usuario + " - " + timestamp);
        }

        historial.add("[" + timestamp + "] " + (tipo.isEmpty() ? "ACCESO" : tipo + " EXITOSO"));
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        return historial;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) {
        System.out.println("Usuario: "+usuario+" / Password: "+credencial);
        if(this.usuario.equals(usuario) && this.password.equals(credencial)){
            System.out.println("✓ Autenticación exitosa");
            credencialesValidadas = true;
            return true;
        }
        return false;
    }

    @Override
    public void cerrarSesion() {
        sesionActiva = false;
        credencialesValidadas = false;
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }
}
