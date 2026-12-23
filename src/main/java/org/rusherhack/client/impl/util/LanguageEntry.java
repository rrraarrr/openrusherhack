package org.rusherhack.client.impl.util;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

public record LanguageEntry(AtomicReference<Path> atomicReference, String text, String text2) {
   public String getText() {
      return this.text;
   }

   public String getText2() {
      return this.text2;
   }

   public AtomicReference<Path> getAtomicReference() {
      return this.atomicReference;
   }
}
