package com.rugedit.misenvios.model;

public class LastGPS {
    double latitude;
    double longitude;
    double altitude;
    double speed;
    double accuracy;
    double time;

    String provider;
    public LastGPS(double latitude, double longitude, double altitude, double speed, double accuracy, double time){
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.speed = speed;
        this.accuracy = accuracy;
        this.time = time;
    }
    public String getProvider() {return provider;}
    public void setProvider(String provider) {this.provider = provider;}

    public double getTime() {return time;}
    public void setTime(double time) {this.time = time;}

    public double getAccuracy() {return accuracy;}
    public void setAccuracy(double accuracy) {this.accuracy = accuracy;}

    public double getSpeed() {return speed;}
    public void setSpeed(double speed) {this.speed = speed;}

    public double getAltitude() {return altitude;}
    public void setAltitude(double altitude) {this.altitude = altitude;}

    public double getLongitude() {return longitude;}
    public void setLongitude(double longitude) {this.longitude = longitude;}

    public double getLatitude() {return latitude;}
    public void setLatitude(double latitude) {this.latitude = latitude;}
}
