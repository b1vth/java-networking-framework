package me.bifu.common.callback;

import lombok.Getter;

public class ClientAdapter {

    @Getter
    private static final CallbackManager callbackCatcher = new CallbackManager();
}
