import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;

public class AutenticacionBasica implements Autenticable, Auditable {
    // Atributos
    private String usuario;
    private String password;
    private boolean sesionActiva;
    private int intentos;
    private List<String> historial;

    // Constructor
    public AutenticacionBasica(String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
        this.historial = new ArrayList<>();
    }

    // Metodos
    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        registrarIntento(usuario, exitoso, "");
    }

    public void registrarIntento(String usuario, boolean exitoso, String tipoEvento) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String registroAudit = "[AUDIT] " +
                (exitoso ? "Intento exitoso: " : "Intento fallido: ") +
                usuario + " - " + timestamp;
        historial.add(registroAudit);

        if (exitoso) {
            historial.add("[" + timestamp + "] LOGIN EXITOSO");
        } else if (intentos < 3) {
            historial.add("[" + timestamp + "] LOGIN FALLIDO");
        }

        if (exitoso) {
            System.out.println(registroAudit);
        } else {
            if (intentos >= 3) {
                System.out.println("[AUDIT] BLOQUEO DE CUENTA: " + usuario + " - " + timestamp);
            } else {
                System.out.println(registroAudit);
            }
        }

        if (!tipoEvento.isEmpty()) {
            historial.add("[" + timestamp + "] " + tipoEvento);
        }
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        List<String> resultado = new ArrayList<>();
        for (String registro : historial) {
            if (registro.contains(usuario)) {
                resultado.add(registro);
            }
        }
        return resultado;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) {
        System.out.println("Usuario: "+usuario+" / Password: "+credencial);
        if(this.usuario.equals(usuario) && this.password.equals(credencial)){
            System.out.println("✓ Autenticación exitosa");
            sesionActiva = true;
            intentos = 0;
            registrarIntento(usuario, true);
            return true;
        }else {
            System.out.println("✗ Autenticación fallida");
            intentos ++;
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            historial.add("[" + timestamp + "] LOGIN FALLIDO");
            if(intentos >= 3){
                System.out.println("CUENTA BLOQUEADA - Contacte al administrador");
            }
            registrarIntento(usuario, false);
            return false;
        }
    }

    @Override
    public void cerrarSesion() {
        if(sesionActiva){
            sesionActiva = false;
            System.out.println("Sesión Cerrada para: "+usuario);
        }
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }

    public void mostrarHistorial() {
        System.out.println("\n--- Historial de Usuario: " + usuario + " ---");
        for (String registro : historial) {
            if (registro.contains("[AUDIT]")) {
                String timestamp = registro.substring(registro.lastIndexOf(" - ") + 3);
                String tipo = registro.contains("exitoso") ? "LOGIN EXITOSO" : "LOGIN FALLIDO";
                System.out.println("[" + timestamp + "] " + tipo);
            }
        }
    }

    public void simularBloqueo() {
        intentos = 0;
        for (int i = 1; i <= 3; i++) {
            System.out.println("Intento " + i + ": ✗ Fallido - Intentos restantes: " + (3 - i));
            intentos++;
        }
        System.out.println("CUENTA BLOQUEADA - Contacte al administrador");
        intentos = 3;
    }
}
