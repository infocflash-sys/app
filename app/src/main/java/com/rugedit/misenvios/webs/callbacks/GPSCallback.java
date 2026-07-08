package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.GPSResponse;

import java.util.List;

public interface GPSCallback {
    void onSuccess(List<GPSResponse> version);
    void onError(Throwable t);
}
