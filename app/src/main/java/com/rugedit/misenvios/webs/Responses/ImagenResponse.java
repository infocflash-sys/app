package com.rugedit.misenvios.webs.Responses;

public class ImagenResponse {
    private String Codigo;
    private String Mensaje;
    private String EmpresaId;

    public String getEmpresaId() { return EmpresaId; }
    public void setEmpresaId(String empresaId) { EmpresaId = empresaId; }
    public String getCodigo() {
        return Codigo;
    }
    public void setCodigo(String codigo) {
        Codigo = codigo;
    }
    public String getMensaje() {
        return Mensaje;
    }
    public void setMensaje(String mensaje) {
        Mensaje = mensaje;
    }
}
