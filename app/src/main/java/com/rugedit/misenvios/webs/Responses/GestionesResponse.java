package com.rugedit.misenvios.webs.Responses;

public class GestionesResponse {
    private int Codigo;
    private String Mensaje;
    private int Estado;

    public int getCodigo() {
        return Codigo;
    }
    public void setCodigo(int codigo) {
        Codigo = codigo;
    }
    public String getMensaje() {
        return Mensaje;
    }
    public void setMensaje(String mensaje) {
        Mensaje = mensaje;
    }

    public int getEstado() {return Estado;}
    public void setEstado(int estado) {Estado = estado;}
}
