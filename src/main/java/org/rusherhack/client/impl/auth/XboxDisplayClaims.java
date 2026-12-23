package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class XboxDisplayClaims {
   @SerializedName("uhs")
   public String userHash;

   private XboxDisplayClaims() {
   }
}
