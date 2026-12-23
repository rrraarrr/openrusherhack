package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public class AuthResponseBase {
   @SerializedName("error")
   public String error = "";
   @SerializedName("error_description")
   public String errorDescription = "";

   public boolean hasError() {
      if (!this.error.isEmpty()) {
         return true;
      } else {
         return false;
      }
   }
}
