package org.rusherhack.core.event.subscribe;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;
import org.rusherhack.client.impl.plugin.JarEntryHelper;
import org.rusherhack.core.event.type.Event;
import org.rusherhack.local.LocalAccess;

public final class MethodSubscriber extends SubscriberBase {
   private static MethodSubscriber$LookupHandler lookupHandler;
   private final Consumer<Object> consumer;
   private static final Object[] f = null;
   private static final String[] g = null;

   @Override
   public void invoke(Event event) {
      this.consumer.accept(event);
   }

   static {
      try {
         lookupHandler = new MethodSubscriber$ModernLookupHandler();
      } catch (Exception e) {
         lookupHandler = new MethodSubscriber$LegacyLookupHandler();
      }
   }

   public MethodSubscriber(Object obj, Subscribe subscribe, Method method) {
      super(obj, subscribe);
      try {
         Class<?> cls = obj instanceof Class<?> c ? c : obj.getClass();
         boolean flag = Modifier.isStatic(method.getModifiers());
         Lookup lookup = lookupHandler.lookup(cls);
         MethodType methodType = MethodType.methodType(void.class, method.getParameterTypes()[0]);
         String varName = JarEntryHelper.b(method.getName(), cls, methodType.parameterArray());
         MethodHandle methodHandle = flag
            ? lookup.findStatic(cls, varName, methodType)
            : lookup.findVirtual(cls, varName, methodType);
         MethodType methodType2 = flag
            ? MethodType.methodType(Consumer.class)
            : MethodType.methodType(Consumer.class, cls);
         CallSite cs = LambdaMetafactory.metafactory(lookup, "accept", methodType2, MethodType.methodType(void.class, Object.class), methodHandle, methodType);
         MethodHandle methodHandle2 = cs.getTarget();
         this.consumer = flag ? (Consumer<Object>)methodHandle2.invokeExact() : (Consumer<Object>)methodHandle2.bindTo(obj).invokeExact();
      } catch (Throwable t) {
         throw new RuntimeException(t);
      }
   }

   private static int e(long l, long l2) {
      long l3 = l ^ (l2 << 48 | l2);
      int n = (int)(l3 >>> 46);
      if (g[n] != null) {
         return n;
      }

      Object obj = f[n];
      if (!(obj instanceof String)) {
         return n;
      }


      byte b = switch ((int)(l3 >>> 42 & 63L)) {
         case 0 -> 34;
         case 1 -> 38;
         case 2 -> 31;
         case 3 -> 7;
         case 4 -> 26;
         case 5 -> 25;
         case 6 -> 1;
         case 7 -> 52;
         case 8 -> 57;
         case 9 -> 3;
         case 10 -> 48;
         case 11 -> 24;
         case 12 -> 35;
         case 13 -> 17;
         case 14 -> 5;
         case 15 -> 51;
         case 16 -> 49;
         case 17 -> 53;
         case 18 -> 62;
         case 19 -> 29;
         case 20 -> 2;
         case 21 -> 18;
         case 22 -> 0;
         case 23 -> 42;
         case 24 -> 15;
         case 25 -> 32;
         case 26 -> 36;
         case 27 -> 19;
         case 28 -> 8;
         case 29 -> 39;
         case 30 -> 37;
         case 31 -> 16;
         case 32 -> 63;
         case 33 -> 60;
         case 34 -> 43;
         case 35 -> 20;
         case 36 -> 30;
         case 37 -> 46;
         case 38 -> 50;
         case 39 -> 21;
         case 40 -> 11;
         case 41 -> 40;
         case 42 -> 12;
         case 43 -> 47;
         case 44 -> 14;
         case 45 -> 54;
         case 46 -> 61;
         case 47 -> 4;
         case 48 -> 10;
         case 49 -> 6;
         case 50 -> 13;
         case 51 -> 33;
         case 52 -> 9;
         case 53 -> 41;
         case 54 -> 55;
         case 55 -> 23;
         case 56 -> 45;
         case 57 -> 56;
         case 58 -> 22;
         case 59 -> 44;
         case 60 -> 28;
         case 61 -> 58;
         case 62 -> 59;
         default -> 27;
      };
      int[] ints = new int[6];

      for (int i = 0; i < 6; i++) {
         int n2 = 7 * (5 - i);
         int n3 = (int)(l3 >>> n2 & 127L);
         int n4 = n3 - b;
         if (n4 < 0) {
            n4 += 128;
         }

         ints[i] = n4;
      }

      char[] chars = ((String)obj).toCharArray();

      for (int j = 0; j < chars.length; j++) {
         int n5 = ints[j % ints.length];
         if (n5 == 0) {
            break;
         }

         chars[j] = (char)(chars[j] ^ n5);
      }

      g[n] = new String(chars);
      return n;
   }

