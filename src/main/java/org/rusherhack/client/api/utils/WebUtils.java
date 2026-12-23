package org.rusherhack.client.api.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodySubscribers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.SharedConstants;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.local.LocalHttp;

public final class WebUtils {
   public static final String USER_AGENT = "RusherHack-Client/" + RusherHackAPI.getVersion() + "/" + SharedConstants.getCurrentVersion().name();
   public static final Gson GSON = new GsonBuilder().registerTypeAdapter(UUID.class, new WebUtils$UUIDSerializer()).create();
   public static final HttpClient HTTP_CLIENT = LocalHttp.builder().connectTimeout(Duration.ofSeconds(10L)).followRedirects(Redirect.NORMAL).build();
   public static final String LEGIT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/98.0.4758.102 Safari/537.36";
   public static final Pattern URL_PATTERN = Pattern.compile(
      "((?:[a-z0-9]{2,}:\\/\\/)?(?:(?:[0-9]{1,3}\\.){3}[0-9]{1,3}|(?:[-\\w_]{1,}\\.[a-z]{2,}?))(?::[0-9]{1,5})?.*?(?=[!\"§ \n]|$))", 2
   );

   public static Builder newJsonPostRequest(URI uri, String str) {
      return newRequestBuilder(uri).POST(BodyPublishers.ofString(str)).header("Content-Type", "application/json; charset=utf-8");
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   public static <T> HttpResponse<T> sendCheckedGetRequest(URI uri, BodyHandler<T> bodyHandler) {
      try {
         return LocalHttp.get(uri, bodyHandler);
      } catch (Exception e) {
         throw sneaky(e);
      }
   }

   public static <T> HttpResponse<T> sendRequest(HttpRequest httpRequest, BodyHandler<T> bodyHandler) {
      try {
         return LocalHttp.read(httpRequest, bodyHandler);
      } catch (Exception e) {
         throw sneaky(e);
      }
   }

   public static Builder newRequestBuilder(URI uri) {
      return HttpRequest.newBuilder(uri).header("User-Agent", USER_AGENT);
   }

   public static <T> HttpResponse<T> sendPostRequest(URI uri, BodyPublisher bodyPublisher, BodyHandler<T> bodyHandler) {
      try {
         return LocalHttp.post(uri, bodyPublisher, bodyHandler);
      } catch (Exception e) {
         throw sneaky(e);
      }
   }

   public static <T> HttpResponse<T> sendGetRequest(URI uri, BodyHandler<T> bodyHandler) {
      try {
         return LocalHttp.get(uri, bodyHandler);
      } catch (Exception e) {
         throw sneaky(e);
      }
   }

   public static BodyHandler<JsonElement> ofJson() {
      return ofJson(JsonElement.class);
   }

   public static Builder newFormPostRequest(URI uri, WebUtils$FormBuilder formBuilder) {
      return newRequestBuilder(uri).POST(BodyPublishers.ofString(formBuilder.build())).header("Content-Type", "application/x-www-form-urlencoded; charset=utf-8");
   }

   public static Builder newJsonPostRequest(URI uri, JsonElement element) {
      return newJsonPostRequest(uri, GSON.toJson(element));
   }

   public static <T> BodyHandler<T> ofJson(Class<T> cls) {
      return a -> {
         Class cls2 = cls;
         return BodySubscribers.mapping(BodySubscribers.ofString(StandardCharsets.UTF_8), a2 -> {
            String str = a2;
            return (T)GSON.fromJson(str, cls2);
         });
      };
   }
}
