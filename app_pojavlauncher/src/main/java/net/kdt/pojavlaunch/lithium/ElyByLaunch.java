package net.kdt.pojavlaunch.lithium;

import android.util.Log;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import java.io.File;
import java.util.List;

/** Adds authlib-injector to the game JVM so that Ely.by sessions and skins work. */
public final class ElyByLaunch {
    private static volatile boolean sActive;

    /** Called on the launch thread before the game arguments are built. */
    public static void prepare(MinecraftAccount account, List<String> javaArgs) {
        sActive = account.isElyBy;
        if (!sActive) return;
        try {
            ElyByAuth.ensureValid(account);
        } catch (Exception e) {
            // Keep going so that single player still works without a connection
            Log.w("ElyByLaunch", "Could not refresh the Ely.by session", e);
        }
        File agent = new File(Tools.DIR_DATA, "authlib_injector/authlib-injector.jar");
        if (!agent.isFile()) throw new RuntimeException("authlib-injector is missing. Reinstall the launcher.");
        javaArgs.add("-javaagent:" + agent.getAbsolutePath() + "=ely.by");
    }

    public static boolean isActive() {
        return sActive;
    }
}
