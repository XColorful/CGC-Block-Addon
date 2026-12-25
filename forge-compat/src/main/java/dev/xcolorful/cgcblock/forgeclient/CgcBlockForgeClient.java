package dev.xcolorful.cgcblock.forgeclient;

import dev.xcolorful.cgcblock.client.CgcBlockClient;

public class CgcBlockForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcBlockClient.init();
        initialized = true;
    }
}
