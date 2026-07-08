package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.BaseEstadosResponse;

import java.util.List;

public interface EstadosCallback {
    void onSuccess(List<BaseEstadosResponse> estados);
    void onError(Throwable t);
}
