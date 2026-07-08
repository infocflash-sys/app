package com.rugedit.misenvios.webs.Responses.FullResponse;
import com.google.gson.annotations.SerializedName;

/**
 * Representa un objeto de Usuario individual.
 */
public class Usuario {
    @SerializedName("id")
    private int id;
    @SerializedName("api_token")
    private String api_token;
    @SerializedName("apellido_nombre")
    private String apellido_nombre;
    @SerializedName("email")
    private String email;
    @SerializedName("password")
    private String password;
    @SerializedName("empresa_id")
    private int empresa_id;


    public int getId() {return id;}
    public void setId(int Id) {this.id = Id;}

    public String getApi_token() {return api_token;}
    public void setApi_token(String api_token) {this.api_token = api_token;}

    public String getApellido_nombre() {return apellido_nombre;}
    public void setApellido_nombre(String apellido_nombre) {this.apellido_nombre = apellido_nombre;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}

    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int Empresa_id) {empresa_id = Empresa_id;}
}
