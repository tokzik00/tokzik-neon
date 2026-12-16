package com.tokzik.neon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;
import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;
import static org.junit.Assert.*;

public class NeonLightingTest {
 private final NeonConfig config = new NeonConfig() {
  public boolean neonEnabled() { return true; }
 };
 private final Rectangle panel = new Rectangle(25, 38, 190, 261);
 private final Rectangle tab = new Rectangle(104, 1, 33, 36);
 private final BufferedImage canvas = new BufferedImage(250, 345, BufferedImage.TYPE_INT_ARGB);
 private final int[] pixels = ((DataBufferInt) canvas.getRaster().getDataBuffer()).getData();

 private int frame(NeonLighting effect, Rectangle background, Rectangle stone, long time) {
  Arrays.fill(pixels, 0);
  Graphics2D g = canvas.createGraphics();
  try {
   effect.paint(g, background, stone, time);
  } finally {
   g.dispose();
  }
  return Arrays.hashCode(pixels);
 }

 private boolean edge(Rectangle r, int x, int y) {
  if (!r.contains(x,y)) { return false; }
  int a = x - r.x, b = y - r.y;
  return a == 1 || b == 1 || a == r.width-2 || b == r.height-2;
 }

 @Test public void nativeFramesStayInsideRims() {
  NeonLighting lights = new NeonLighting(config);
  int[] roots = {InterfaceID.TOPLEVEL, InterfaceID.TOPLEVEL_OSRS_STRETCH, InterfaceID.TOPLEVEL_PRE_EOC};
  int[] inventory = {InterfaceID.Toplevel.STONE3, InterfaceID.ToplevelOsrsStretch.STONE3,
    InterfaceID.ToplevelPreEoc.STONE3};
  for (int i = 0; i < roots.length; i++) {
   var layout = NeonOverlay.layout(roots[i]);
   assertEquals(inventory[i], layout.tab(3));
   assertEquals(-1, layout.tab(-1));
   assertEquals(-1, layout.tab(14));
   Rectangle slot = new Rectangle(i == 0 ? 0 : 104, i == 2 ? 302 : 1, i == 0 ? 38 : 33, 36);
   Rectangle box = new Rectangle(25+i*2,38,190,261);
   for (int n = 0; n < 80; n++) {
    frame(lights, box, slot, n * 100000000L);
    int covered = 0;
    for (int k = 0; k < pixels.length; k++) {
     if (pixels[k] == 0) { continue; }
     int x = k % canvas.getWidth(), y = k / canvas.getWidth();
     if (!(edge(box,x,y) || edge(slot,x,y))) {
      fail("Outside border at " + x + "," + y);
     }
     if (box.contains(x,y) && y >= box.y + box.height - 38) {
      fail("Light crossed last inventory row");
     }
     covered++;
    }
    assertTrue(covered > 730 && covered < 800);
   }
  }
  assertNull(NeonOverlay.layout(-1));
 }

 @Test public void limitsRateButNeverReusesOldCoordinates() {
  NeonLighting lights = new NeonLighting(config);
  int first = frame(lights,panel,tab,0);
  assertEquals(first, frame(lights,panel,tab,30000000));
  assertNotEquals(first, frame(lights,panel,tab,2000000000));
  assertEquals(first, frame(lights,panel,tab,8000000000L));
  int clear = Arrays.hashCode(new int[pixels.length]);
  assertEquals(clear, frame(lights,null,null,8000000001L));
  assertEquals(clear, frame(lights,new Rectangle(0,0,200,261),new Rectangle(0,0,38,52),8000000002L));
  assertNotEquals(first, frame(lights,panel,new Rectangle(5,302,33,36),8000000003L));
  assertEquals(0,canvas.getRGB(tab.x+1,tab.y+8));
 }

 @Test public void defaultsAndIndependentSwitches() {
  assertTrue(new NeonConfig() {}.neonEnabled());
  assertFalse(new NeonLighting(new NeonConfig() {
   public int neonBrightness() { return 0; }
  }).active());
  var pulseOnly = new NeonLighting(new NeonConfig() {
   public boolean neonBreathe() { return false; }
   public boolean neonStrips() { return false; }
   public Color neonAccent() { return Color.RED; }
   public int neonFps() { return 0; }
   public int neonBrightness() { return 250; }
   public int neonSpeed() { return 200; }
  });
  int first = frame(pulseOnly,panel,tab,0);
  assertEquals(0,canvas.getRGB(panel.x+1,panel.y+4));
  assertEquals(0xff0000,canvas.getRGB(tab.x+1,tab.y+8)&0xffffff);
  assertEquals(first,frame(pulseOnly,panel,tab,999999999));
  assertNotEquals(first,frame(pulseOnly,panel,tab,1000000000));
  var borderOnly = new NeonLighting(new NeonConfig() {
   public boolean neonPulse() { return false; }
   public boolean neonStrips() { return false; }
   public Color neonBorder() { return Color.BLUE; }
  });
  frame(borderOnly,panel,tab,0);
  assertEquals(0,canvas.getRGB(tab.x+1,tab.y+8));
  assertEquals(0xff,canvas.getRGB(panel.x+1,panel.y+4)&0xffffff);
  assertEquals(0,canvas.getRGB(panel.x+10,panel.y+257));
 }

 @Test public void boundedFrameCost() throws Exception {
  NeonLighting effect = new NeonLighting(new NeonConfig() {
   public int neonFps() { return 30; }
   public int neonBrightness() { return 90; }
  });
  Rectangle chat = new Rectangle(265, 100, 519, 142);
  Graphics2D g = new BufferedImage(800, 345, BufferedImage.TYPE_INT_ARGB).createGraphics();
  int frames = 20000;
  long elapsed;
  try {
   for (int i=0;i<1000;i++) {
    effect.paint(g,panel,tab,chat,i*16666667L);
   }
   long start = System.nanoTime();
   for (int i=0;i<frames;i++) {
    effect.paint(g,panel,tab,chat,i*16666667L);
   }
   elapsed = System.nanoTime()-start;
  } finally {
   g.dispose();
  }
  System.out.println("Mean microseconds per render " + elapsed/1000.0/frames);
  assertTrue("Severe rendering slowdown",elapsed/frames < 2000000L);
 }

}
