import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;

public class AutenticacionBiometrica implements Autenticable, Auditable{
    // Atributos
    private String usuario;
    private String huellaDactilar;
    private boolean reconocimientoFacial;
    private boolean sesionActiva;
    private List<String> historial;

    // Constructor
    public AutenticacionBiometrica(String usuario, String huellaDactilar) {
        this.usuario = usuario;
        this.huellaDactilar = huellaDactilar;
        this.reconocimientoFacial = reconocimientoFacial;
        this.historial = new ArrayList<>();
    }

    // Metodos
    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        registrarIntento(usuario, exitoso, "");
    }

    public void registrarIntento(String usuario, boolean exitoso, String tipo) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        if (exitoso) {
            System.out.println("[AUDIT] Intento exitoso: " + usuario + " (Biométrica/Alta) - " + timestamp);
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
        System.out.println("Usuario: "+usuario);
        System.out.println("Escaneando huella dactilar...");
        if(this.usuario.equals(usuario) && this.huellaDactilar.equals(credencial)){
            System.out.println("✓ Huella verificada - Confianza: ALTA");
            System.out.println("✓ Autenticación biométrica exitosa");
            sesionActiva = true;
            registrarIntento(usuario, true);
            return true;
        }
        return false;
    }

    @Override
    public void cerrarSesion() {
        sesionActiva = false;
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }
}
