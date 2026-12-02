package com.celestered.hovataskbarfix;

import java.util.Locale;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Makes the Windows taskbar show the pack's window icon and title.
 *
 * The taskbar button is created for NeoForge's early loading window and keeps that window's fox icon and
 * "Loading..." title: it ignores the icon and title Custom Window Title sets later. Hiding and re-showing the
 * window once makes Windows create the button again from the window's current icon and title.
 */
@Mod(value = TaskbarFix.MOD_ID, dist = Dist.CLIENT)
public final class TaskbarFix {
    static final String MOD_ID = "hova_taskbar_fix";
    private static final Logger LOG = LoggerFactory.getLogger("Hova Taskbar Fix");

    private boolean done;
    private int readyTicks;

    public TaskbarFix(IEventBus modBus) {
        if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) return;
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    // Runs once, a second after the loading overlay is gone, when the window has its final icon and title.
    private void onClientTick(ClientTickEvent.Post event) {
        if (done) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getOverlay() != null || mc.screen == null) {
            readyTicks = 0;
            return;
        }
        if (++readyTicks < 20) return;
        done = true;
        try {
            long window = GLFW.glfwGetCurrentContext();
            if (window == 0L) return;
            // Leave fullscreen and minimized windows alone.
            if (GLFW.glfwGetWindowMonitor(window) != 0L) return;
            if (GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_ICONIFIED) != 0) return;
            boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) != 0;
            GLFW.glfwHideWindow(window);
            GLFW.glfwShowWindow(window);
            if (focused) GLFW.glfwFocusWindow(window);
            LOG.info("Refreshed the taskbar button so it shows the pack's icon and title");
        } catch (Throwable t) {
            LOG.warn("Could not refresh the taskbar button", t);
        }
    }
}
