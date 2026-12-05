/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bitacora;

import java.time.LocalDateTime;

/**
 *
 * @author edgar
 */
public class Bitacora {
    private int id=0;
    // Evento poner LOGGIN, LOGOUT, ENVIO_MENSAJE, 
    private String evento;
    private LocalDateTime fecha;
    private String usuario;

    public Bitacora(String evento, LocalDateTime fecha, String usuario) {
        this.id=id+1;
        this.evento = evento;
        this.fecha = fecha;
        this.usuario = usuario;
    }

    public Bitacora() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return  id + ". Evento:" + evento + ", Usuario=" + usuario + ", Fecha=" + fecha ;
    }
    
    
    
}
