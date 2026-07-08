package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.BaseDestinatariosResponse;

import java.util.List;

public interface DestinatariosCallback {
    void onSuccess(List<BaseDestinatariosResponse> destinatarios);
    void onError(Throwable t);
}