   private static Class f(long l, long l2) {
      int n = e(l, l2);
      Object obj = f[n];

      try {
         if (obj instanceof String) {
            Class cls = Class.forName(g[n]);
            f[n] = cls;
            return cls;
         }
      } catch (Exception e2) {
         throw new RuntimeException(e2.toString());
      }

      return (Class)obj;
   }

   private static Method c(Class cls, String str, Class cls2, int n, Class[] classArray) {
      label33:
      for (Method method : cls.getDeclaredMethods()) {
         if (method.getName().equals(str) && method.getReturnType() == cls2) {
            Class[] classArray2 = method.getParameterTypes();
            if (classArray2.length == n) {
               for (int i = 0; i < n; i++) {
                  if (classArray2[i] != classArray[i]) {
                     continue label33;
                  }
               }

               return method;
            }
         }
      }

      return null;
   }

   private static Method d(Class cls, String str, Class cls2, int n, Class[] classArray) {
      Method method = c(cls, str, cls2, n, classArray);
      if (method != null) {
         return method;
      }

      Class[] classArray2 = cls.getInterfaces();
      if (classArray2 != null) {
         for (int i = 0; i < classArray2.length; i++) {
            Method method2 = d(classArray2[i], str, cls2, n, classArray);
            if (method2 != null) {
               return method2;
            }
         }
      }

      return null;
   }

   private static Method h(long l, long l2) {
      int n = e(l, l2);
      Object obj = f[n];
      if (!(obj instanceof String)) {
         return (Method)obj;
      }

      String str = g[n];
      int n2 = str.indexOf(8);
      Class cls = f(Long.parseLong(str.substring(0, n2), 36), 0L);
      int n3 = str.indexOf(8, ++n2);
      String str2 = str.substring(n2, n3);
      int n4 = -1;
      int n5 = n3;

      do {
         n4++;
         n5++;
      } while ((n5 = str.indexOf(8, n5)) > -1);

      int n6;
      Class[] classArray = new Class[n6 = n4 - 1];
      Class cls2 = null;
      int n7 = n3 + 1;

      for (int i = 0; i < n4; i++) {
         int n8 = str.indexOf(8, n7);
         cls2 = f(Long.parseLong(str.substring(n7, n8), 36), 0L);
         if (i < n6) {
            classArray[i] = cls2;
         }

         n7 = n8 + 1;
      }

      Class cls3 = cls;

      while (true) {
         Method method = c(cls3, str2, cls2, n6, classArray);
         if (method != null) {
            f[n] = method;
            return method;
         }

         if (cls3.getName().equals("java.lang.Object")) {
            break;
         }

         if ((cls3 = cls3.getSuperclass()) == null) {
            Class cls4 = f(1417911913232806L, 0L);
            break;
         }
      }

      Class cls5 = cls;

      while (true) {
         Class[] classArray2;
         if ((classArray2 = cls5.getInterfaces()) != null) {
            for (int j = 0; j < classArray2.length; j++) {
               Method method2 = d(classArray2[j], str2, cls2, n6, classArray);
               if (method2 != null) {
                  f[n] = method2;
                  return method2;
               }
            }
         }

         if (cls5.getName().equals("java.lang.Object")) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchMethodException in ").append(cls.getName()).append(' ').append(cls2.getName()).append(' ').append(str2).append('(');
            int n9 = 0;

            while (n9 < n6) {
               stringBuffer.append(classArray[n9].getName());
               if (++n9 < n6) {
                  stringBuffer.append(", ");
               }
            }

            stringBuffer.append(')');
            throw new RuntimeException(stringBuffer.toString());
         }

         if ((cls5 = cls5.getSuperclass()) == null) {
            cls5 = f(1417911913232806L, 0L);
         }
      }
   }

   private static Object[] c() {
      return new Object[0];
   }

   private static Object[] a(Object obj, Object obj2, Object obj3) {
      return new Object[]{obj, obj2, obj3};
   }

   private static Object[] a(Object obj, Object obj2) {
      return new Object[]{obj, obj2};
   }

   private static Object[] a(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
      return new Object[]{obj, obj2, obj3, obj4, obj5, obj6};
   }

   private static Object[] a(Object obj) {
      return new Object[]{obj};
   }
}
