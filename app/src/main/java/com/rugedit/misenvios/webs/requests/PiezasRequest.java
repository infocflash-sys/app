package com.rugedit.misenvios.webs.requests;

public class PiezasRequest {
    private int cartero_id;
    private int empresa_id;
    private int recorrido;
    public int getRecorrido() {return recorrido;}
    public void setRecorrido(int recorrido) {this.recorrido = recorrido;}

    public int getCartero_id() {return cartero_id;}
    public void setCartero_id(int cartero_id) {this.cartero_id = cartero_id;}

    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}
}
