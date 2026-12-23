package org.rusherhack.net.fabricmc.mapping.reader.v2;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TinyV2Factory {
   public static void visit(BufferedReader reader, TinyVisitor visitor) throws IOException, MappingParseException {
      String str;
      int n;
      boolean flag;
      try {
         TinyMetadata tinyMetadata = readMetadata(reader);
         n = tinyMetadata.getNamespaces().size();
         flag = tinyMetadata.getProperties().containsKey("escaped-names");
         visitor.start(tinyMetadata);
         str = reader.readLine();
      } catch (RuntimeException e) {
         throw new MappingParseException("Error in the header!", e);
      }

      int n2 = -1;
      TinyV2Factory.TinyState[] tinyStates = new TinyV2Factory.TinyState[4];

      while (str != null) {
         try {
            int n3 = countIndent(str);
            if (n3 > n2 + 1) {
               throw new IllegalArgumentException("Broken indent! Maximum " + (n2 + 1) + ", actual " + n3);
            }

            if (n3 <= n2) {
               visitor.pop(n2 - n3 + 1);
            }

            n2 = n3;
            String[] strings = str.split("\t", -1);
            TinyV2Factory.TinyState tinyState = TinyV2Factory.TinyState.get(n3, strings[n3]);
            if (!tinyState.checkPartCount(n3, strings.length, n)) {
               throw new IllegalArgumentException("Wrong number of parts for definition of a " + tinyState + "!");
            }

            if (!tinyState.checkStack(tinyStates, n3)) {
               throw new IllegalStateException("Invalid stack " + Arrays.toString(tinyStates) + " for a " + tinyState + " at position" + n3 + "!");
            }

            tinyStates[n3] = tinyState;
            tinyState.visit(visitor, strings, n3, flag);
         } catch (RuntimeException e2) {
            throw new MappingParseException("Error on line \"" + str + "\"!", e2);
         }

         str = reader.readLine();
      }

      if (n2 > -1) {
         visitor.pop(n2 + 1);
      }
   }

   public static TinyMetadata readMetadata(BufferedReader reader) throws IOException, IllegalArgumentException {
      String str = reader.readLine();
      if (str == null) {
         throw new IllegalArgumentException("Empty reader!");
      }

      String[] strings = str.split("\t", -1);
      if (strings.length >= 5 && strings[0].equals("tiny")) {
         int n;
         try {
            n = Integer.parseInt(strings[1]);
         } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid major version!", e);
         }

         int n2;
         try {
            n2 = Integer.parseInt(strings[2]);
         } catch (NumberFormatException e2) {
            throw new IllegalArgumentException("Invalid minor version!", e2);
         }

         LinkedHashMap linkedHashMap = new LinkedHashMap();
         reader.mark(8192);

         String str2;
         while ((str2 = reader.readLine()) != null) {
            switch (countIndent(str2)) {
               case 0:
                  reader.reset();
                  return makeHeader(n, n2, strings, linkedHashMap);
               case 1:
                  String[] strings2 = str2.split("\t", -1);
                  linkedHashMap.put(strings2[1], strings2.length == 2 ? null : strings2[2]);
                  reader.mark(8192);
                  break;
               default:
                  throw new IllegalArgumentException("Invalid indent in header! Encountered \"" + str2 + "\"!");
            }
         }

         return makeHeader(n, n2, strings, linkedHashMap);
      } else {
         throw new IllegalArgumentException("Unsupported format!");
      }
   }

   private static int countIndent(String st) {
      int len = st.length();
      int ret = 0;

      while (ret < len && st.charAt(ret) == '\t') {
         ret++;
      }

      return ret;
   }

   private static TinyV2Factory.TinyHeader makeHeader(int major, int minor, String[] parts, Map<String, String> props) {
      List<String> list = new ArrayList<>();
      Map<String, Integer> map = new HashMap<>();

      for (int i = 3; i < parts.length; i++) {
         list.add(parts[i]);
         map.put(parts[i], i - 3);
      }

      return new TinyV2Factory.TinyHeader(
         major, minor, Collections.unmodifiableList(list), Collections.unmodifiableMap(map), Collections.unmodifiableMap(new HashMap<>(props))
      );
   }

   private static String unescapeOpt(String raw, boolean escapedStrings) {
      return escapedStrings ? unescape(raw) : raw;
   }

   private static String unescape(String str) {
      int pos = str.indexOf(92);
      if (pos < 0) {
         return str;
      }

      StringBuilder ret = new StringBuilder(str.length() - 1);
      int start = 0;

      do {
         ret.append(str, start, pos);
         if (++pos >= str.length()) {
            throw new RuntimeException("incomplete escape sequence at the end");
         }

         int type;
         if ((type = "\\nr0t".indexOf(str.charAt(pos))) < 0) {
            throw new RuntimeException("invalid escape character: \\" + str.charAt(pos));
         }

         ret.append("\\\n\r\u0000\t".charAt(type));
         start = pos + 1;
      } while ((pos = str.indexOf(92, start)) >= 0);

      ret.append(str, start, str.length());
      return ret.toString();
   }

   private TinyV2Factory() {
   }

   static String access$100(String x0, boolean x1) {
      return unescapeOpt(x0, x1);
   }

   static String access$300(String x0) {
      return unescape(x0);
   }

   private static final class PartGetter implements MappingGetter {
      private final int offset;
      private final String[] parts;
      private final boolean escapedStrings;

      PartGetter(int offset, String[] parts, boolean escapedStrings) {
         this.offset = offset;
         this.parts = parts;
         this.escapedStrings = escapedStrings;
      }

      @Override
      public String get(int namespace) {
         int index = this.offset + namespace;

         while (this.parts[index].isEmpty()) {
            index--;
         }

         return TinyV2Factory.access$100(this.parts[index], this.escapedStrings);
      }

      @Override
      public String getRaw(int namespace) {
         return TinyV2Factory.access$100(this.parts[this.offset + namespace], this.escapedStrings);
      }

      @Override
      public String[] getRawNames() {
         if (!this.escapedStrings) {
            return Arrays.copyOfRange(this.parts, this.offset, this.parts.length);
         }

         String[] ret = new String[this.parts.length - this.offset];

         for (int i = 0; i < ret.length; i++) {
            ret[i] = TinyV2Factory.access$300(this.parts[i + this.offset]);
         }

         return ret;
      }

      @Override
      public String[] getAllNames() {
         String[] ret = this.getRawNames();

         for (int i = 1; i < ret.length; i++) {
            if (ret[i].isEmpty()) {
               ret[i] = ret[i - 1];
            }
         }

         return ret;
      }
   }

   private static final class TinyHeader implements TinyMetadata {
      private final int majorVersion;
      private final int minorVersion;
      private final List<String> namespaces;
      private final Map<String, Integer> mapper;
      private final Map<String, String> properties;

      TinyHeader(int majorVersion, int minorVersion, List<String> namespaces, Map<String, Integer> mapper, Map<String, String> properties) {
         this.majorVersion = majorVersion;
         this.minorVersion = minorVersion;
         this.namespaces = namespaces;
         this.mapper = mapper;
         this.properties = properties;
      }

      @Override
      public int getMajorVersion() {
         return this.majorVersion;
      }

      @Override
      public int getMinorVersion() {
         return this.minorVersion;
      }

      @Override
      public List<String> getNamespaces() {
         return this.namespaces;
      }

      @Override
      public Map<String, String> getProperties() {
         return this.properties;
      }

      @Override
      public int index(String namespace) {
         return this.mapper.getOrDefault(namespace, -1);
      }
   }

   private enum TinyState {
      CLASS(1) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            return currentIndent == 0;
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushClass(this.makeGetter(parts, indent, escapedStrings));
         }
      },
      FIELD(2) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            return currentIndent == 1 && stack[currentIndent - 1] == CLASS;
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushField(this.makeGetter(parts, indent, escapedStrings), TinyV2Factory.access$100(parts[indent + 1], escapedStrings));
         }
      },
      METHOD(2) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            return currentIndent == 1 && stack[currentIndent - 1] == CLASS;
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushMethod(this.makeGetter(parts, indent, escapedStrings), TinyV2Factory.access$100(parts[indent + 1], escapedStrings));
         }
      },
      PARAMETER(2) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            return currentIndent == 2 && stack[currentIndent - 1] == METHOD;
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushParameter(this.makeGetter(parts, indent, escapedStrings), Integer.parseInt(parts[indent + 1]));
         }
      },
      LOCAL_VARIABLE(4) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            return currentIndent == 2 && stack[currentIndent - 1] == METHOD;
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushLocalVariable(
               this.makeGetter(parts, indent, escapedStrings),
               Integer.parseInt(parts[indent + 1]),
               Integer.parseInt(parts[indent + 2]),
               Integer.parseInt(parts[indent + 3])
            );
         }
      },
      COMMENT(2, false) {
         @Override
         boolean checkStack(TinyV2Factory.TinyState[] stack, int currentIndent) {
            if (currentIndent == 0) {
               return false;
            }

            switch (stack[currentIndent - 1]) { case CLASS: case FIELD: case METHOD: case PARAMETER: case LOCAL_VARIABLE: return true; default: return false; }
         }

         @Override
         void visit(TinyVisitor visitor, String[] parts, int indent, boolean escapedStrings) {
            visitor.pushComment(TinyV2Factory.access$300(parts[indent + 1]));
         }
      };

      final int actualParts;
      final boolean namespaced;
      private static final TinyV2Factory.TinyState[] $VALUES = new TinyV2Factory.TinyState[]{CLASS, FIELD, METHOD, PARAMETER, LOCAL_VARIABLE, COMMENT};

      TinyState(int actualParts) {
         this(actualParts, true);
      }

      TinyState(int actualParts, boolean namespaced) {
         this.actualParts = actualParts;
         this.namespaced = namespaced;
      }

      static TinyV2Factory.TinyState get(int indent, String identifier) {
         switch (identifier) {
            case "c":
               return indent == 0 ? CLASS : COMMENT;
            case "m":
               return METHOD;
            case "f":
               return FIELD;
            case "p":
               return PARAMETER;
            case "v":
               return LOCAL_VARIABLE;
            default:
               throw new IllegalArgumentException("Invalid identifier \"" + identifier + "\"!");
         }
      }

      boolean checkPartCount(int indent, int partCount, int namespaceCount) {
         return partCount - indent == (this.namespaced ? namespaceCount + this.actualParts : this.actualParts);
      }

      abstract boolean checkStack(TinyV2Factory.TinyState[] tinyStates, int n);

      abstract void visit(TinyVisitor tinyVisitor, String[] strings, int n, boolean flag);

      MappingGetter makeGetter(String[] parts, int indent, boolean escapedStrings) {
         return new TinyV2Factory.PartGetter(indent + this.actualParts, parts, escapedStrings);
      }
   }
}
