package model;

/** A sale together with the names needed to display it. */
public record SaleRow(Sale sale, String customerName, String staffName, String productTitle) {
}
