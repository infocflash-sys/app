package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.CheckFirmaResponse;

public interface CheckFirmaCallback {
    void onSuccess(CheckFirmaResponse response);
    void onError(Throwable t);
}