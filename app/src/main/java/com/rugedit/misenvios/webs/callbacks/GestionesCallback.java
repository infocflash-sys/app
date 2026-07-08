package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.GestionesResponse;

import java.util.List;

public interface GestionesCallback {
    void onSuccess(List<GestionesResponse> gestiones);
    void onError(Throwable t);
}
