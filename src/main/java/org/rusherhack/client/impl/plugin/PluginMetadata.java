package org.rusherhack.client.impl.plugin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.SharedConstants;

public final class PluginMetadata {
   private String[] strings;
   private String version;
   private String description;
   private String[] strings2;
   private String name = null;
   private String[] strings3;
   private String[] strings4;
   private String uRL;
   private final String pluginClass;

   public void setMixinConfigs(String[] strings5) {
      this.strings4 = strings5;
   }

   @Override
   public String toString() {
      String str = this.pluginClass;
      String str2 = this.name;
      String str3 = this.version;
      String str4 = Arrays.toString(this.strings2);
      String str5 = this.description;
      String str6 = this.uRL;
      String str7 = Arrays.toString(this.strings);
      String str8 = Arrays.toString(this.strings4);
      return "CorePluginMetadata[pluginClass="
         + str
         + ", name="
         + str2
         + ", version="
         + str3
         + ", supportedMinecraftVersions="
         + str4
         + ", description="
         + str5
         + ", url="
         + str6
         + ", authors="
         + str7
         + ", mixinConfigs="
         + str8
         + "]";
   }

   public String[] getAccessWideners() {
      return this.strings3;
   }

   public String getName() {
      return this.name;
   }

   public void setMinecraftVersions(String[] strings5) {
      this.strings2 = strings5;
   }

   public PluginMetadata(String str) {
      this.version = null;
      this.description = null;
      this.uRL = null;
      this.strings = null;
      this.strings2 = new String[]{SharedConstants.getCurrentVersion().name()};
      this.strings3 = this.strings4 = null;
      this.pluginClass = str;
   }

   public void setAuthors(String[] strings5) {
      this.strings = strings5;
   }

   public void setUrl(String str) {
      this.uRL = str;
   }

   public String[] getAuthors() {
      return this.strings;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      }

      if (obj != null && obj.getClass() == this.getClass()) {
         PluginMetadata pluginMetadata = (PluginMetadata)obj;
         if (Objects.equals(this.pluginClass, pluginMetadata.pluginClass) && Objects.equals(this.name, pluginMetadata.name) && Objects.equals(this.version, pluginMetadata.version)) {
            String[] strings5 = pluginMetadata.strings2;
            if (Arrays.equals(this.strings2, strings5) && Objects.equals(this.description, pluginMetadata.description)) {
               String[] strings6 = pluginMetadata.strings;
               if (Arrays.equals(this.strings, strings6)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public String getVersion() {
      return this.version;
   }

   public String getPluginClass() {
      return this.pluginClass;
   }

   public String[] getMinecraftVersions() {
      return this.strings2;
   }

   public String[] getMixinConfigs() {
      return this.strings4;
   }

   public void setVersion(String str) {
      this.version = str;
   }

   public String getUrl() {
      return this.uRL;
   }

   public void setDescription(String str) {
      this.description = str;
   }

   public void setName(String str) {
      this.name = str;
   }

   public JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("Plugin-Class", this.pluginClass);
      json.addProperty("Name", this.name);
      if (this.version != null) {
         json.addProperty("Version", this.version);
      }

      if (this.description != null) {
         json.addProperty("Description", this.description);
      }

      if (this.uRL != null) {
         json.addProperty("URL", this.uRL);
      }

      JsonArray array = new JsonArray();
      String[] strings5 = this.strings;
      int n = this.strings.length;

      for (int i = 0; i < n; ) {
         String str = strings5[i];
         i++;
         array.add(str);
      }

      json.add("Authors", array);
      JsonArray array2 = new JsonArray();
      String[] strings6 = this.strings2;
      int n2 = this.strings2.length;

      for (int j = 0; j < n2; ) {
         String str2 = strings6[j];
         j++;
         array2.add(str2);
      }

      json.add("Minecraft-Versions", array2);
      if (this.strings4 != null && this.strings4.length > 0) {
         JsonArray array3 = new JsonArray();
         String[] strings7 = this.strings4;
         int n3 = this.strings4.length;

         for (int k = 0; k < n3; ) {
            String str3 = strings7[k];
            k++;
            array3.add(str3);
         }

         json.add("Mixin-Configs", array3);
      }

      if (this.strings3 != null && this.strings3.length > 0) {
         JsonArray array4 = new JsonArray();
         String[] strings8 = this.strings3;
         int n4 = this.strings3.length;

         for (int m = 0; m < n4; ) {
            String str4 = strings8[m];
            m++;
            array4.add(str4);
         }

         json.add("Access-Wideners", array4);
      }

      return json;
   }

   @Override
   public int hashCode() {
      Object[] args = new Object[6];
      args[0] = this.pluginClass;
      args[1] = this.name;
      args[2] = this.version;
      args[3] = Arrays.hashCode(this.strings2);
      args[4] = this.description;
      args[5] = Arrays.hashCode(this.strings);
      return Objects.hash(args);
   }

   public String getDescription() {
      return this.description;
   }

   public void setAccessWideners(String[] strings5) {
      this.strings3 = strings5;
   }
}
