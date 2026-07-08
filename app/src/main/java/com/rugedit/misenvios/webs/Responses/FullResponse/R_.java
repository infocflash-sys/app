package com.rugedit.misenvios.webs.Responses.FullResponse;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Representa la respuesta completa de la API para un usuario.
 * Contiene listas de recorridos, piezas y datos del usuario.
 */
public class R_ {

    @SerializedName("r_recorridos")
    private List<Recorrido> recorridos;

    @SerializedName("r_piezas")
    private List<Pieza> piezas;

    @SerializedName("r_usuarios")
    private List<Usuario> usuarios;

    // --- Getters y Setters ---

    public List<Recorrido> getRecorridos() {
        return recorridos;
    }

    public void setRecorridos(List<Recorrido> recorridos) {
        this.recorridos = recorridos;
    }

    public List<Pieza> getPiezas() {
        return piezas;
    }

    public void setPiezas(List<Pieza> piezas) {
        this.piezas = piezas;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }
}
