package com.rugedit.misenvios.webs.requests;

public class EstadoDePiezaRequest {
    private int empresa_id;
    private int cartero_id;
    private int recorrido_id;
    private int pieza_id;
    private int estado_id;
    private String foto;
    private String vinculo;
    private String dni;
    private String recibio;
    ///////////////////////////////////////////////////////////////////////////////////
    private double latitude;
    private double longitude;
    private double altitude;
    private double speed;
    private double accuracy;
    private double time;


    private String provider;
    private String firma;




    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}

    public int getCartero_id() {return cartero_id;}
    public void setCartero_id(int cartero_id) {this.cartero_id = cartero_id;}

    public int getRecorrido_id() {return recorrido_id;}
    public void setRecorrido_id(int recorrido_id) {this.recorrido_id = recorrido_id;}

    public int getPieza_id() {return pieza_id;}
    public void setPieza_id(int pieza_id) {this.pieza_id = pieza_id;}

    public int getEstado_id() {return estado_id;}
    public void setEstado_id(int estado_id) {this.estado_id = estado_id;}

    public String getFoto() {return foto;}
    public void setFoto(String foto) {this.foto = foto;}

    public String getVinculo() {return vinculo;}
    public void setVinculo(String vinculo) {this.vinculo = vinculo;}

    public String getDni() {return dni;}
    public void setDni(String dni) {this.dni = dni;}

    public String getRecibio() {return recibio;}
    public void setRecibio(String recibio) {this.recibio = recibio;}


    ///////////////////////////////////////////////////////////////////////////////////
    public double getLatitude() {return latitude;}
    public void setLatitude(double latitude) {this.latitude = latitude;}

    public double getLongitude() {return longitude;}
    public void setLongitude(double longitude) {this.longitude = longitude;}

    public double getAltitude() {return altitude;}
    public void setAltitude(double altitude) {this.altitude = altitude;}

    public double getSpeed() {return speed;}
    public void setSpeed(double speed) {this.speed = speed;}

    public double getAccuracy() {return accuracy;}
    public void setAccuracy(double accuracy) {this.accuracy = accuracy;}

    public double getTime() {return time;}
    public void setTime(double time) {this.time = time;}

    public String getProvider() {return provider;}
    public void setProvider(String provider) {this.provider = provider;}

    public String getFirma() {return firma;}
    public void setFirma(String firma) {this.firma = firma;}
}