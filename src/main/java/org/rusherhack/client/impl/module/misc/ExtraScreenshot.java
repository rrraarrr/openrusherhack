package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.util.ClipboardImage;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import org.apache.commons.codec.binary.Base64;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.client.api.utils.WebUtils$FormBuilder;
import org.rusherhack.client.impl.events.game.EventScreenshot;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class ExtraScreenshot extends ToggleableModule {
   private final BooleanSetting save = new BooleanSetting("Save", true);
   private final EnumSetting<ExtraScreenshotMode> mode = new EnumSetting<>("Mode", ExtraScreenshotMode.UPLOAD);

   public ExtraScreenshot() {
      super("ExtraScreenshot", "Upload your screenshots to the web automatically", ModuleCategory.MISC);
      this.registerSettings(new Setting[]{this.mode, this.save});
   }

   private static Transferable toTransferable(BufferedImage image) {
      return new ClipboardImage(image);
   }

   @Subscribe
   private void onScreenshot(EventScreenshot event) {
      NativeImage image = event.getNativeImage();
      CryptoUtils.submitIoTask(() -> this.saveScreenshotAsync(image));
      if (!this.save.getValue()) {
         event.setCancelled(true);
      }
   }

   private void saveScreenshotAsync(NativeImage image) {
      try {
         if (this.mode.getValue().equals(ExtraScreenshotMode.UPLOAD)) {
            ChatUtils.print("Uploading screenshot to imgur...");
            byte[] bytes = null;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
               try (WritableByteChannel writableByteChannel = Channels.newChannel(byteArrayOutputStream)) {
                  if (image.writeToChannel(writableByteChannel)) {
                     bytes = byteArrayOutputStream.toByteArray();
                  }
               }
            }
            if (bytes != null) {
               String str = Base64.encodeBase64String(bytes);
               WebUtils$FormBuilder formBuilder = WebUtils$FormBuilder.create().add("image", URLEncoder.encode(str, StandardCharsets.UTF_8));
               HttpRequest.Builder builder = WebUtils.newFormPostRequest(URI.create("https://api.imgur.com/3/image"), formBuilder)
                  .header("Authorization", "Client-ID 57e0280fe5e3a5e");
               HttpResponse<JsonObject> httpResponse = WebUtils.sendRequest(builder.build(), WebUtils.ofJson(JsonObject.class));
               String str2 = "https://i.imgur.com/" + httpResponse.body().get("data").getAsJsonObject().get("id").getAsString() + ".png";
               Globals.mc.keyboardHandler.setClipboard(str2);
               image.close();
               ChatUtils.print("Screenshot uploaded to imgur: " + str2 + " (copied to clipboard)");
            }
            return;
         }

         if (!GraphicsEnvironment.isHeadless()) {
            File file = File.createTempFile("extrascreenshot", ".png");
            image.writeToFile(file);
            BufferedImage image2 = ImageIO.read(file);
            Transferable transferable = toTransferable(image2);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(transferable, null);
            ChatUtils.print("Screenshot copied to clipboard");
            file.delete();
            return;
         }

         ChatUtils.print("Copy mode is unsupported on your system.");
      } catch (Throwable ignored) {
      }
   }
}
