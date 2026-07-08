package com.rugedit.misenvios.webs.Responses;

public class CheckFirmaResponse {
    private int codigo;
    private String mensaje;
    private int requiere_firma;

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public int getRequiere_firma() { return requiere_firma; }
    public void setRequiere_firma(int requiere_firma) { this.requiere_firma = requiere_firma; }
}