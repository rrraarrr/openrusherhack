package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;
import java.util.UUID;

public final class MinecraftProfileResponse {
   @SerializedName("id")
   public UUID uUID;
   @SerializedName("name")
   public String name;

   private MinecraftProfileResponse() {
   }
}
