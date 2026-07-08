package com.rugedit.misenvios.webs.requests;

public class GPSRequest {
    private int empresa_id;
    private int cartero_id;
    private int recorrido_id;

    private double latitude;
    private double longitude;
    private double altitude;
    private double speed;
    private float accuracy;
    private long time;
    private String provider;
    private String fecha_local;
    private double distance;
    private int repeticion;

    public String getRepeticion_fecha() {
        return repeticion_fecha;
    }

    public void setRepeticion_fecha(String repeticion_fecha) {
        this.repeticion_fecha = repeticion_fecha;
    }

    public int getRepeticion() {
        return repeticion;
    }

    public void setRepeticion(int repeticion) {
        this.repeticion = repeticion;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public String getFecha_local() {
        return fecha_local;
    }

    public void setFecha_local(String fecha_local) {
        this.fecha_local = fecha_local;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public float getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(float accuracy) {
        this.accuracy = accuracy;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getAltitude() {
        return altitude;
    }

    public void setAltitude(double altitude) {
        this.altitude = altitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public int getRecorrido_id() {
        return recorrido_id;
    }

    public void setRecorrido_id(int recorrido_id) {
        this.recorrido_id = recorrido_id;
    }

    public int getCartero_id() {
        return cartero_id;
    }

    public void setCartero_id(int cartero_id) {
        this.cartero_id = cartero_id;
    }

    public int getEmpresa_id() {
        return empresa_id;
    }

    public void setEmpresa_id(int empresa_id) {
        this.empresa_id = empresa_id;
    }

    private String repeticion_fecha;



}
