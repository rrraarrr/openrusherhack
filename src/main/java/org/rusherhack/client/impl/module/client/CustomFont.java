package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.plugin.JarEntryHelper;
import org.rusherhack.client.impl.command.CustomFontCommand;

import java.io.IOException;
import java.util.Comparator;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ModeSetting;
import org.rusherhack.client.api.system.Fonts;
import org.rusherhack.client.impl.render.FontFileEntry;
import org.rusherhack.client.impl.render.CustomFontRenderer;
import org.rusherhack.client.impl.render.FontLoader;
import org.rusherhack.client.impl.render.MinecraftFontRenderer;
import org.rusherhack.client.impl.render.FontFamily;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class CustomFont extends ToggleableModule implements Fonts {
   public static final NumberSetting<Integer> direction = new NumberSetting<>("Direction", 45, 0, 360).incremental(5.0);
   public final BooleanSetting hUD = new BooleanSetting("HUD", true);
   public final BooleanSetting windows = new BooleanSetting("Windows", true);
   private final NumberSetting<Integer> size;
   public static CustomFont INSTANCE;
   public final BooleanSetting shadow = new BooleanSetting("Shadow", true);
   public final BooleanSetting shadowSetting = new BooleanSetting("Shadow", true);
   public final BooleanSetting clickGui = new BooleanSetting("ClickGui", true);
   private static final boolean CAXTON_LOADED = isClassLoaded("xyz.flirora.caxton.render.CaxtonTextRenderer");
   public static final NumberSetting<Float> blur = new NumberSetting<>("Blur", 0.5F, 0.0F, 1.0F);
   private final BooleanSetting bold = new BooleanSetting("Bold", false) .setVisibility( () -> !(this.font.getValue() == null || this.font.getValue().getFontFileEntry2() == null || (Boolean)this.italic.getValue() && this.font.getValue().getFontFileEntry3() == null) ) .onChange(this::reloadFont);
   private final NullSetting shadowSettings = new NullSetting("Shadow Settings");
   public final BooleanSetting shadow2 = new BooleanSetting("Shadow", false);
   private BooleanSetting italic = new BooleanSetting("Italic", false) .setVisibility( () -> !(this.font.getValue() == null || this.font.getValue().getFontFileEntry() == null || (Boolean)this.bold.getValue() && this.font.getValue().getFontFileEntry3() == null) ) .onChange(this::reloadFont);
   private final ModeSetting<FontFamily> font = new ModeSetting<>("Font", FontLoader.getFontFamily("Verdana")).onChange(this::reloadFont);
   public static final NumberSetting<Integer> alpha = new NumberSetting<>("Alpha", 255, 0, 255);
   public static final NumberSetting<Float> distance = new NumberSetting<>("Distance", 1.0F, 0.0F, 1.0F).incremental(0.1);

   private static boolean isClassLoaded(String str) {
      boolean flag;
      try {
         ClassLoader classLoader = CustomFont.class.getClassLoader();
         Class.forName(JarEntryHelper.a(str), false, classLoader);
         flag = true;
      } catch (ClassNotFoundException e) {
         return false;
      }

      return flag;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (CAXTON_LOADED) {
         this.sendNotification(NotificationType.WARNING, "CustomFont is disabled while Caxton is loaded");
      }
   }

   private boolean isCustomFontActive() {
      if (this.isToggled() && !CAXTON_LOADED) {
         return true;
      } else {
         return false;
      }
   }

   private void reloadFont() {

      try {
         this.applyFont(true);
         RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().shouldResortLists = true;
      } catch (Exception e) {
         this.sendNotification(NotificationType.ERROR, "Failed to set font: " + this.font.getName(), this.font.hashCode());
         ILogger logger = this.getLogger();
         Object[] args = new Object[]{this.font.getName(), null};
         args[1] = e;
         logger.error("Failed to set font: {0}", args);
      }
   }

   @Override
   public IFontRenderer getCustomFontRenderer() {
      return MinecraftFontRenderer.minecraftFontRenderer;
   }

   public FontFileEntry getSelectedFontFile() {
      FontFamily fontFamily;
      if ((fontFamily = this.font.getValue()) == null) {
         return null;
      }

      FontFileEntry fontFileEntry = null;
      FontFileEntry fontFileEntry2;
      if ((Boolean)this.bold.getValue() && (Boolean)this.italic.getValue() && fontFamily.getFontFileEntry3() != null) {
         fontFileEntry2 = fontFileEntry = fontFamily.getFontFileEntry3();
      } else if ((Boolean)this.bold.getValue() && fontFamily.getFontFileEntry2() != null) {
         fontFileEntry2 = fontFileEntry = fontFamily.getFontFileEntry2();
      } else if ((Boolean)this.italic.getValue() && fontFamily.getFontFileEntry() != null) {
         fontFileEntry2 = fontFileEntry = fontFamily.getFontFileEntry();
      } else {
         if (fontFamily.getR() != null) {
            fontFileEntry = fontFamily.getR();
         }

         fontFileEntry2 = fontFileEntry;
      }

      if (fontFileEntry2 == null) {
         fontFileEntry = fontFamily.getDefaultEntry();
      }

      return fontFileEntry;
   }

   public CustomFont() {
      super("CustomFont", "Change RusherHack's font settings", ModuleCategory.CLIENT);
      Integer n = 18;
      this.size = new NumberSetting<>("Size", n, 1, 30).onChange(this::reloadFont);
      this.addAliases(new String[]{"Font"});
      INSTANCE = this;
      Iterator it = FontLoader.getFontFamilies().iterator();

      while (it.hasNext()) {
         FontFamily fontFamily = (FontFamily)it.next();
         this.font.addOption(fontFamily);
      }

      this.font.sort(Comparator.comparing(FontFamily::getName));
      this.shadowSettings.addSubSettings(blur, direction, distance, alpha);
      this.clickGui.addSubSettings(new Setting[]{this.shadowSetting});
      this.hUD.addSubSettings(new Setting[]{this.shadow});
      this.windows.addSubSettings(new Setting[]{this.shadow2});
      this.registerSettings(this.font, this.bold, this.italic, this.size, this.shadowSettings, this.clickGui, this.hUD, this.windows);

      try {
         this.applyFont(false);
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Failed to initialize custom font renderer", new Object[]{e});
      }
   }

   @Override
   public IFontRenderer getClickGuiFontRenderer() {
      return this.isCustomFontActive() && this.clickGui.getValue() ? this.getCustomFontRenderer() : this.getVanillaFontRenderer();
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return this.isCustomFontActive() ? this.getCustomFontRenderer() : this.getVanillaFontRenderer();
   }

   private void applyFont(boolean flag) {
      if (!CAXTON_LOADED) {
         FontFileEntry fontFileEntry;
         if ((fontFileEntry = this.getSelectedFontFile()) == null) {
            if (flag) {
               throw new IllegalStateException("Failed to find correct font for requested type");
            }
         } else {
            CustomFontRenderer.DEFAULT.setFont(fontFileEntry, this.size.getValue());
            MinecraftFontRenderer.minecraftFontRenderer.setFont(fontFileEntry, this.size.getValue());
         }
      }
   }

   public ModuleCommand createCustomFontCommand() {
      return new CustomFontCommand(this, this);
   }

   @Override
   public IFontRenderer getWindowFontRenderer() {
      return this.isCustomFontActive() && this.windows.getValue() ? this.getCustomFontRenderer() : this.getVanillaFontRenderer();
   }

   @Override
   public IFontRenderer getHudFontRenderer() {
      return this.isCustomFontActive() && this.hUD.getValue() ? this.getCustomFontRenderer() : this.getVanillaFontRenderer();
   }

   @Override
   public IFontRenderer getVanillaFontRenderer() {
      return CustomFontRenderer.ALT;
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createCustomFontCommand(); }
}
