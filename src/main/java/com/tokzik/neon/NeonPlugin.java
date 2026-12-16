package com.tokzik.neon;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name = "Tokzik Neon", internalName = "tokzik-neon",
 description = "Animated lighting around the inventory, opaque chat and selected tab")
public class NeonPlugin extends Plugin {
 @Inject private Client client;
 @Inject private OverlayManager overlays;
 @Inject private NeonConfig config;
 private NeonOverlay overlay;

 @Provides
 NeonConfig provideConfig(ConfigManager manager) {
  return manager.getConfig(NeonConfig.class);
 }

 @Override protected void startUp() {
  overlay = new NeonOverlay(client, config);
  overlays.add(overlay);
 }

 @Subscribe public void onConfigChanged(ConfigChanged event) {
  if (NeonConfig.GROUP.equals(event.getGroup()) && overlay != null) {
   overlay.invalidate();
  }
 }

 @Override protected void shutDown() {
  if (overlay != null) {
   overlays.remove(overlay);
   overlay = null;
  }
 }
}
