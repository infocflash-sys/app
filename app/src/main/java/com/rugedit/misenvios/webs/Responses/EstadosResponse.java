package com.rugedit.misenvios.webs.Responses;

public class EstadosResponse {
    private String Codigo;
    private String Mensaje;
    private String PiezaAndroidid;
    private String EmpresaId;

    public String getEmpresaId() { return EmpresaId; }
    public void setEmpresaId(String empresaId) { EmpresaId = empresaId; }

    public String getPiezaAndroidid() {
        return PiezaAndroidid;
    }

    public void setPiezaAndroidid(String piezaAndroidid) {
        PiezaAndroidid = piezaAndroidid;
    }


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
