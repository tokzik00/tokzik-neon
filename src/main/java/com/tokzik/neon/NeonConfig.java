package com.tokzik.neon;
import java.awt.Color;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(NeonConfig.GROUP)
public interface NeonConfig extends Config {
 String GROUP = "tokzik-neon";
 @ConfigSection(name="Neon Lighting", description="Local interface accents", position=19, closedByDefault=true)
 String NEON = "neonLighting";

 @ConfigItem(keyName="neonEnabled", name="Enable lighting", description="Animate only the interface borders", section=NEON, position=20)
 default boolean neonEnabled() { return true; }
 @ConfigItem(keyName="neonStrips", name="Moving strips", description="Slide the accent lights along the inventory rim", section=NEON, position=21)
 default boolean neonStrips() { return true; }
 @ConfigItem(keyName="neonBreathe", name="Breathing border", description="Slowly vary the inventory border brightness", section=NEON, position=22)
 default boolean neonBreathe() { return true; }
 @ConfigItem(keyName="neonPulse", name="Selected tab", description="Pulse around the active tab", section=NEON, position=23)
 default boolean neonPulse() { return true; }
 @Range(min=25, max=200)
 @ConfigItem(keyName="neonSpeed", name="Speed (%)", description="100 gives an eight second cycle", section=NEON, position=24)
 default int neonSpeed() { return 100; }
 @Range(max=100)
 @ConfigItem(keyName="neonBrightness", name="Brightness (%)", description="Maximum opacity of the highlights", section=NEON, position=25)
 default int neonBrightness() { return 90; }
 @Range(min=1, max=30)
 @ConfigItem(keyName="neonFps", name="FPS limit", description="Maximum lighting updates per second", section=NEON, position=26)
 default int neonFps() { return 30; }
 @ConfigItem(keyName="neonAccent", name="Strip and tab colour", description="Light strip and selected tab tint", section=NEON, position=27)
 default Color neonAccent() { return new Color(0x91ff45); }
 @ConfigItem(keyName="neonBorder", name="Inventory colour", description="Breathing border tint", section=NEON, position=28)
 default Color neonBorder() { return new Color(0xa040ff); }
 @ConfigItem(keyName="neonChat", name="Chat border", description="Extend the lighting to the opaque chat frame", section=NEON, position=29)
 default boolean neonChat() { return true; }
 @ConfigItem(keyName="neonParticles", name="Poison motes", description="Small green sparks confined to the corners", section=NEON, position=30)
 default boolean neonParticles() { return true; }
 @ConfigItem(keyName="neonChatInput", name="High contrast chat input", description="Neon green username and white typing text in the opaque chatbox", section=NEON, position=31)
 default boolean neonChatInput() { return true; }
}
