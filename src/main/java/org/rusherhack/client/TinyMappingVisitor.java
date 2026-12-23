package org.rusherhack.client;

import org.rusherhack.net.fabricmc.mapping.reader.v2.MappingGetter;
import org.rusherhack.net.fabricmc.mapping.reader.v2.TinyVisitor;

public final class TinyMappingVisitor implements TinyVisitor {
   @Override
   public void pushField(MappingGetter mappingGetter, String str) {
      String str2 = mappingGetter.get(0);
      String str3 = mappingGetter.get(1);
      MappingsHelper.stringMap2.put(str2, str3);
   }

   @Override
   public void pushMethod(MappingGetter mappingGetter, String str) {
      String str2 = mappingGetter.get(0);
      String str3 = mappingGetter.get(1);
      MappingsHelper.stringMap.put(str2, str3);
   }

   @Override
   public void pushClass(MappingGetter mappingGetter) {
      String str = mappingGetter.get(0);
      String str2 = mappingGetter.get(1);
      MappingsHelper.stringMap3.put(str, str2);
   }
}
