package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.FirmaResponse;

public interface FirmaImageCallback {
    void onSuccess(FirmaResponse response);
    void onError(Throwable t);
}