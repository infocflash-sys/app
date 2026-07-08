package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import java.util.List;

public interface RutasCallback {
    void onSuccess(List<Recorrido> rutas);
    void onError(Throwable t);
}
