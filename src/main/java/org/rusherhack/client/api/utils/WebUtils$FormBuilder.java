package org.rusherhack.client.api.utils;

import java.net.URLEncoder;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public final class WebUtils$FormBuilder {
   private final LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<>();

   public WebUtils$FormBuilder add(String str, String str2) {
      this.linkedHashMap.put(str, str2);
      return this;
   }

   public static WebUtils$FormBuilder create() {
      return new WebUtils$FormBuilder();
   }

   public BodyPublisher buildPublisher() {
      return BodyPublishers.ofString(this.build());
   }

   private WebUtils$FormBuilder() {
   }

   public String build() {
      StringBuilder sb = new StringBuilder();

      for (Iterator it = this.linkedHashMap.entrySet().iterator(); it.hasNext(); ) {
         Entry entry = (Entry)it.next();
         if (!sb.isEmpty()) {
            sb.append("&");
         }

         sb.append(URLEncoder.encode((String)entry.getKey(), StandardCharsets.UTF_8));
         sb.append("=");
         sb.append(URLEncoder.encode((String)entry.getValue(), StandardCharsets.UTF_8));
      }

      return sb.toString();
   }
}
