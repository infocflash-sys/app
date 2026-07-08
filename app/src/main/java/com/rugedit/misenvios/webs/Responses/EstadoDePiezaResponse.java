package com.rugedit.misenvios.webs.Responses;

public class EstadoDePiezaResponse {
    private int empresa_id;
    private int cartero_id;
    private int recorrido_id;
    private int pieza_id;
    private int estado_id;
    private String estado;
    private String mensaje;
    private int codigo;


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

    public String getEstado() {return estado;}
    public void setEstado(String estado) {this.estado = estado;}

    public String getMensaje() {return mensaje;}
    public void setMensaje(String mensaje) {this.mensaje = mensaje;}

    public int getCodigo() {return codigo;}
    public void setCodigo(int codigo) {this.codigo = codigo;}

}
