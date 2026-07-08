package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.FullResponse.R_;
import java.util.List;

public interface FullCallback {
    void onSuccess(R_ Response);
    void onError(Throwable t);
}
