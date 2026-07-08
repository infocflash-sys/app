package com.rugedit.misenvios.webs.Responses;

public class VersionesResponse {
    private int version_actual;
    private int view_mostrar;
    private String view_mensaje_texto;
    private String view_mensaje_color;
    private int boton_mostrar;
    private String boton_mensaje;
    private int empresas_numero;
    private String apk;

    public int get_version_actual() {return version_actual;}
    public int get_view_mostrar() {return view_mostrar;}
    public String get_view_mensaje_texto() {return view_mensaje_texto;}
    public String get_view_mensaje_color() {return view_mensaje_color;}
    public int get_boton_mostrar() {return boton_mostrar;}
    public String get_boton_mensaje() {return boton_mensaje;}
    public int get_empresas_numero() {return empresas_numero;}
    public String get_apk() {return apk;}

    public void set_version_actual(int version_actual) {this.version_actual = version_actual;}
    public void set_view_mostrar(int view_mostrar) {this.view_mostrar = view_mostrar;}
    public void set_view_mensaje_texto(String view_mensaje_texto) {this.view_mensaje_texto = view_mensaje_texto;}
    public void set_view_mensaje_color(String view_mensaje_color) {this.view_mensaje_color = view_mensaje_color;}
    public void set_boton_mostrar(int boton_mostrar) {this.boton_mostrar = boton_mostrar;}
    public void set_boton_mensaje(String boton_mensaje) {this.boton_mensaje = boton_mensaje;}
    public void set_empresas_numero(int empresas_numero) {this.empresas_numero = empresas_numero;}
    public void set_apk(String apk) {this.apk = apk;}


}
