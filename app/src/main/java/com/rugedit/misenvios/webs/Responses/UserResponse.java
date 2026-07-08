package com.rugedit.misenvios.webs.Responses;

public class UserResponse {
    private int id;
    private String api_token;
    private String sucursal_id;
    private String apellido_nombre;
    private String cartero_tipo_id;
    private String email;
    private String password;
    private int EmpresaId;

    public int getEmpresaId() { return EmpresaId; }

    public void setEmpresaId(int empresaId) { EmpresaId = empresaId; }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getApi_token() {
        return api_token;
    }

    public void setApi_token(String api_token) {
        this.api_token = api_token;
    }

    public String getSucursal_id() {
        return sucursal_id;
    }

    public void setSucursal_id(String sucursal_id) {
        this.sucursal_id = sucursal_id;
    }

    public String getApellido_nombre() {
        return apellido_nombre;
    }

    public void setApellido_nombre(String apellido_nombre) {
        this.apellido_nombre = apellido_nombre;
    }

    public String getCartero_tipo_id() {
        return cartero_tipo_id;
    }

    public void setCartero_tipo_id(String cartero_tipo_id) {
        this.cartero_tipo_id = cartero_tipo_id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
