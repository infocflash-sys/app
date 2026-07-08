package com.rugedit.misenvios.webs.Responses;

public class PiezasResponse {
    private int id;
    private String BarcodeExterno;
    private String Destinatario;
    private String Domicilio;
    private String CodigoPostal;
    private String Localidad;
    private String DatosVariosUno;
    private String Latitud;
    private String Longitud;
    private String Estado;
    private int EstadoId;
    private int TipoDeEstadoId;
    private int OrdenDeRecorrido;
    private int GeoCodificado;
    private String Cliente;
    private String MailDestinatario;
    private String CelularDestinatario;
    private int Recorrido;


    private int OmitirGestion;

    private int OmitirOrden;
    private int OmitirUbicacion;

    public int getOmitirOrden() {
        return OmitirOrden;
    }

    public void setOmitirOrden(int omitirOrden) {
        OmitirOrden = omitirOrden;
    }

    public int getOmitirUbicacion() {
        return OmitirUbicacion;
    }

    public void setOmitirUbicacion(int omitirUbicacion) {
        OmitirUbicacion = omitirUbicacion;
    }



    public int getOmitirGestion() {
        return OmitirGestion;
    }

    public void setOmitirGestion(int omitirGestion) {
        OmitirGestion = omitirGestion;
    }

    private String EmpresaId;
    public String getEmpresaId() { return EmpresaId; }
    public void setEmpresaId(String empresaId) { EmpresaId = empresaId; }


    public int getRecorrido() {
        return Recorrido;
    }
    public void setRecorrido(int recorrido) {
        Recorrido = recorrido;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getBarcodeExterno() {
        return BarcodeExterno;
    }
    public void setBarcodeExterno(String barcodeExterno) {
        BarcodeExterno = barcodeExterno;
    }
    public String getDestinatario() {
        return Destinatario;
    }
    public void setDestinatario(String destinatario) {
        Destinatario = destinatario;
    }
    public String getDomicilio() {
        return Domicilio;
    }
    public void setDomicilio(String domicilio) {
        Domicilio = domicilio;
    }
    public String getCodigoPostal() {
        return CodigoPostal;
    }
    public void setCodigoPostal(String codigoPostal) {
        CodigoPostal = codigoPostal;
    }
    public String getLocalidad() {
        return Localidad;
    }
    public void setLocalidad(String localidad) {
        Localidad = localidad;
    }
    public String getDatosVariosUno() {
        return DatosVariosUno;
    }
    public void setDatosVariosUno(String datosVariosUno) {
        DatosVariosUno = datosVariosUno;
    }
    public String getLatitud() {
        return Latitud;
    }
    public void setLatitud(String latitud) {
        Latitud = latitud;
    }
    public String getLongitud() {
        return Longitud;
    }
    public void setLongitud(String longitud) {
        Longitud = longitud;
    }
    public String getEstado() {
        return Estado;
    }
    public void setEstado(String estado) {
        Estado = estado;
    }
    public int getEstadoId() {
        return EstadoId;
    }
    public void setEstadoId(int estadoId) {
        EstadoId = estadoId;
    }
    public int getTipoDeEstadoId() {
        return TipoDeEstadoId;
    }
    public void setTipoDeEstadoId(int tipoDeEstadoId) {
        TipoDeEstadoId = tipoDeEstadoId;
    }
    public int getOrdenDeRecorrido() {
        return OrdenDeRecorrido;
    }
    public void setOrdenDeRecorrido(int ordenDeRecorrido) {
        OrdenDeRecorrido = ordenDeRecorrido;
    }
    public int getGeoCodificado() {
        return GeoCodificado;
    }
    public void setGeoCodificado(int geoCodificado) {
        GeoCodificado = geoCodificado;
    }
    public String getCliente() {
        return Cliente;
    }
    public void setCliente(String cliente) {
        Cliente = cliente;
    }
    public String getMailDestinatario() {
        return MailDestinatario;
    }
    public void setMailDestinatario(String mailDestinatario) {
        MailDestinatario = mailDestinatario;
    }
    public String getCelularDestinatario() {
        return CelularDestinatario;
    }
    public void setCelularDestinatario(String celularDestinatario) {
        CelularDestinatario = celularDestinatario;
    }
}
