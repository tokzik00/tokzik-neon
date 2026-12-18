package com.tokzik.neon;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.PostClientTick;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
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
 @Inject private ClientThread clientThread;
 private final NeonChatInput chatInput = new NeonChatInput();
 private volatile boolean active;
 private NeonOverlay overlay;

 @Provides
 NeonConfig provideConfig(ConfigManager manager) {
  return manager.getConfig(NeonConfig.class);
 }

 @Override protected void startUp() {
  overlay = new NeonOverlay(client, config);
  overlays.add(overlay);
  active = true;
 }

 @Subscribe public void onConfigChanged(ConfigChanged event) {
  if (NeonConfig.GROUP.equals(event.getGroup()) && overlay != null) {
   overlay.invalidate();
  }
 }

 @Subscribe public void onPostClientTick(PostClientTick event) {
  if (!active) return;
  Widget input = client.getWidget(InterfaceID.Chatbox.INPUT);
  if (config.neonChatInput() && client.getGameState() == GameState.LOGGED_IN
      && (!client.isResized() || client.getVarbitValue(VarbitID.CHATBOX_TRANSPARENCY) == 0)
      && input != null && !input.isHidden()) {
   chatInput.update(input);
  } else {
   chatInput.restore(input);
  }
 }

 @Override protected void shutDown() {
  active = false;
  clientThread.invoke(() -> chatInput.restore(client.getWidget(InterfaceID.Chatbox.INPUT)));
  if (overlay != null) {
   overlays.remove(overlay);
   overlay = null;
  }
 }
}
