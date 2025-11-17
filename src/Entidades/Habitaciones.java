package Entidades;

public class Habitaciones {
    private int idHabitacion = 0;
    private int numero = 0;
    private String estado = "";
    private int tipoId = 0;

    public Habitaciones(int idHabitacion, int numero, String estado, int tipoId) {
        this.idHabitacion = idHabitacion;
        this.numero = numero;
        this.estado = estado;
        this.tipoId = tipoId;
    }

    public int getIdHabitacion() {
        return idHabitacion;
    }
    public void setIdHabitacion(int idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public int getNumero() {
        return numero;
    }
    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getTipoId() {
        return tipoId;
    }
    public void setTipoId(int tipoId) {
        this.tipoId = tipoId;
    }
    
}
