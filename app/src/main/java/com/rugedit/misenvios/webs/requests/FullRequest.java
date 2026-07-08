package com.rugedit.misenvios.webs.requests;
import com.google.gson.annotations.SerializedName;

public class FullRequest {
    @SerializedName("cartero_id")
    private int carteroId;
    public int getCarteroId() {return carteroId;}
    public void setCarteroId(int carteroId) {this.carteroId = carteroId;}
}
