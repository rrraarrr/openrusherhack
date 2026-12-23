package org.rusherhack.core.command.exceptions;

public final class DispatchException extends Exception {
   public DispatchException(String str) {
      super(str);
   }

   public DispatchException(String str, Throwable t) {
      super(str, t);
   }
}
