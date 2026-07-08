package com.rugedit.misenvios.webs.requests;

public class ByRutaRequest {
    private int Ruta;
    private int empresa_id;

    public int getRuta() {
        return Ruta;
    }
    public void setRuta(int ruta) {
        Ruta = ruta;
    }

    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}
}
