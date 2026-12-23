package org.rusherhack.client.api.system;

public interface IFieldRegistry {
   <T> T accessField(Object obj, String str);

   void registerField(Object obj, String str, IFieldRegistry$Accessor accessor);
}
