package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.VersionesResponse;

import java.util.List;

public interface VersionesCallback {
    void onSuccess(List<VersionesResponse> version);
    void onError(Throwable t);
}
