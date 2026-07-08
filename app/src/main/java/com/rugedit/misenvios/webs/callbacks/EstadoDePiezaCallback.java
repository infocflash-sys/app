package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.EstadoDePiezaResponse;

import java.util.List;

public interface EstadoDePiezaCallback {
    void onSuccess(List<EstadoDePiezaResponse> response);
    void onError(Throwable t);
}
