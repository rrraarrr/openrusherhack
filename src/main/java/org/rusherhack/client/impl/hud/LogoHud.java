package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.util.enums.LogoHudMode;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class LogoHud extends ResizeableHudElement {
   public static final File file = RusherHackAPI.getConfigPath().resolve("hud").resolve("logo.png").toFile();
   public int logoWidth;
   private TextureGraphic textureGraphic;
   public static LogoHud INSTANCE;
   public int logoHeight;
   private final EnumSetting<LogoHudMode> image;

   @Override
   public double getWidth() {
      return this.logoWidth / 2.0F;
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      if (this.textureGraphic == null) {
         RusherHackAPI.getNotificationManager().error("Unable to load logo. Please try typing " + RusherHackClient.rusherHackClient.getClientCommandManager().prefix + "background reload");
         this.toggle();
      } else {
         this.getRenderer().drawGraphicRectangle(this.textureGraphic, 0.0, 0.0, this.getWidth(), this.getHeight());
      }
   }

   public LogoHud() {
      super("Logo");
      this.image = new EnumSetting<>("Image", LogoHudMode.LOGO).onChange(this::reloadLogo);
      INSTANCE = this;
      if (!file.exists()) {
         file.getParentFile().mkdirs();

         try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            InputStream inputStream = LogoHud.class.getResourceAsStream("/rusherhack/graphics/scarlet.png");
            fileOutputStream.write(inputStream.readAllBytes());
         } catch (IOException e) {
            ILogger logger = this.getLogger();
            logger.warn("Failed to write default custom logo file", new Object[]{e});
         }
      }

      this.registerSettings(new Setting[]{this.image});
      this.reloadLogo();
   }

   @Override
   public double getHeight() {
      return this.logoHeight / 2.0F;
   }

   public TextureGraphic getLogoGraphic() {
      if (this.textureGraphic == null) {
         this.reloadLogo();
      }

      return this.textureGraphic;
   }

   public void reloadLogo() {
      Throwable t = null;
      boolean flag = true;

      try {
         LogoHud logoHud = this;
         LogoHud logoHud2;
         TextureGraphic textureGraphic2;
         switch ((LogoHudMode)this.image.getValue()) {
            case LOGO:
               TextureGraphic textureGraphic3 = new TextureGraphic("rusherhack/graphics/logo.png", 381, 203);
               logoHud2 = logoHud;
               textureGraphic2 = textureGraphic3;
               break;
            case LONG:
               TextureGraphic textureGraphic4 = new TextureGraphic("rusherhack/graphics/logo-long.png", 933, 135);
               logoHud2 = logoHud;
               textureGraphic2 = textureGraphic4;
               break;
            case CUSTOM:
               BufferedImage image2 = ImageIO.read(file);
               FileInputStream fileInputStream = new FileInputStream(file);

               TextureGraphic textureGraphic5;
               try {
                  textureGraphic5 = new TextureGraphic(new ByteArrayInputStream(fileInputStream.readAllBytes()), image2.getWidth(), image2.getHeight());
               } catch (Throwable e) {
                  label30: {
                     try {
                        fileInputStream.close();
                     } catch (Throwable e2) {
                        t = e2;
                        break label30;
                     }

                     t = e;
                     if (flag) {
                        throw e;
                     }
                  }

                  Throwable t2 = t;
                  e.addSuppressed(t2);
                  throw e;
               }

               logoHud2 = logoHud;
               textureGraphic2 = textureGraphic5;
               fileInputStream.close();
               break;
            default:
               throw new MatchException(null, null);
         }

         logoHud2.textureGraphic = textureGraphic2;
         this.logoWidth = this.textureGraphic.getWidth();
         this.logoHeight = this.textureGraphic.getHeight();
      } catch (NullPointerException | IOException e3) {
         ILogger logger = this.getLogger();
         logger.error("Failed to load logo graphic", new Object[]{e3});
         this.textureGraphic = null;
         this.setToggled(false);
      }
   }
}
