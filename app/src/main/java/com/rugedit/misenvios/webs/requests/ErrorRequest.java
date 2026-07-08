package com.rugedit.misenvios.webs.requests;

import org.json.JSONObject;

public class ErrorRequest {
    private String Error;
    private JSONObject info;

    public JSONObject getInfo() {
        return info;
    }

    public void setInfo(JSONObject info) {
        this.info = info;
    }


    public String getError() { return Error; }
    public void setError(String error) { Error = error; }
}
