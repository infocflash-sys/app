package com.rugedit.misenvios.webs.Responses.FullResponse;
import com.google.gson.annotations.SerializedName;
public class Recorrido {
    @SerializedName("empresa_id")
    private int empresa_id;
    @SerializedName("id")
    private int id;
    @SerializedName("aceptada")
    private int aceptada;
    @SerializedName("ejecuta_hoy")
    private int ejecuta_hoy;
    @SerializedName("piezas_pendientes")
    private int piezas_pendientes;

    @SerializedName("piezas_totales")
    private int piezas_totales;

    @SerializedName("vencimiento")
    private String vencimiento;




    public int getId() {return id;}
    public void setId(int Id) {this.id = Id;}

    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}

    public int getAceptada() {return aceptada;}
    public void setAceptada(int aceptada) {this.aceptada = aceptada;}

    public int getEjecuta_hoy() {return ejecuta_hoy;}
    public void setEjecuta_hoy(int ejecuta_hoy) {this.ejecuta_hoy = ejecuta_hoy;}

    public int getPiezas_pendientes() {return piezas_pendientes;}
    public void setPiezas_pendientes(int piezas_pendientes) {this.piezas_pendientes = piezas_pendientes;}

    public String getVencimiento() {return vencimiento;}
    public void setVencimiento(String vencimiento) {this.vencimiento = vencimiento;}

    public int getPiezas_totales() {
        return piezas_totales;
    }

    public void setPiezas_totales(int piezas_totales) {
        this.piezas_totales = piezas_totales;
    }
}
