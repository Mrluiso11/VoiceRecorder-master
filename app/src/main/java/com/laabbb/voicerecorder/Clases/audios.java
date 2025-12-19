package com.laabbb.voicerecorder.Clases;

import java.util.Date;

public class audios {
    private String nombre;
    private Date fecha;
    private String duracion;
    private String hora;
    private String filePath;
    public audios() {
    }

    public audios(String nombre, Date fecha, String duracion, String hora, String filePath) {
        this.nombre = nombre;
        this.fecha = fecha;
        this.duracion = duracion;
        this.hora = hora;
        this.filePath = filePath;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
