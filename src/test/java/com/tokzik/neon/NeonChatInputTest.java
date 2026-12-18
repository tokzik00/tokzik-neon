package com.tokzik.neon;

import java.lang.reflect.Proxy;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;

public class NeonChatInputTest {
 private static final class FakeInput {
  String text;
  boolean shadow;
  int writes;
  final Widget widget = (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(),
    new Class<?>[]{Widget.class}, (proxy, method, args) -> {
     switch (method.getName()) {
      case "getText": return text;
      case "setText": text = (String) args[0]; writes++; return proxy;
      case "getTextShadowed": return shadow;
      case "setTextShadowed": shadow = (boolean) args[0]; return proxy;
      default: throw new UnsupportedOperationException(method.getName());
     }
    });

  FakeInput(String text) { this.text = text; }
 }

 @Test public void preservesRankNameSpacesCursorAndEscapedCharacters() {
  assertEquals("<col=91ff45><img=2>urmomtakesit:</col><col=ffffff> hello: <lt>test<gt>*</col>",
    NeonChatInput.recolor("<img=2>urmomtakesit: <col=0000ff>hello: <lt>test<gt>*</col>"));
 }

 @Test public void replacesExistingNameColorsAndKeepsOtherTags() {
  assertEquals("<col=91ff45><img=1>Tokzik:</col><col=ffffff> <u>text</u>*</col>",
    NeonChatInput.recolor("<img=1><col=000000>Tokzik</col>: <col=ABCDEF><u>text</u>*</col>"));
 }

 @Test public void ignoresMissingNameSeparator() {
  assertNull(NeonChatInput.recolor(null));
  assertEquals("", NeonChatInput.recolor(""));
  assertEquals("Enter amount", NeonChatInput.recolor("Enter amount"));
 }

 @Test public void reapplyIsStableAndRestoreReturnsExactOriginal() {
  FakeInput input = new FakeInput("Tokzik: <col=0000ff>hello*</col>");
  String original = input.text;
  NeonChatInput colors = new NeonChatInput();
  colors.update(input.widget);
  assertTrue(input.shadow);
  String rendered = input.text;
  colors.update(input.widget);
  assertEquals(rendered, input.text);
  assertEquals(1, input.writes);
  colors.restore(input.widget);
  assertEquals(original, input.text);
  assertFalse(input.shadow);
 }

 @Test public void restoresLatestInputAfterGameRebuildsWidgetText() {
  FakeInput input = new FakeInput("Tokzik: *");
  NeonChatInput colors = new NeonChatInput();
  colors.update(input.widget);
  input.text = "Tokzik: <col=0000ff>new*</col>";
  String latest = input.text;
  colors.update(input.widget);
  colors.restore(input.widget);
  assertEquals(latest, input.text);
 }

 @Test public void recoversOriginalNameWhenKeyRemappingReusesPrefix() {
  FakeInput input = new FakeInput("<col=123456>Tokzik</col>: *");
  NeonChatInput colors = new NeonChatInput();
  colors.update(input.widget);
  input.text = input.text.substring(0, input.text.indexOf(':')) + ": Press Enter to Chat...";
  colors.update(input.widget);
  colors.restore(input.widget);
  assertEquals("<col=123456>Tokzik</col>: Press Enter to Chat...", input.text);
 }

 @Test public void restoresExternalSuffixWithoutOverwritingIt() {
  FakeInput input = new FakeInput("Tokzik: *");
  NeonChatInput colors = new NeonChatInput();
  colors.update(input.widget);
  input.text = "<col=91ff45>Tokzik: external";
  colors.restore(input.widget);
  assertEquals("Tokzik: external", input.text);
 }

 @Test public void doesNotOverwriteUnrelatedWidgetTextOrOriginalShadow() {
  FakeInput input = new FakeInput("Tokzik: *");
  input.shadow = true;
  NeonChatInput colors = new NeonChatInput();
  colors.update(input.widget);
  input.text = "Enter amount";
  colors.restore(input.widget);
  assertEquals("Enter amount", input.text);
  assertTrue(input.shadow);
 }

 @Test public void replacementWidgetHasIndependentBaseline() {
  FakeInput first = new FakeInput("Tokzik: *");
  FakeInput second = new FakeInput("Tokzik: new*");
  NeonChatInput colors = new NeonChatInput();
  colors.update(first.widget);
  colors.update(second.widget);
  colors.restore(second.widget);
  assertEquals("Tokzik: new*", second.text);
  assertFalse(second.shadow);
 }
}
