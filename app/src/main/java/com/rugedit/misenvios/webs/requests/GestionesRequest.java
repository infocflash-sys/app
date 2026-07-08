package com.rugedit.misenvios.webs.requests;

public class GestionesRequest {

    private int id;
    private int empresa_id;
    private int cartero_id;
    private String fecha_creacion;
    private int estado;
    private String fecha_inicio;
    private String fecha_fin;


    private double latitude_inicio;
    private double longitude_inicio;
    private double latitude_fin;
    private double longitude_fin;

    public int getId() {return id;}
    public void setId(int id) {this.id = id;}

    public double getLatitude_inicio() {return latitude_inicio;}
    public void setLatitude_inicio(double latitude_inicio) {this.latitude_inicio = latitude_inicio;}
    public double getLongitude_inicio() {return longitude_inicio;}
    public void setLongitude_inicio(double longitude_inicio) {this.longitude_inicio = longitude_inicio;}
    public double getLatitude_fin() {return latitude_fin;}
    public void setLatitude_fin(double latitude_fin) {this.latitude_fin = latitude_fin;}
    public double getLongitude_fin() {return longitude_fin;}
    public void setLongitude_fin(double longitude_fin) {this.longitude_fin = longitude_fin;}

    public int getEmpresa_id() {return empresa_id;}

    public int getCartero_id() {return cartero_id;}
    public String getFecha_creacion() {return fecha_creacion;}
    public int getEstado() {return estado;}
    public String getFecha_inicio() {return fecha_inicio;}
    public String getFecha_fin() {return fecha_fin;}



    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}
    public void setCartero_id(int cartero_id) {this.cartero_id = cartero_id;}
    public void setEstado(int estado) {this.estado = estado;}
    public void setFecha_creacion(String fecha_creacion) {this.fecha_creacion = fecha_creacion;}
    public void setFecha_inicio(String fecha_inicio) {this.fecha_inicio = fecha_inicio;}
    public void setFecha_fin(String fecha_fin) {this.fecha_fin = fecha_fin;}




}
