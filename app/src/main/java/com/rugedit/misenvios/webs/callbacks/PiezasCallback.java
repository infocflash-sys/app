package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;

import java.util.List;

public interface PiezasCallback {
    void onSuccess(List<Pieza> response);
    void onError(Throwable t);
}
