package com.tokzik.neon;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Read current widget geometry every frame. Never cache positions across layout changes. */
final class NeonOverlay extends Overlay {
 private final Client client;
 private final NeonConfig config;
 private volatile boolean dirty = true;
 private NeonLighting lights;

 NeonOverlay(Client client, NeonConfig config) {
  this.client = client;
  this.config = config;
  setPosition(OverlayPosition.DYNAMIC);
  setLayer(OverlayLayer.ABOVE_WIDGETS);
 }

 void invalidate() {
  dirty = true;
 }

 static final class Layout {
  final int background;
  final int[] stones;

  Layout(int background, int... stones) {
   this.background = background;
   this.stones = stones;
  }

  int tab(int index) {
   return index >= 0 && index < stones.length ? stones[index] : -1;
  }
 }

 private static final Layout TOPLEVEL = new Layout(InterfaceID.Toplevel.SIDE_GRAPHIC0,
   InterfaceID.Toplevel.STONE0, InterfaceID.Toplevel.STONE1,
   InterfaceID.Toplevel.STONE2, InterfaceID.Toplevel.STONE3,
   InterfaceID.Toplevel.STONE4, InterfaceID.Toplevel.STONE5,
   InterfaceID.Toplevel.STONE6, InterfaceID.Toplevel.STONE7,
   InterfaceID.Toplevel.STONE8, InterfaceID.Toplevel.STONE9,
   InterfaceID.Toplevel.STONE10, InterfaceID.Toplevel.STONE11,
   InterfaceID.Toplevel.STONE12, InterfaceID.Toplevel.STONE13);
 private static final Layout TOPLEVEL_OSRS_STRETCH = new Layout(InterfaceID.ToplevelOsrsStretch.SIDE_BACKGROUND,
   InterfaceID.ToplevelOsrsStretch.STONE0, InterfaceID.ToplevelOsrsStretch.STONE1,
   InterfaceID.ToplevelOsrsStretch.STONE2, InterfaceID.ToplevelOsrsStretch.STONE3,
   InterfaceID.ToplevelOsrsStretch.STONE4, InterfaceID.ToplevelOsrsStretch.STONE5,
   InterfaceID.ToplevelOsrsStretch.STONE6, InterfaceID.ToplevelOsrsStretch.STONE7,
   InterfaceID.ToplevelOsrsStretch.STONE8, InterfaceID.ToplevelOsrsStretch.STONE9,
   InterfaceID.ToplevelOsrsStretch.STONE10, InterfaceID.ToplevelOsrsStretch.STONE11,
   InterfaceID.ToplevelOsrsStretch.STONE12, InterfaceID.ToplevelOsrsStretch.STONE13);
 private static final Layout TOPLEVEL_PRE_EOC = new Layout(InterfaceID.ToplevelPreEoc.SIDE_BACKGROUND,
   InterfaceID.ToplevelPreEoc.STONE0, InterfaceID.ToplevelPreEoc.STONE1,
   InterfaceID.ToplevelPreEoc.STONE2, InterfaceID.ToplevelPreEoc.STONE3,
   InterfaceID.ToplevelPreEoc.STONE4, InterfaceID.ToplevelPreEoc.STONE5,
   InterfaceID.ToplevelPreEoc.STONE6, InterfaceID.ToplevelPreEoc.STONE7,
   InterfaceID.ToplevelPreEoc.STONE8, InterfaceID.ToplevelPreEoc.STONE9,
   InterfaceID.ToplevelPreEoc.STONE10, InterfaceID.ToplevelPreEoc.STONE11,
   InterfaceID.ToplevelPreEoc.STONE12, InterfaceID.ToplevelPreEoc.STONE13);
 static Layout layout(int top) {
  switch (top) {
   case InterfaceID.TOPLEVEL: return TOPLEVEL;
   case InterfaceID.TOPLEVEL_OSRS_STRETCH: return TOPLEVEL_OSRS_STRETCH;
   case InterfaceID.TOPLEVEL_PRE_EOC: return TOPLEVEL_PRE_EOC;
   default: return null;
  }
 }

 private Rectangle visible(int id) {
  Widget widget = id < 0 ? null : client.getWidget(id);
  return widget == null || widget.isHidden() ? null : widget.getBounds();
 }

 @Override public Dimension render(Graphics2D graphics) {
  if (dirty) {
   dirty = false;
   lights = config.neonEnabled() ? new NeonLighting(config) : null;
  }
  boolean lit = lights != null && lights.active();
  if (!lit || client.getGameState() != GameState.LOGGED_IN
      || client.isMenuOpen() || client.getDraggedWidget() != null) {
   return null;
  }
  Layout current = layout(client.getTopLevelInterfaceId());
  if (current != null) {
   int index = client.getVarcIntValue(VarClientID.TOPLEVEL_PANEL);
   Rectangle tab = lights.pulse ? visible(current.tab(index)) : null;
   Rectangle panel = lights.panel ? visible(current.background) : null;
   Rectangle chat = lights.chat && (!client.isResized() || client.getVarbitValue(VarbitID.CHATBOX_TRANSPARENCY) == 0) ? visible(InterfaceID.Chatbox.CHAT_BACKGROUND) : null;
   lights.paint(graphics, panel, tab, chat, System.nanoTime());
  }
  return null;
 }
}

