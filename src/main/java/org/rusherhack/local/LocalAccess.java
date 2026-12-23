package org.rusherhack.local;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.Proxy;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.Collections;
import javax.imageio.ImageIO;

public final class LocalAccess {
   private LocalAccess() {
   }

   public static void requireLocal(URL url) throws IOException {
      String str = url.getProtocol();
      if (!str.equals("file") || url.getHost() != null && !url.getHost().isEmpty()) {
         if (str.equals("jar")) {
            String str2 = url.getFile();
            int n = str2.indexOf("!/");
            if (n > 0) {
               requireLocal(new URL(str2.substring(0, n)));
               return;
            }
         }

         throw new IOException("Remote resources are disabled");
      } else {
         try {
            String str3 = url.toURI().getPath().replace('\\', '/');
            if (str3.startsWith("//") || str3.startsWith("/UNC/")) {
               throw new IOException("Network file paths are disabled");
            }
         } catch (URISyntaxException e) {
            throw new IOException("Invalid resource", e);
         }
      }
   }

   public static InputStream openStream(URL url) throws IOException {
      requireLocal(url);
      return url.openStream();
   }

   public static URLConnection openConnection(URL url) throws IOException {
      requireLocal(url);
      return url.openConnection();
   }

   public static URLConnection openConnection(URL url, Proxy proxy) throws IOException {
      return openConnection(url);
   }

   public static BufferedImage readImage(URL url) throws IOException {
      try (InputStream inputStream = openStream(url)) {
         return ImageIO.read(inputStream);
      }
   }

   public static Process start(ProcessBuilder processBuilder) throws IOException {
      throw new IOException("External process launch is disabled");
   }

   private static boolean denied(Class<?> cls, String str) {
      String name = cls.getName();
      if (!name.startsWith("java.net.http.") || !str.startsWith("send") && !str.contains("WebSocket")) {
         if (name.startsWith("java.net.") || name.startsWith("javax.net.") || name.startsWith("sun.net.")) {
            return str.equals("connect")
               || str.equals("bind")
               || str.equals("accept")
               || str.equals("send")
               || str.equals("receive")
               || str.equals("getByName")
               || str.equals("getAllByName")
               || str.equals("getLocalHost")
               || str.equals("isReachable")
               || str.equals("getInputStream")
               || str.equals("getOutputStream")
               || str.equals("getContent")
               || str.equals("getResponseCode");
         }

         if (!name.startsWith("java.nio.channels.") || !name.contains("Socket") && !name.contains("Datagram")) {
            if (name.startsWith("io.netty.bootstrap.")) {
               return true;
            } else if (name.startsWith("com.mojang.authlib.yggdrasil.") || name.startsWith("com.mojang.authlib.minecraft.client.")) {
               return true;
            } else if (!name.startsWith("java.awt.Desktop") || !str.equals("browse") && !str.equals("mail")) {
               return name.equals("java.lang.Runtime") && str.startsWith("exec")
                  ? true
                  : name.equals("java.lang.ProcessBuilder") && (str.equals("start") || str.equals("startPipeline"));
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private static MethodHandle replacement(Class<?> cls, String str, MethodType methodType, boolean flag) throws ReflectiveOperationException {
      Lookup lookup = MethodHandles.lookup();
      if (HttpClient.class.isAssignableFrom(cls)) {
         if (flag && str.equals("newHttpClient")) {
            return lookup.findStatic(LocalHttp.class, "client", methodType);
         }

         if (flag && str.equals("newBuilder")) {
            return lookup.findStatic(LocalHttp.class, "builder", methodType);
         }

         if (!flag && str.equals("send") && methodType.parameterCount() == 2) {
            MethodHandle methodHandle = lookup.findStatic(LocalHttp.class, "read", methodType);
            return MethodHandles.dropArguments(methodHandle, 0, cls);
         }
      }

      if (cls != URL.class || !str.equals("openStream") && !str.equals("openConnection")) {
         if (cls == ImageIO.class && str.equals("read") && methodType.parameterCount() == 1 && methodType.parameterType(0) == URL.class) {
            return lookup.findStatic(LocalAccess.class, "readImage", methodType);
         } else if (cls == Method.class && str.equals("invoke")) {
            return lookup.findStatic(LocalAccess.class, "invoke", methodType.insertParameterTypes(0, Method.class));
         } else if (denied(cls, str)) {
            MethodType methodType2 = flag ? methodType : methodType.insertParameterTypes(0, cls);
            MethodHandle methodHandle2 = MethodHandles.throwException(methodType2.returnType(), IOException.class).bindTo(new IOException("Remote service is disabled"));
            return MethodHandles.dropArguments(methodHandle2, 0, methodType2.parameterList());
         } else {
            return null;
         }
      } else {
         return lookup.findStatic(LocalAccess.class, str, methodType.insertParameterTypes(0, URL.class));
      }
   }

   public static MethodHandle findVirtual(Lookup lookup, Class<?> cls, String str, MethodType methodType) throws ReflectiveOperationException {
      MethodHandle methodHandle = replacement(cls, str, methodType, false);
      return methodHandle != null ? methodHandle : lookup.findVirtual(cls, str, methodType);
   }

   public static MethodHandle findStatic(Lookup lookup, Class<?> cls, String str, MethodType methodType) throws ReflectiveOperationException {
      MethodHandle methodHandle = replacement(cls, str, methodType, true);
      return methodHandle != null ? methodHandle : lookup.findStatic(cls, str, methodType);
   }

   public static MethodHandle findSpecial(Lookup lookup, Class<?> cls, String str, MethodType methodType, Class<?> cls2) throws ReflectiveOperationException {
      MethodHandle methodHandle = replacement(cls, str, methodType, false);
      return methodHandle != null ? methodHandle : lookup.findSpecial(cls, str, methodType, cls2);
   }

   public static Object invoke(Method method, Object obj, Object[] args) throws ReflectiveOperationException {
      MethodType methodType = MethodType.methodType(method.getReturnType(), method.getParameterTypes());
      MethodHandle methodHandle = replacement(method.getDeclaringClass(), method.getName(), methodType, Modifier.isStatic(method.getModifiers()));
      if (methodHandle == null) {
         return method.invoke(obj, args);
      }

      ArrayList list = new ArrayList();
      if (!Modifier.isStatic(method.getModifiers())) {
         list.add(obj);
      }

      if (args != null) {
         Collections.addAll(list, args);
      }

      try {
         return methodHandle.invokeWithArguments(list);
      } catch (Throwable e) {
         throw new InvocationTargetException(e);
      }
   }
}
