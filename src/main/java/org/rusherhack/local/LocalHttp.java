package org.rusherhack.local;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodySubscriber;
import java.net.http.HttpResponse.PushPromiseHandler;
import java.net.http.HttpResponse.ResponseInfo;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Flow.Subscription;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;

public final class LocalHttp extends HttpClient {
   static final LocalHttp INSTANCE = new LocalHttp();

   public static HttpClient client() {
      return INSTANCE;
   }

   public static java.net.http.HttpClient.Builder builder() {
      return new LocalHttp.Builder();
   }

   public static <T> HttpResponse<T> get(URI uri, BodyHandler<T> bodyHandler) throws IOException, InterruptedException {
      return read(HttpRequest.newBuilder(uri).GET().build(), bodyHandler);
   }

   public static <T> HttpResponse<T> post(URI uri, BodyPublisher bodyPublisher, BodyHandler<T> bodyHandler) throws IOException {
      throw new IOException("Remote services are disabled");
   }

   public static <T> HttpResponse<T> read(HttpRequest httpRequest, BodyHandler<T> handler) throws IOException, InterruptedException {
      if (!httpRequest.method().equals("GET")) {
         throw new IOException("Remote services are disabled");
      }

      String str = httpRequest.uri().getPath();
      String str2 = LocalResources.find(str);
      if (str2 == null) {
         throw new IOException("Resource is not included in the bundle");
      }

      byte[] bytes;
      try (InputStream inputStream = LocalHttp.class.getResourceAsStream("/local-resources/" + str2)) {
         if (inputStream == null) {
            throw new FileNotFoundException("Missing bundled resource: " + str2);
         }

         bytes = inputStream.readAllBytes();
      }

      HttpHeaders httpHeaders = HttpHeaders.of(Map.of("content-length", List.of(Integer.toString(bytes.length))), (a, b) -> true);
      ResponseInfo responseInfo = new ResponseInfo() {
         @Override
         public int statusCode() {
            return 200;
         }

         @Override
         public HttpHeaders headers() {
            return httpHeaders;
         }

         @Override
         public Version version() {
            return Version.HTTP_1_1;
         }
      };
      BodySubscriber bodySubscriber = handler.apply(responseInfo);
      bodySubscriber.onSubscribe(new Subscription() {
         @Override
         public void request(long count) {
         }

         @Override
         public void cancel() {
         }
      });
      bodySubscriber.onNext(List.of(ByteBuffer.wrap(bytes)));
      bodySubscriber.onComplete();

      Object obj;
      try {
         obj = bodySubscriber.getBody().toCompletableFuture().get();
      } catch (ExecutionException e) {
         throw new IOException("Could not read bundled resource", e.getCause());
      }

      Object obj2 = obj;
      return new HttpResponse<T>() {
         @Override
         public int statusCode() {
            return 200;
         }

         @Override
         public HttpRequest request() {
            return httpRequest;
         }

         @Override
         public Optional<HttpResponse<T>> previousResponse() {
            return Optional.empty();
         }

         @Override
         public HttpHeaders headers() {
            return httpHeaders;
         }

         @Override
         public T body() {
            return (T)obj2;
         }

         @Override
         public Optional<SSLSession> sslSession() {
            return Optional.empty();
         }

         @Override
         public URI uri() {
            return httpRequest.uri();
         }

         @Override
         public Version version() {
            return Version.HTTP_1_1;
         }
      };
   }

   @Override
   public <T> HttpResponse<T> send(HttpRequest httpRequest, BodyHandler<T> bodyHandler) throws IOException, InterruptedException {
      return read(httpRequest, bodyHandler);
   }

   @Override
   public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest httpRequest, BodyHandler<T> bodyHandler) {
      try {
         return CompletableFuture.completedFuture(read(httpRequest, bodyHandler));
      } catch (Exception e) {
         return CompletableFuture.failedFuture(e);
      }
   }

   @Override
   public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest httpRequest, BodyHandler<T> bodyHandler, PushPromiseHandler<T> pushPromiseHandler) {
      return this.sendAsync(httpRequest, bodyHandler);
   }

   @Override
   public WebSocket.Builder newWebSocketBuilder() {
      throw new UnsupportedOperationException("Remote services are disabled");
   }

   @Override
   public Optional<CookieHandler> cookieHandler() {
      return Optional.empty();
   }

   @Override
   public Optional<Duration> connectTimeout() {
      return Optional.empty();
   }

   @Override
   public Redirect followRedirects() {
      return Redirect.NEVER;
   }

   @Override
   public Optional<ProxySelector> proxy() {
      return Optional.empty();
   }

   @Override
   public SSLContext sslContext() {
      try {
         return SSLContext.getDefault();
      } catch (Exception e) {
         throw new IllegalStateException(e);
      }
   }

   @Override
   public SSLParameters sslParameters() {
      return new SSLParameters();
   }

   @Override
   public Optional<Authenticator> authenticator() {
      return Optional.empty();
   }

   @Override
   public Version version() {
      return Version.HTTP_1_1;
   }

   @Override
   public Optional<Executor> executor() {
      return Optional.empty();
   }

   private static final class Builder implements java.net.http.HttpClient.Builder {
      Builder() {
      }

      public LocalHttp.Builder cookieHandler(CookieHandler cookieHandler) {
         return this;
      }

      public LocalHttp.Builder connectTimeout(Duration duration) {
         return this;
      }

      public LocalHttp.Builder sslContext(SSLContext sslContext) {
         return this;
      }

      public LocalHttp.Builder sslParameters(SSLParameters sslParameters) {
         return this;
      }

      public LocalHttp.Builder executor(Executor executor) {
         return this;
      }

      public LocalHttp.Builder followRedirects(Redirect redirect) {
         return this;
      }

      public LocalHttp.Builder version(Version version) {
         return this;
      }

      public LocalHttp.Builder priority(int n) {
         return this;
      }

      public LocalHttp.Builder proxy(ProxySelector proxySelector) {
         return this;
      }

      public LocalHttp.Builder authenticator(Authenticator authenticator) {
         return this;
      }

      @Override
      public HttpClient build() {
         return LocalHttp.INSTANCE;
      }
   }
}
