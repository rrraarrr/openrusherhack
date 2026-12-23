package org.rusherhack.client.impl.auth;

public final class XboxLiveAuth extends XboxAuthRequest {
   public XboxLiveAuth(String str) {
      super("http://auth.xboxlive.com", "JWT", new XboxTokenRequest(str));
   }
}
