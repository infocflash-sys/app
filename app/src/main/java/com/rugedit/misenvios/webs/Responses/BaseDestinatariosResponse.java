package com.rugedit.misenvios.webs.Responses;

public class BaseDestinatariosResponse {
    private int destinatario_id;
    private String nombre;
    private int empresa_id;
    private String fecha_local;

    public int get_destinatario_id() {return destinatario_id;}
    public String get_nombre() {return nombre;}
    public int get_empresa_id() {return empresa_id;}
    public String get_fecha_local() {return fecha_local;}

    public void set_destinatario_id(int destinatario_id) {this.destinatario_id = destinatario_id;}
    public void set_nombre(String nombre) {this.nombre = nombre;}
    public void set_empresa_id(int empresa_id) {this.empresa_id = empresa_id;}
    public void set_fecha_local(String fecha_local) {this.fecha_local = fecha_local;}


}
