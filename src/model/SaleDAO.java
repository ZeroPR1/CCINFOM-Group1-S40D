package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/**
 * Database logic for sales transactions. Every change to a sale also adjusts the
 * product's stock inside one database transaction, so stock and sales never disagree.
 */
public class SaleDAO extends BaseDAO {
  private static final String RAW_COLS =
      "transaction_id, customer_number, staff_id, product_code, quantity, purchase_date, " +
      "discount, unit_price";

  private static final String SELECT =
      "SELECT t.transaction_id, t.customer_number, t.staff_id, t.product_code, t.quantity, " +
      "t.purchase_date, t.discount, t.unit_price, " +
      "CONCAT(c.last_name, ', ', c.first_name) AS customer_name, " +
      "CONCAT(s.last_name, ', ', s.first_name) AS staff_name, p.title " +
      "FROM sales_transaction t " +
      "JOIN customer c ON c.customer_number = t.customer_number " +
      "JOIN staff s ON s.staff_id = t.staff_id " +
      "JOIN product p ON p.product_code = t.product_code ";

  private static Sale readSale(ResultSet rs) throws SQLException {
    return new Sale(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4), rs.getInt(5),
                    rs.getObject(6, LocalDate.class), rs.getBigDecimal(7), rs.getBigDecimal(8));
  }

  private static final RowMapper<SaleRow> MAPPER = rs ->
      new SaleRow(readSale(rs), rs.getString(9), rs.getString(10), rs.getString(11));

  /* ---------- reads ---------- */

  public SaleRow findById(int id) throws DaoException {
    List<SaleRow> found = query(SELECT + "WHERE t.transaction_id = ?", MAPPER, id);

    return found.isEmpty() ? null : found.get(0);
  }

  public List<SaleRow> findAll() throws DaoException {
    return query(SELECT + "ORDER BY t.purchase_date DESC, t.transaction_id DESC", MAPPER);
  }

  /** All transactions processed on one date. */
  public List<SaleRow> findByDate(LocalDate date) throws DaoException {
    return query(SELECT + "WHERE t.purchase_date = ? ORDER BY t.transaction_id", MAPPER, date);
  }

  /* ---------- writes (each one is a single database transaction) ---------- */

  /** Records a sale, takes the quantity out of stock and returns the new transaction id. */
  public int add(Sale s) throws DaoException {
    try (Connection c = DbConnector.getConnection()) {
      c.setAutoCommit(false);

      try {
        requireActiveStaff(c, s.staffId());
        BigDecimal price = takeFromStock(c, s.productCode(), s.quantity());
        int id;

        try (PreparedStatement ps = c.prepareStatement(
            "INSERT INTO sales_transaction (customer_number, staff_id, product_code, quantity, " +
            "purchase_date, discount, unit_price) VALUES (?,?,?,?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS)) {
          bind(ps, s.customerNumber(), s.staffId(), s.productCode(), s.quantity(),
               s.purchaseDate(), s.discount(), price);
          ps.executeUpdate();

          try (ResultSet keys = ps.getGeneratedKeys()) {
            keys.next();
            id = keys.getInt(1);
          }
        }

        c.commit();
        return id;
      } catch (SQLException | DaoException e) {
        c.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw DaoException.from(e);
    }
  }

  /** Edits a sale: the old quantity goes back into stock, the new one is taken out. */
  public boolean update(Sale s) throws DaoException {
    try (Connection c = DbConnector.getConnection()) {
      c.setAutoCommit(false);

      try {
        Sale old = lockSale(c, s.id());

        if (old == null) {
          c.rollback();
          return false;
        }

        if (old.staffId() != s.staffId()) {
          requireActiveStaff(c, s.staffId());
        }

        run(c, "UPDATE product SET stock = stock + ? WHERE product_code = ?",
            old.quantity(), old.productCode());
        BigDecimal currentPrice = takeFromStock(c, s.productCode(), s.quantity());
        // keep the original price unless the sale was moved to a different product
        BigDecimal unit = old.productCode().equals(s.productCode()) ? old.unitPrice() : currentPrice;

        run(c, "UPDATE sales_transaction SET customer_number=?, staff_id=?, product_code=?, " +
               "quantity=?, purchase_date=?, discount=?, unit_price=? WHERE transaction_id=?",
            s.customerNumber(), s.staffId(), s.productCode(), s.quantity(), s.purchaseDate(),
            s.discount(), unit, s.id());
        c.commit();
        return true;
      } catch (SQLException | DaoException e) {
        c.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw DaoException.from(e);
    }
  }

  /** Deletes a sale and returns its quantity to stock. */
  public boolean delete(int id) throws DaoException {
    try (Connection c = DbConnector.getConnection()) {
      c.setAutoCommit(false);

      try {
        Sale old = lockSale(c, id);

        if (old == null) {
          c.rollback();
          return false;
        }

        run(c, "UPDATE product SET stock = stock + ? WHERE product_code = ?",
            old.quantity(), old.productCode());
        run(c, "DELETE FROM sales_transaction WHERE transaction_id = ?", id);
        c.commit();
        return true;
      } catch (SQLException e) {
        c.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw DaoException.from(e);
    }
  }

  /* ---------- helpers that run inside an open transaction ---------- */

  private Sale lockSale(Connection c, int id) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(
        "SELECT " + RAW_COLS + " FROM sales_transaction WHERE transaction_id = ? FOR UPDATE")) {
      ps.setInt(1, id);

      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? readSale(rs) : null;
      }
    }
  }

  /** Locks the product row, checks stock, deducts it, and returns the current price. */
  private BigDecimal takeFromStock(Connection c, String code, int qty) throws SQLException, DaoException {
    int stock;
    BigDecimal price;

    try (PreparedStatement ps = c.prepareStatement(
        "SELECT stock, price FROM product WHERE product_code = ? FOR UPDATE")) {
      ps.setString(1, code);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          throw new DaoException("Product " + code + " does not exist.");
        }

        stock = rs.getInt(1);
        price = rs.getBigDecimal(2);
      }
    }

    if (stock < qty) {
      throw new DaoException("Not enough stock for " + code + ": " + stock + " available, "
                             + qty + " requested.");
    }

    run(c, "UPDATE product SET stock = stock - ? WHERE product_code = ?", qty, code);
    return price;
  }

  private void requireActiveStaff(Connection c, int staffId) throws SQLException, DaoException {
    try (PreparedStatement ps = c.prepareStatement(
        "SELECT activity_status FROM staff WHERE staff_id = ?")) {
      ps.setInt(1, staffId);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          throw new DaoException("Staff member " + staffId + " does not exist.");
        }

        if (!"Active".equals(rs.getString(1))) {
          throw new DaoException("Staff member " + staffId + " is inactive and cannot process transactions.");
        }
      }
    }
  }

  private void run(Connection c, String sql, Object... params) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      bind(ps, params);
      ps.executeUpdate();
    }
  }
}
