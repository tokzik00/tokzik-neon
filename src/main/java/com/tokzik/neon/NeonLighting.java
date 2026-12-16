package com.tokzik.neon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Lighting confined to the outer three pixels. No timers, worker threads, sprite changes or offscreen surfaces. */
final class NeonLighting {
 final boolean pulse;
 final boolean panel;
 private final boolean strips;
 private final boolean breathe;
 private final long interval;
 private final long cycle;
 private final int peak;
 private final Color[] accent;
 private final Color[] border;
 private long last;
 private boolean started;
 private int breath;
 private int highlight;
 final boolean chat;
 private final boolean particles;
 private double phase;

 NeonLighting(NeonConfig config) {
  strips = config.neonStrips();
  breathe = config.neonBreathe();
  pulse = config.neonPulse();
  particles = config.neonParticles() && strips;
  panel = strips || breathe;
  chat = panel && config.neonChat();
  peak = (int) Math.round(clamp(config.neonBrightness(), 0, 100) * 255.0 / 100);
  int fps = clamp(config.neonFps(), 1, 30);
  interval = (1000000000L + fps - 1) / fps;
  cycle = 800000000000L / clamp(config.neonSpeed(), 25, 200);
  accent = palette(config.neonAccent(), 0x91ff45);
  border = palette(config.neonBorder(), 0x7950b9);
 }

 private static int clamp(int n, int low, int high) {
  return Math.max(low, Math.min(high, n));
 }

 private Color[] palette(Color tint, int fallback) {
  Color[] colors = new Color[peak + 1];
  int rgb = tint == null ? fallback : tint.getRGB() & 0xffffff;
  for (int i = 0; i < colors.length; i++) {
   colors[i] = new Color(rgb | (i << 24), true);
  }
  return colors;
 }

 boolean active() {
  return peak > 0 && (panel || pulse);
 }

 private void update(long now) {
  if (started && now - last >= 0 && now - last < interval) {
   return;
  }
  started = true;
  last = now;
  phase = (double) Math.floorMod(now, cycle) / cycle;
  double wave = Math.PI * 2 * phase;
  breath = (int) Math.round(peak * (0.65 - 0.35 * Math.cos(wave)));
  highlight = (int) Math.round(peak * (0.72 - 0.28 * Math.cos(wave * 2)));
 }

 private static void rim(Graphics2D g, Rectangle r, Color color) {
  g.setColor(color);
  g.fillRect(r.x + 2, r.y + 1, r.width - 4, 1);
  g.fillRect(r.x + 2, r.y + r.height - 2, r.width - 4, 1);
  g.fillRect(r.x + 1, r.y + 2, 1, r.height - 4);
  g.fillRect(r.x + r.width - 2, r.y + 2, 1, r.height - 4);
 }

 // Draw tangent segments directly on the perimeter, splitting at corners.
 private static void segment(Graphics2D g, Rectangle r, int start, int length, int inset) {
  int w = r.width - 3;
  int h = r.height - 3;
  int perimeter = 2 * (w + h);
  int p = Math.floorMod(start, perimeter);
  while (length > 0) {
   int n;
   if (p < w) {
    n = Math.min(length, w - p);
    g.fillRect(r.x + 1 + p, r.y + inset, n, 1);
   } else if (p < w + h) {
    n = Math.min(length, w + h - p);
    g.fillRect(r.x + r.width - 1 - inset, r.y + 1 + p - w, 1, n);
   } else if (p < 2 * w + h) {
    n = Math.min(length, 2 * w + h - p);
    g.fillRect(r.x + r.width - 1 - (p - w - h) - n, r.y + r.height - 1 - inset, n, 1);
   } else {
    n = Math.min(length, perimeter - p);
    g.fillRect(r.x + inset, r.y + r.height - 1 - (p - 2 * w - h) - n, 1, n);
   }
   p = (p + n) % perimeter;
   length -= n;
  }
 }

 private void trail(Graphics2D g, Rectangle r, int head, Color[] tint) {
  for (int i = 0; i < 8; i++) {
   int step = r.width > r.height ? 12 : 9;
   int from = head - (i + 1) * step;
   int strength = peak * (8 - i) / 8;
   g.setColor(tint[strength]);
   segment(g, r, from, step, 1);
   if (r.width > r.height) {
    g.setColor(tint[strength * 4 / 5]);
    segment(g, r, from, step, 2);
    g.setColor(tint[strength / 2]);
    segment(g, r, from, step, 0);
   }
  }
 }

 private void illuminate(Graphics2D g, Rectangle r) {
  if (breathe) {
   rim(g, r, border[breath]);
   if (r.width > r.height) {
    g.setColor(border[breath / 2]);
    g.drawRect(r.x, r.y, r.width-1, r.height-1);
    g.drawRect(r.x+2, r.y+2, r.width-5, r.height-5);
   }
  }
  if (!strips) {
   return;
  }
  int half = r.width + r.height - 6;
  int head = (int) (2 * half * phase);
  trail(g, r, head, accent);
  trail(g, r, head + half, border);
  // A second pair keeps the long edges of the chat frame illuminated.
  if (r.width > r.height) {
   trail(g, r, head + half / 2, border);
   trail(g, r, head + 3 * half / 2, accent);
  }
  if (particles) {
   for (int i = 0; i < 8; i++) {
    double age = (phase * 3 + i * 0.381966) % 1;
    int distance = 2 + (int) (age * 14);
    int inset = r.width < r.height ? 1 : (age > .5 ? 0 : 2);
    int x = i < 4 ? distance : inset;
    int y = i < 4 ? inset : distance;
    int alpha = (int) (peak * 4 * age * (1 - age));
    g.setColor(accent[clamp(alpha, 0, peak)]);
    g.fillRect(r.x + ((i & 1) == 0 ? x : r.width - 1 - x),
      r.y + ((i & 2) == 0 ? y : r.height - 1 - y), 1, 1);
   }
  }
 }

 void paint(Graphics2D g, Rectangle background, Rectangle tab, long now) {
  paint(g, background, tab, null, now);
 }

 void paint(Graphics2D g, Rectangle background, Rectangle tab, Rectangle chatbox, long now) {
  boolean showPanel = panel && background != null && background.width == 190 && background.height == 261;
  boolean showTab = pulse && tab != null && tab.width >= 32 && tab.width <= 38 && tab.height == 36;
  boolean showChat = chat && chatbox != null && chatbox.width == 519 && chatbox.height == 142;
  if (!active() || (!showPanel && !showTab && !showChat)) {
   return;
  }
  update(now);
  Color old = g.getColor();
  if (showPanel) {
   // Keep the entire last slot row clear, including in stretched mode.
   Graphics2D upper = (Graphics2D) g.create();
   try {
    upper.clipRect(background.x, background.y, background.width, background.height - 38);
    illuminate(upper, background);
   } finally {
    upper.dispose();
   }
  }
  if (showChat) {
   illuminate(g, chatbox);
  }
  if (showTab) {
   rim(g, tab, accent[highlight]);
  }
  g.setColor(old);
 }
}

