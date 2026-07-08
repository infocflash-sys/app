package com.rugedit.misenvios.webs.requests;

public class ByRutaEmpresaRequest {
    private int recorrido_id;
    private int empresa_id;
    private int cartero_id;


    public int getRecorrido_id() {return recorrido_id;}
    public void setRecorrido_id(int recorrido_id) {this.recorrido_id = recorrido_id;}

    public int getEmpresa_id() {return empresa_id;}

    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}

    public int getCartero_id() {return cartero_id;
    }
    public void setCartero_id(int cartero_id) {this.cartero_id = cartero_id;}
}
