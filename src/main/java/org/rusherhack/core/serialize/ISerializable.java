package org.rusherhack.core.serialize;

public interface ISerializable<T> {
   T serialize();

   boolean deserialize(T t);

   default boolean shouldSerialize(boolean flag) {
      return true;
   }

   @Deprecated(forRemoval = true)
   default boolean shouldAutoSave() {
      return true;
   }
}
