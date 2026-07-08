package com.rugedit.misenvios.webs.Responses.FullResponse;
import com.google.gson.annotations.SerializedName;
public class Pieza {
    @SerializedName("empresa_id")
    private int empresa_id;
    @SerializedName("user_id")
    private int user_id;
    @SerializedName("recorrido_id")
    private int recorrido_id;
    @SerializedName("id")
    private int id;
    @SerializedName("estado_id")
    private int estado_id;
    @SerializedName("estado_nombre")
    private String estado_nombre;
    @SerializedName("latitud")
    private String latitud;
    @SerializedName("longitud")
    private String longitud;
    @SerializedName("destinatario")
    private String destinatario;
    @SerializedName("domicilio")
    private String domicilio;
    @SerializedName("codigo_postal")
    private String codigo_postal;
    @SerializedName("localidad")
    private String localidad;
    @SerializedName("mail_dest")
    private String mail_dest;
    @SerializedName("celular_dest")
    private String celular_dest;
    @SerializedName("orden_de_recorrido")
    private int orden_de_recorrido;
    @SerializedName("omitir_gestion")
    private int omitir_gestion;
    @SerializedName("omitir_orden")
    private int omitir_orden;
    @SerializedName("omitir_ubicacion")
    private int omitir_ubicacion;





    public int getId() {return id;}
    public void setId(int Id) {this.id = Id;}

    public int getOmitir_gestion() {return omitir_gestion;}
    public void setOmitir_gestion(int omitir_gestion) {this.omitir_gestion = omitir_gestion;}

    public int getEmpresa_id() {return empresa_id;}
    public void setEmpresa_id(int empresa_id) {this.empresa_id = empresa_id;}

    public int getRecorrido_id() {return recorrido_id;}
    public void setRecorrido_id(int recorrido_id) {this.recorrido_id = recorrido_id;}

    public String getDestinatario() {return destinatario;}
    public void setDestinatario(String destinatario) {this.destinatario = destinatario;}

    public String getDomicilio() {return domicilio;}
    public void setDomicilio(String domicilio) {this.domicilio = domicilio;}

    public String getCodigo_postal() {return codigo_postal;}
    public void setCodigo_postal(String codigo_postal) {this.codigo_postal = codigo_postal;}

    public String getLocalidad() {return localidad;}
    public void setLocalidad(String localidad) {this.localidad = localidad;}

    public String getMail_dest() {return mail_dest;}
    public void setMail_dest(String mail_dest) {this.mail_dest = mail_dest;}

    public String getCelular_dest() {return celular_dest;}
    public void setCelular_dest(String celular_dest) {this.celular_dest = celular_dest;}

    public int getOrden_de_recorrido() {return orden_de_recorrido;}
    public void setOrden_de_recorrido(int orden_de_recorrido) {this.orden_de_recorrido = orden_de_recorrido;}

    public int getUser_id() {return user_id;}
    public void setUser_id(int user_id) {this.user_id = user_id;}

    public int getEstado_id() {return estado_id;}
    public void setEstado_id(int estado_id) {this.estado_id = estado_id;}

    public String getEstado_nombre() {return estado_nombre;}
    public void setEstado_nombre(String estado_nombre) {this.estado_nombre = estado_nombre;}

    public String getLatitud() {return latitud;}
    public void setLatitud(String latitud) {this.latitud = latitud;}

    public String getLongitud() {return longitud;}
    public void setLongitud(String longitud) {this.longitud = longitud;}

    public int getOmitir_orden() {return omitir_orden;}
    public void setOmitir_orden(int omitir_orden) {this.omitir_orden = omitir_orden;}

    public int getOmitir_ubicacion() {return omitir_ubicacion;}
    public void setOmitir_ubicacion(int omitir_ubicacion) {this.omitir_ubicacion = omitir_ubicacion;}

}

