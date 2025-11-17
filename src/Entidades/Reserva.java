package Entidades;

import java.util.Date;

public class Reserva {
    private int idReserva;
    private int clienteId;
    private int habitacionId;
    private Date fechaIngreso;
    private Date fechaEgreso;
    private String estado;
    private String pago;
    private double monto; // corresponde a 'sena' en la BD
    
    public Reserva(int idReserva, int clienteId, int habitacionId, Date fechaIngreso, Date fechaEgreso, String estado, String pago, double monto) {
        this.idReserva = idReserva;
        this.clienteId = clienteId;
        this.habitacionId = habitacionId;
        this.fechaIngreso = fechaIngreso;
        this.fechaEgreso = fechaEgreso;
        this.estado = estado;
        this.pago = pago;
        this.monto = monto;
    }

    // Getters y Setters
    public String getPago() {
        return pago;
    }
    public void setPago(String pago) {
        this.pago = pago;
    }
    
    public int getIdReserva() {
        return idReserva;
    }
    public void setIdReserva(int idReserva) {
        this.idReserva = idReserva;
    }

    public int getClienteId() {
        return clienteId;
    }
    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public int getHabitacionId() {
        return habitacionId;
    }
    public void setHabitacionId(int habitacionId) {
        this.habitacionId = habitacionId;
    }

    public Date getFechaIngreso() {
        return fechaIngreso;
    }
    public void setFechaIngreso(Date fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public Date getFechaEgreso() {
        return fechaEgreso;
    }
    public void setFechaEgreso(Date fechaEgreso) {
        this.fechaEgreso = fechaEgreso;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getMonto() {
        return monto;
    }
    public void setMonto(double monto) {
        this.monto = monto;
    } 
}
