package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.MapTextureManager.MapInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.TextureResource;
import org.rusherhack.client.api.Globals;
import org.rusherhack.core.logging.ILogger;

public final class ExtraTooltipsMapCache extends TextureResource {
   private final ItemStack itemStack;
   private static final WeakHashMap<String, Long> weakHashMap = new WeakHashMap<>();
   private boolean loadedFromMemory;
   public final ExtraTooltips extraTooltips;
   private static final MapRenderState mapRenderState = new MapRenderState();
   public long lastRenderTime;

   public void loadFromMapInstance(MapInstance mapInstance) {
      if (this.dynamicTexture != null) {
         this.dynamicTexture.close();
      }

      this.dynamicTexture = null;
      this.identifier = null;
      this.width = this.height = 0;
      if (mapInstance != null) {
         this.height = this.width = 128;
         int n = TextureResource.nextTextureId;
         TextureResource.nextTextureId++;
         String str = "rusherhack-dynamic-texture/" + n;
         n = 0;
         this.dynamicTexture = new DynamicTexture(str, this.width, this.height, true);
         this.identifier = Identifier.fromNamespaceAndPath("rusherhack", str);
         Globals.mc.getTextureManager().register(this.identifier, this.dynamicTexture);

         int n2;
         for (int i = 0; n < 128; n = ++i) {
            for (n2 = 0; n2 < 128; ) {
               int n3 = n2 + i * 128;
               this.dynamicTexture.getPixels().setPixel(n2++, i, MapColor.getColorFromPackedId(mapInstance.data.colors[n3]));
            }
         }

         this.dynamicTexture.upload();
         this.loadedFromMemory = true;
      }
   }

   private File getCacheFile() {
      String str = ServerState.serverState.getServerIP().replace(":", "_");
      File file;
      if (!(file = new File(ExtraTooltips.file, str)).exists()) {
         file.mkdirs();
      }

      String str2 = URLEncoder.encode(
         this.itemStack
            .getHoverName()
            .getString()
            .replace("*", "")
            .replace("<", "")
            .replace(">", "")
            .replace(":", "")
            .replace("\"", "")
            .replace("/", "")
            .replace("\\", "")
            .replace("|", "")
            .replace("?", "")
            .replace(".", "")
            .replaceAll("[^\\p{L}\\p{M}\\p{N}\\p{P}\\p{Z}\\p{Cf}\\p{Cs}\\s]", "")
            .trim(),
         StandardCharsets.UTF_8
      );
      File file2 = new File(file, str2 + ".png");
      if (str2.length() > 50 || file2.getAbsolutePath().length() > 260) {
         try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(str2.getBytes());
            StringBuilder sb = new StringBuilder();
            byte[] bytes;
            int n = (bytes = messageDigest.digest()).length;

            for (int i = 0; i < n; ) {
               byte b = bytes[i];
               Object[] args = new Object[1];
               Byte b2 = b;
               i++;
               args[0] = b2;
               sb.append(String.format("%02x", args));
            }

            return new File(file, "hash_" + sb.toString() + ".png");
         } catch (Throwable e) {
         }
      }

      return file2;
   }

   private boolean hasCustomName() {
      return this.itemStack.has(DataComponents.CUSTOM_NAME);
   }

   public boolean hasTexture(boolean flag) {
      if (this.getOrLoadTexture(flag) != null) {
         return true;
      } else {
         return false;
      }
   }

   public DynamicTexture getOrLoadTexture(boolean param1) {
MapItemSavedData data = MapItem.getSavedData(this.itemStack, Globals.mc.level);
MapInstance inst = null;
if (data != null) {
   int id = this.itemStack.get(DataComponents.MAP_ID).id();
   it.unimi.dsi.fastutil.ints.Int2ObjectMap<MapInstance> maps = ((org.rusherhack.client.api.accessors.render.IMixinMapTextureManager)Globals.mc.getMapTextureManager()).getMaps();
   if (maps.containsKey(id)) {
      inst = maps.get(id);
      if (!param1) {
         return inst.texture;
      }
   }
}
if (inst != null && !this.loadedFromMemory) {
   this.loadFromMapInstance(inst);
   return this.dynamicTexture;
}
if (this.dynamicTexture != null) {
   return this.dynamicTexture;
}
if (this.hasCustomName() && this.extraTooltips.cache.getValue()) {
   File file = this.getCacheFile();
   if (file.exists()) {
      try (com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(java.nio.file.Files.newInputStream(file.toPath()))) {
         this.uploadImage(img);
         return this.dynamicTexture;
      } catch (java.io.IOException e) {
         this.extraTooltips.getLogger().warn("Failed to read map file {0}", new Object[]{file.getName(), e});
      }
   }
}
return null;
   }

   public void renderPart(GuiGraphics graphics, double d, double d2) {
      if (this.isFilledMap()) {
         MapItemSavedData mapItemSavedData = MapItem.getSavedData(this.itemStack, Globals.mc.level);
         Matrix3x2fStack pose = graphics.pose();
         if (mapItemSavedData != null) {
            pose.pushMatrix();
            pose.translate((float)d, (float)d2);
            Globals.mc.getMapRenderer().extractRenderState(this.itemStack.get(DataComponents.MAP_ID), mapItemSavedData, mapRenderState);
            graphics.submitMapRenderState(mapRenderState);
            pose.popMatrix();
            this.lastRenderTime = System.currentTimeMillis();
         } else {
            if (this.getOrLoadTexture(true) != null) {
               pose.pushMatrix();
               pose.translate((float)d, (float)d2);
               graphics.blit(RenderPipelines.GUI_TEXTURED, this.getIdentifier(), 0, 0, 0.0F, 0.0F, 128, 128, 128, 128);
               pose.popMatrix();
               this.lastRenderTime = System.currentTimeMillis();
            }
         }
      }
   }

   public boolean saveToCache() {
      if (!(Boolean)this.extraTooltips.cache.getValue()) {
         return false;
      }

      if (this.isFilledMap() && this.itemStack.has(DataComponents.CUSTOM_NAME)) {
         DynamicTexture dynamicTexture;
         if ((dynamicTexture = this.getOrLoadTexture(true)) == null) {
            return false;
         }

         if (!this.loadedFromMemory) {
            return false;
         }

         File file = this.getCacheFile();
         if (weakHashMap.getOrDefault(file.getName(), 0L) >= System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(1L)) {
            return false;
         }

         boolean flag;
         try {
            dynamicTexture.getPixels().writeToFile(file);
            weakHashMap.put(file.getName(), System.currentTimeMillis());
            flag = true;
         } catch (Exception e) {
            ILogger logger = this.extraTooltips.getLogger();
            String str = "Unable to save map: " + this.itemStack.getHoverName().getString();
            logger.warn(str, new Object[]{e});
            return false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public ExtraTooltipsMapCache(ExtraTooltips extraTooltips2, ItemStack stack) {
      this.extraTooltips = extraTooltips2;
      this.lastRenderTime = System.currentTimeMillis();
      this.loadedFromMemory = false;
      this.itemStack = stack;
   }

   public boolean isFilledMap() {
      if (this.itemStack != null && this.itemStack.is(Items.FILLED_MAP)) {
         return true;
      } else {
         return false;
      }
   }
}
