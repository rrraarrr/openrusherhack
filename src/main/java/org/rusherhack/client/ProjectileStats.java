package org.rusherhack.client;

public record ProjectileStats(double amount, double amount2, float value, ProjectileType projectileType) {

   public double getAmount2() {
      return this.amount2;
   }

   public float getValue() {
      return this.value;
   }

   public double getAmount() {
      return this.amount;
   }

   public ProjectileType getProjectileType() {
      return this.projectileType;
   }
}
