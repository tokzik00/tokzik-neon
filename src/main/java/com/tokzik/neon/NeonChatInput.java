package com.tokzik.neon;

import java.util.regex.Pattern;
import net.runelite.api.widgets.Widget;

/** Cosmetic display-only formatting; never changes the actual chat buffer or input events. */
final class NeonChatInput {
 private static final Pattern COLORS = Pattern.compile("(?i)<col=[0-9a-f]{1,8}>|</col>");
 private static final String NAME = "<col=91ff45>";
 private static final String TYPED = "<col=ffffff>";
 private static final String END = "</col>";

 private Widget widget;
 private String original;
 private String applied;
 private boolean originalShadow;

 // Called on the client thread after the game's scripts (and other chat plugins).
 void update(Widget input) {
  if (input == null) {
   restore(null);
   return;
  }
  if (widget != input) {
   clear();
  }
  String text = input.getText();
  if (text == null || text.indexOf(':') <= 0) {
   restore(input);
   return;
  }
  if (widget == input && text.equals(applied)) {
   if (!input.getTextShadowed()) input.setTextShadowed(true);
   return;
  }

  // Key Remapping may preserve the existing name prefix when updating the typing hint.
  // Recover its original prefix rather than saving our own formatting as the baseline.
  text = originalPrefix(text);
  if (widget == null) {
   widget = input;
   originalShadow = input.getTextShadowed();
  }
  original = text;
  applied = recolor(text);
  if (!applied.equals(input.getText())) input.setText(applied);
  if (!input.getTextShadowed()) input.setTextShadowed(true);
 }

 void restore(Widget current) {
  if (widget != null && widget == current) {
   String now = current.getText();
   String restored = applied.equals(now) ? original : originalPrefix(now);
   if (now != null && !now.equals(restored)) current.setText(restored);
   if (!originalShadow && current.getTextShadowed()) current.setTextShadowed(false);
  }
  clear();
 }

 private void clear() {
  widget = null;
  original = null;
  applied = null;
 }

 private String originalPrefix(String text) {
  if (text == null || original == null || applied == null) return text;
  int split = text.indexOf(':');
  int appliedSplit = applied.indexOf(':');
  int originalSplit = original.indexOf(':');
  if (split < 0 || appliedSplit < 0 || originalSplit < 0) return text;
  // Only undo the prefix if it is exactly the one we wrote; leave other plugin changes alone.
  if (!text.substring(0, split + 1).equals(applied.substring(0, appliedSplit + 1))) return text;
  String suffix = text.substring(split + 1);
  // If the suffix is still our own, restore its exact original markup too.
  if (suffix.equals(applied.substring(appliedSplit + 1))) return original;
  if (suffix.startsWith(END)) suffix = suffix.substring(END.length());
  return original.substring(0, originalSplit + 1) + suffix;
 }

 static String recolor(String text) {
  if (text == null) return null;
  int split = text.indexOf(':');
  if (split <= 0) return text;
  String prefix = COLORS.matcher(text.substring(0, split + 1)).replaceAll("");
  String suffix = COLORS.matcher(text.substring(split + 1)).replaceAll("");
  return NAME + prefix + END + TYPED + suffix + END;
 }
}
