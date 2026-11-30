package model;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Queries behind the four monthly reports and the dashboard. */
public class ReportDAO extends BaseDAO {
  /** Revenue of one transaction row (alias t): quantity x price at sale, less % discount. */
  private static final String REVENUE = "t.quantity * t.unit_price * (1 - t.discount / 100)";

  private static String money(BigDecimal v) {
    return new DecimalFormat("#,##0.00").format(v == null ? BigDecimal.ZERO : v);
  }

  /* ---------- 1. Monthly Format Sales Report (Catera) ---------- */

  /** Sales per format, grouped under Music / Movie with a subtotal each and a grand total. */
  public ReportResult monthlyFormatSales(int month, int year) throws DaoException {
    LocalDate from = LocalDate.of(year, month, 1);
    List<Object[]> data = query(
        "SELECT p.media_category, p.`format`, SUM(t.quantity), SUM(" + REVENUE + ") " +
        "FROM sales_transaction t JOIN product p ON p.product_code = t.product_code " +
        "WHERE t.purchase_date >= ? AND t.purchase_date < ? " +
        "GROUP BY p.media_category, p.`format` ORDER BY p.media_category, p.`format`",
        rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4)},
        from, from.plusMonths(1));

    List<Object[]> rows = new ArrayList<>();
    String current = null;
    int catQty = 0, totalQty = 0;
    BigDecimal catSales = BigDecimal.ZERO, totalSales = BigDecimal.ZERO;

    for (Object[] d : data) {
      String category = (String) d[0];

      if (current != null && !current.equals(category)) {
        rows.add(new Object[]{"Subtotal", current, catQty, money(catSales)});
        catQty = 0;
        catSales = BigDecimal.ZERO;
      }

      current = category;
      catQty += (Integer) d[2];
      totalQty += (Integer) d[2];
      catSales = catSales.add((BigDecimal) d[3]);
      totalSales = totalSales.add((BigDecimal) d[3]);
      rows.add(new Object[]{category, d[1], d[2], money((BigDecimal) d[3])});
    }

    if (current != null) {
      rows.add(new Object[]{"Subtotal", current, catQty, money(catSales)});
      rows.add(new Object[]{"TOTAL", "All categories", totalQty, money(totalSales)});
    }

    return new ReportResult(new String[]{"Category", "Format", "Units Sold", "Sales (PHP)"}, rows);
  }

  /* ---------- 2. Monthly Staff Performance Report (Yu) ---------- */

  /** Every staff member with their transaction count and revenue (zero when they sold nothing). */
  public ReportResult monthlyStaffPerformance(int month, int year) throws DaoException {
    LocalDate from = LocalDate.of(year, month, 1);
    List<Object[]> data = query(
        "SELECT s.staff_id, CONCAT(s.last_name, ', ', s.first_name), s.`role`, " +
        "COUNT(t.transaction_id), COALESCE(SUM(" + REVENUE + "), 0) " +
        "FROM staff s LEFT JOIN sales_transaction t ON t.staff_id = s.staff_id " +
        "AND t.purchase_date >= ? AND t.purchase_date < ? " +
        "GROUP BY s.staff_id, s.last_name, s.first_name, s.`role` " +
        "ORDER BY 5 DESC, s.last_name, s.first_name",
        rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getBigDecimal(5)},
        from, from.plusMonths(1));

    List<Object[]> rows = new ArrayList<>();
    int totalTx = 0;
    BigDecimal totalSales = BigDecimal.ZERO;

    for (Object[] d : data) {
      totalTx += (Integer) d[3];
      totalSales = totalSales.add((BigDecimal) d[4]);
      rows.add(new Object[]{d[0], d[1], d[2], d[3], money((BigDecimal) d[4])});
    }

    if (!rows.isEmpty()) {
      rows.add(new Object[]{"TOTAL", "", "", totalTx, money(totalSales)});
    }

    return new ReportResult(new String[]{"Staff ID", "Staff Name", "Role", "Transactions", "Revenue (PHP)"}, rows);
  }

  /* ---------- 3. Monthly Customer Purchase Report (Marquez) ---------- */

  /** Customers who bought something that month: purchases made and amount spent. */
  public ReportResult monthlyCustomerPurchases(int month, int year) throws DaoException {
    LocalDate from = LocalDate.of(year, month, 1);
    List<Object[]> data = query(
        "SELECT c.customer_number, CONCAT(c.last_name, ', ', c.first_name), " +
        "COUNT(t.transaction_id), SUM(" + REVENUE + ") " +
        "FROM customer c JOIN sales_transaction t ON t.customer_number = c.customer_number " +
        "WHERE t.purchase_date >= ? AND t.purchase_date < ? " +
        "GROUP BY c.customer_number, c.last_name, c.first_name " +
        "ORDER BY 4 DESC, c.last_name, c.first_name",
        rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4)},
        from, from.plusMonths(1));

    List<Object[]> rows = new ArrayList<>();
    int totalPurchases = 0;
    BigDecimal totalSpent = BigDecimal.ZERO;

    for (Object[] d : data) {
      totalPurchases += (Integer) d[2];
      totalSpent = totalSpent.add((BigDecimal) d[3]);
      rows.add(new Object[]{d[0], d[1], d[2], money((BigDecimal) d[3])});
    }

    if (!rows.isEmpty()) {
      rows.add(new Object[]{"TOTAL", "", totalPurchases, money(totalSpent)});
    }

    return new ReportResult(new String[]{"Customer #", "Customer Name", "Purchases Made", "Total Spent (PHP)"}, rows);
  }

  /* ---------- 4. Monthly Product Performance Report (Panganiban) ---------- */

  /** Each title that sold during the month with the total quantity sold. */
  public ReportResult monthlyProductPerformance(int month, int year) throws DaoException {
    LocalDate from = LocalDate.of(year, month, 1);
    List<Object[]> data = query(
        "SELECT p.product_code, p.title, p.artist_director, p.`format`, SUM(t.quantity) " +
        "FROM product p JOIN sales_transaction t ON t.product_code = p.product_code " +
        "WHERE t.purchase_date >= ? AND t.purchase_date < ? " +
        "GROUP BY p.product_code, p.title, p.artist_director, p.`format` " +
        "ORDER BY 5 DESC, p.title",
        rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)},
        from, from.plusMonths(1));

    List<Object[]> rows = new ArrayList<>();
    int totalQty = 0;

    for (Object[] d : data) {
      totalQty += (Integer) d[4];
      rows.add(d);
    }

    if (!rows.isEmpty()) {
      rows.add(new Object[]{"TOTAL", "", "", "", totalQty});
    }

    return new ReportResult(new String[]{"Product Code", "Title", "Artist / Director", "Format", "Quantity Sold"}, rows);
  }

  /* ---------- dashboard ---------- */

  public Map<String, String> dashboardStats() throws DaoException {
    LocalDate today = LocalDate.now();
    LocalDate monthStart = today.withDayOfMonth(1);
    Object[] r = query(
        "SELECT (SELECT COUNT(*) FROM product), " +
        "(SELECT COUNT(*) FROM product WHERE stock = 0), " +
        "(SELECT COALESCE(SUM(stock), 0) FROM product), " +
        "(SELECT COUNT(*) FROM customer), " +
        "(SELECT COUNT(*) FROM staff WHERE activity_status = 'Active'), " +
        "(SELECT COUNT(*) FROM sales_transaction WHERE purchase_date = ?), " +
        "(SELECT COALESCE(SUM(" + REVENUE + "), 0) FROM sales_transaction t WHERE t.purchase_date = ?), " +
        "(SELECT COALESCE(SUM(" + REVENUE + "), 0) FROM sales_transaction t " +
        " WHERE t.purchase_date >= ? AND t.purchase_date < ?)",
        rs -> new Object[]{rs.getInt(1), rs.getInt(2), rs.getLong(3), rs.getInt(4), rs.getInt(5),
                           rs.getInt(6), rs.getBigDecimal(7), rs.getBigDecimal(8)},
        today, today, monthStart, monthStart.plusMonths(1)).get(0);

    Map<String, String> stats = new LinkedHashMap<>();
    stats.put("Product titles", String.valueOf(r[0]));
    stats.put("Out of stock", String.valueOf(r[1]));
    stats.put("Units in stock", String.valueOf(r[2]));
    stats.put("Customers", String.valueOf(r[3]));
    stats.put("Active staff", String.valueOf(r[4]));
    stats.put("Transactions today", String.valueOf(r[5]));
    stats.put("Sales today (PHP)", money((BigDecimal) r[6]));
    stats.put("Sales this month (PHP)", money((BigDecimal) r[7]));
    return stats;
  }
}
