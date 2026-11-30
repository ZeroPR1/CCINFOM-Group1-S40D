package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** One sales transaction. unitPrice is the price at the time of sale. */
public record Sale(int id, int customerNumber, int staffId, String productCode, int quantity,
                   LocalDate purchaseDate, BigDecimal discount, BigDecimal unitPrice) {
  /** quantity x unit price, less the percentage discount. */
  public BigDecimal total() {
    BigDecimal gross = unitPrice.multiply(BigDecimal.valueOf(quantity));
    BigDecimal factor = BigDecimal.ONE.subtract(discount.divide(BigDecimal.valueOf(100)));

    return gross.multiply(factor).setScale(2, RoundingMode.HALF_UP);
  }
}
