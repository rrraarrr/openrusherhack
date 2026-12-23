package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class XboxAuthResponse {
   @SerializedName("xui")
   public XboxDisplayClaims[] xui;

   private XboxAuthResponse() {
   }
}
