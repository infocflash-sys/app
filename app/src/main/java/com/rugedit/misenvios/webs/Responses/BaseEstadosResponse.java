package com.rugedit.misenvios.webs.Responses;

public class BaseEstadosResponse{
    private int estado_id;
    private String estado_nombre;
    private int estado_requiere_foto;
    private int estado_requiere_destinatario;

    private int empresa_id;


    public int get_estado_id() {return estado_id;}
    public void set_estado_id(int estado_id) {this.estado_id = estado_id;}
    public String get_estado_nombre() {return estado_nombre;}
    public void set_estado_nombre(String estado_nombre) {this.estado_nombre = estado_nombre;}
    public int get_estado_requiere_foto() {return estado_requiere_foto;}
    public void set_estado_requiere_foto(int estado_requiere_foto) {this.estado_requiere_foto = estado_requiere_foto;}
    public int get_empresa_id() {return empresa_id;}
    public void set_empresa_id(int empresa_id) {this.empresa_id = empresa_id;}


    public int getEstado_requiere_destinatario() {
        return estado_requiere_destinatario;
    }

    public void setEstado_requiere_destinatario(int estado_requiere_destinatario) {
        this.estado_requiere_destinatario = estado_requiere_destinatario;
    }
}
