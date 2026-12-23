package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DataResult.Success;
import java.io.File;
import java.io.FileWriter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.config.JsonConfiguration;

public final class ExtraTooltipsShulkerCache {
   public final ExtraTooltips extraTooltips;
   public final NonNullList<ItemStack> items;

   private File getCacheFile() {
      String str = (Globals.mc.getCurrentServer() == null ? "singleplayer" : Globals.mc.getCurrentServer().ip).replace(":", "_");
      return new File(ExtraTooltips.file2, str + "__" + Globals.mc.player.getUUID() + ".json");
   }

   public NonNullList<ItemStack> load() {
this.items.clear();
if (Globals.mc.player == null || Globals.mc.level == null) {
   return null;
}
File file = this.getCacheFile();
if (!file.exists()) {
   return null;
}
try (com.google.gson.stream.JsonReader reader = JsonConfiguration.GSON.newJsonReader(new java.io.FileReader(file))) {
   JsonObject obj = JsonConfiguration.GSON.fromJson(reader, JsonObject.class);
   for (int i = 0; i < this.items.size(); i++) {
      com.google.gson.JsonElement el = obj.get(String.valueOf(i));
      if (el != null) {
         String snbt = el.getAsJsonObject().get("nbt").getAsString();
         CompoundTag tag = snbt.equals("null") ? null : NbtUtils.snbtToStructure(snbt);
         if (tag != null) {
            DataResult<ItemStack> res = ItemStack.CODEC.parse(Globals.mc.level.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag);
            if (res instanceof Success<ItemStack> ok) {
               this.items.set(i, ok.value());
            }
         }
      }
   }
   return this.items;
} catch (Throwable t) {
   this.extraTooltips.getLogger().warn("Failed to read enderchest cache", new Object[]{t});
   return null;
}
   }

   public ExtraTooltipsShulkerCache(ExtraTooltips extraTooltips2) {
      super();
      int n = 27;
      this.extraTooltips = extraTooltips2;
      this.items = NonNullList.withSize(n, ItemStack.EMPTY);
   }

   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   public void save() {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         JsonObject json = new JsonObject();

         for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack;
            if (!(stack = this.items.get(i)).isEmpty()) {
               JsonObject json2;
               (json2 = new JsonObject()).addProperty("item", stack.getItem().toString());
               DataResult dataResult;
               Object obj;
               if ((dataResult = ItemStack.CODEC.encodeStart(Globals.mc.level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack)) instanceof Success
                  && (obj = ((Success)dataResult).value()) instanceof CompoundTag) {
                  CompoundTag compoundTag = (CompoundTag)obj;
                  json2.addProperty("nbt", NbtUtils.structureToSnbt(compoundTag));
                  json.add(String.valueOf(i), json2);
               }
            }
         }

         try {
            File file = this.getCacheFile();
            file.createNewFile();
            try (JsonWriter jsonWriter = JsonConfiguration.GSON.newJsonWriter(new FileWriter(file))) {
               JsonConfiguration.GSON.toJson(json, jsonWriter);
            }
         } catch (java.io.IOException e2) {
            throw sneaky(e2);
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }
}
