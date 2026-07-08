// src/main/java/com/rugedit/misenvios/model/Estado.java
package com.rugedit.misenvios.model;

public class Estado {
    private int empresa_id;
    private int id;
    private String nombre;
    private int requiere_foto;
    private int requiere_destinatario;


    public Estado(int empresa_id,int id, String nombre, int requiere_foto, int requiere_destinatario) {
        this.empresa_id = empresa_id;
        this.id = id;
        this.nombre = nombre;
        this.requiere_foto = requiere_foto;
        this.requiere_destinatario = requiere_destinatario;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    // ¡MUY IMPORTANTE!
    // El Spinner usa este método para saber qué texto mostrar en la lista.
    @Override
    public String toString() {
        return nombre;
    }

    public int getEmpresa_id() {
        return empresa_id;
    }

    public void setEmpresa_id(int empresa_id) {
        this.empresa_id = empresa_id;
    }

    public int getRequiere_foto() {
        return requiere_foto;
    }

    public void setRequiere_foto(int requiere_foto) {
        this.requiere_foto = requiere_foto;
    }

    public int getRequiere_destinatario() {
        return requiere_destinatario;
    }

    public void setRequiere_destinatario(int requiere_destinatario) {
        this.requiere_destinatario = requiere_destinatario;
    }
}
