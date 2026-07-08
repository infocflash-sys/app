package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.ErrorResponse;

import java.util.List;

public interface ErrorCallback {
    void onSuccess(ErrorResponse response);
    void onError(Throwable t);
}
