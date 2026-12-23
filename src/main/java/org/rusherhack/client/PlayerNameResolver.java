package org.rusherhack.client;

import com.google.gson.JsonObject;
import java.net.URI;
import java.util.HashMap;
import org.rusherhack.client.api.utils.WebUtils;

public final class PlayerNameResolver {
   private static final HashMap<String, String> hashMap = new HashMap<>();

   public static String resolveUsername(String str) {
      if (hashMap.containsKey(str)) {
         return hashMap.get(str);
      }

      hashMap.put(str, "Trying to resolve username");
      CryptoUtils.submitTask(
         () -> {

            try {
               String str2 = WebUtils.sendGetRequest(
                     URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + str), WebUtils.ofJson(JsonObject.class)
                  )
                  .body()
                  .get("name")
                  .getAsString();
               hashMap.put(str, str2);
            } catch (Exception e) {
               hashMap.put(str, str);
               String str3 = "Failed to resolve username for " + str;
               RusherHackClient.logger.warn(str3, new Object[]{e});
            }
         }
      );
      return str;
   }
}
