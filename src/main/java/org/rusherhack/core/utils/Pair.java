package org.rusherhack.core.utils;

public final class Pair<A, B> {
   private B b;
   private A a;

   public void setA(A a2) {
      this.a = (A)a2;
   }

   public A getA() {
      return this.a;
   }

   public Pair(A a2, B b2) {
      this.a = (A)a2;
      this.b = (B)b2;
   }

   public B getB() {
      return this.b;
   }

   public void setB(B b2) {
      this.b = (B)b2;
   }
}
