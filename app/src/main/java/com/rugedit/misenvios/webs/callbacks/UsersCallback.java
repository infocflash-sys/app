package com.rugedit.misenvios.webs.callbacks;

import com.rugedit.misenvios.webs.Responses.UserResponse;
import com.rugedit.misenvios.webs.requests.UserRequest;

import java.util.List;

public interface UsersCallback {
    void onSuccess(List<UserResponse> version);
    void onError(Throwable t);
}
