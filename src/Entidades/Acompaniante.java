package Entidades;

public class Acompaniante {
   private int idAcompaniante;
    private String nombre;
    private String apellido;
    private String dni;
    private int idCliente; // FK hacia CLIENTES
    private boolean activo; // Para baja lógica 
    
    // === Constructor ===
    public Acompaniante(int idAcompaniante, String nombre, String apellido, String dni, int idCliente) {
        this.idAcompaniante = idAcompaniante;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.idCliente = idCliente;
        this.activo = true; // Por defecto activo
    }
    
    // === Getters y Setters ===
    public int getIdAcompaniante() { return idAcompaniante; }
    public void setIdAcompaniante(int idAcompaniante) { this.idAcompaniante = idAcompaniante; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    
    public int getidCliente() { return idCliente; }
    public void setidCliente(int iDCliente) { this.idCliente = iDCliente; }
}
