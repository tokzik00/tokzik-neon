# Tokzik Neon

Cosmetic plugin for RuneLite Plugin Hub. New source revisions require Plugin Hub review before they are distributed.

Use alongside Tokzik Neon Forge in Resource Packs with opaque chat. Defaults match Preview 7 lighting at 30 FPS, 90% brightness and an eight-second cycle. High contrast chat input is enabled by default: the username is neon green and typed text is white. It does not change the background, bar, transparency, shadow, borders, or lighting. It only changes the visible opaque chat input widget, not the actual chat buffer, sent messages, sprites or inputs. Turn off High contrast chat input in the Neon Lighting settings to restore the original appearance without disabling the lights. Disable the Companion lighting if testing both together.

Build with Gradle 8.10 using gradle test jar. The Java target is 11. In the Companion checkout run ../gradlew -p . test jar from this directory.

Check fixed and both resizable layouts. Switch tabs, resize, open a menu, drag an item and hide chat. Lights should follow visible borders, skip the bottom inventory row, pause for menus and dragging and disappear on disable. Transparent chat is intentionally excluded. Type, erase and send a message, try the Key Remapping typing hint, open a dialogue, hide chat, change layouts and toggle High contrast chat input; check that the original colours return and the lighting stays on.
