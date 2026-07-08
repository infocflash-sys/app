package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.ImagenResponse;

import java.util.List;

public interface ImagenCallback {
    void onSuccess(List<ImagenResponse> version);
    void onError(Throwable t);
}
