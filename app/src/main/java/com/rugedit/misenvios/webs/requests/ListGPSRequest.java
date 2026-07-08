package com.rugedit.misenvios.webs.requests;

import java.util.List;

public class ListGPSRequest {
    public List<GPSRequest> getListGPSRequest() {
        return listGPSRequest;
    }

    public void setListGPSRequest(List<GPSRequest> listGPSRequest) {
        this.listGPSRequest = listGPSRequest;
    }

    List<GPSRequest> listGPSRequest;

}
