package org.rusherhack.core.event.subscribe;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.rusherhack.local.LocalAccess;

public final class MethodSubscriber$LegacyLookupHandler extends MethodSubscriber$LookupHandler {
   private static final Object[] c = null;
   private static final String[] d = null;

   @Override
   public Lookup lookup(Class<?> cls) {
      try {
         Lookup lookup = MethodHandles.lookup().in(cls);
         Field field = Lookup.class.getDeclaredField("allowedModes");
         field.setAccessible(true);
         field.setInt(lookup, -1);
         return lookup;
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static int a(long l, long l2) {
      long l3 = l ^ (l2 << 48 | l2);
      int n = (int)(l3 >>> 46);
      if (d[n] != null) {
         return n;
      }

      Object obj = c[n];
      if (!(obj instanceof String)) {
         return n;
      }


      byte b = switch ((int)(l3 >>> 42 & 63L)) {
         case 0 -> 12;
         case 1 -> 2;
         case 2 -> 48;
         case 3 -> 25;
         case 4 -> 22;
         case 5 -> 44;
         case 6 -> 50;
         case 7 -> 18;
         case 8 -> 34;
         case 9 -> 53;
         case 10 -> 0;
         case 11 -> 56;
         case 12 -> 32;
         case 13 -> 15;
         case 14 -> 1;
         case 15 -> 37;
         case 16 -> 49;
         case 17 -> 31;
         case 18 -> 28;
         case 19 -> 10;
         case 20 -> 4;
         case 21 -> 33;
         case 22 -> 9;
         case 23 -> 42;
         case 24 -> 39;
         case 25 -> 14;
         case 26 -> 11;
         case 27 -> 8;
         case 28 -> 24;
         case 29 -> 35;
         case 30 -> 63;
         case 31 -> 21;
         case 32 -> 17;
         case 33 -> 23;
         case 34 -> 29;
         case 35 -> 43;
         case 36 -> 60;
         case 37 -> 62;
         case 38 -> 26;
         case 39 -> 46;
         case 40 -> 38;
         case 41 -> 55;
         case 42 -> 19;
         case 43 -> 47;
         case 44 -> 52;
         case 45 -> 7;
         case 46 -> 59;
         case 47 -> 3;
         case 48 -> 36;
         case 49 -> 16;
         case 50 -> 45;
         case 51 -> 30;
         case 52 -> 13;
         case 53 -> 57;
         case 54 -> 51;
         case 55 -> 61;
         case 56 -> 54;
         case 57 -> 40;
         case 58 -> 6;
         case 59 -> 20;
         case 60 -> 58;
         case 61 -> 41;
         case 62 -> 27;
         default -> 5;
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

      d[n] = new String(chars);
      return n;
   }

   private static Class b(long l, long l2) {
      int n = a(l, l2);
      Object obj = c[n];

      try {
         if (obj instanceof String) {
            Class cls = Class.forName(d[n]);
            c[n] = cls;
            return cls;
         }
      } catch (Exception e) {
         throw new RuntimeException(e.toString());
      }

      return (Class)obj;
   }

   private static Method a(Class cls, String str, Class cls2, int n, Class[] classArray) {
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

   private static Method b(Class cls, String str, Class cls2, int n, Class[] classArray) {
      Method method = a(cls, str, cls2, n, classArray);
      if (method != null) {
         return method;
      }

      Class[] classArray2 = cls.getInterfaces();
      if (classArray2 != null) {
         for (int i = 0; i < classArray2.length; i++) {
            Method method2 = b(classArray2[i], str, cls2, n, classArray);
            if (method2 != null) {
               return method2;
            }
         }
      }

      return null;
   }

   private static Method d(long l, long l2) {
      int n = a(l, l2);
      Object obj = c[n];
      if (!(obj instanceof String)) {
         return (Method)obj;
      }

      String str = d[n];
      int n2 = str.indexOf(8);
      Class cls = b(Long.parseLong(str.substring(0, n2), 36), 0L);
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
         cls2 = b(Long.parseLong(str.substring(n7, n8), 36), 0L);
         if (i < n6) {
            classArray[i] = cls2;
         }

         n7 = n8 + 1;
      }

      Class cls3 = cls;

      while (true) {
         Method method = a(cls3, str2, cls2, n6, classArray);
         if (method != null) {
            c[n] = method;
            return method;
         }

         if (cls3.getName().equals("java.lang.Object")) {
            break;
         }

         if ((cls3 = cls3.getSuperclass()) == null) {
            Class cls4 = b(435224180859432L, 0L);
            break;
         }
      }

      Class cls5 = cls;

      while (true) {
         Class[] classArray2;
         if ((classArray2 = cls5.getInterfaces()) != null) {
            for (int j = 0; j < classArray2.length; j++) {
               Method method2 = b(classArray2[j], str2, cls2, n6, classArray);
               if (method2 != null) {
                  c[n] = method2;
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
            cls5 = b(435224180859432L, 0L);
         }
      }
   }

   private static Object[] b() {
      return new Object[0];
   }

   private static Object[] a(Object obj) {
      return new Object[]{obj};
   }
}
