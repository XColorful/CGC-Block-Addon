package dev.xcolorful.cgcblock;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class CgcBlock {
    public static final String MOD_ID = "cgcblock";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
