package dev.xcolorful.cgcblock.forge;

import dev.xcolorful.cgcblock.CgcBlock;
import dev.xcolorful.cgcblock.forgeclient.CgcBlockForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;

@Mod(CgcBlock.MOD_ID)
public class CgcBlockForge {

    public CgcBlockForge() {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcBlock.init();

        if (mcSide == McSide.CLIENT) {
            _CgcBlockForgeClient.init();
        }
    }

    private static class _CgcBlockForgeClient {
        public static void init() {
            CgcBlockForgeClient.init();
        }
    }
}