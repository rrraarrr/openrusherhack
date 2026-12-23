package org.rusherhack.net.fabricmc.mapping.reader.v2;

public interface MappingGetter {
   String get(int n);

   String getRaw(int n);

   String[] getRawNames();

   String[] getAllNames();
}
