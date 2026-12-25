package dev.xcolorful.cgcblock.client;

public class CgcBlockClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
