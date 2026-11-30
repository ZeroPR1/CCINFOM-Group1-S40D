package model;

import java.sql.SQLException;

/** A database problem described in words a user can understand. */
public class DaoException extends Exception {
  public DaoException(String message) {
    super(message);
  }

  public DaoException(String message, Throwable cause) {
    super(message, cause);
  }

  public static DaoException from(SQLException e) {
    String state = e.getSQLState() == null ? "" : e.getSQLState();

    if (state.startsWith("08")) {
      return new DaoException("Cannot connect to the database. Check that MySQL is running and that "
                              + "db.properties has the right URL, user and password.", e);
    }

    switch (e.getErrorCode()) {
      case 1062:
        return new DaoException("Duplicate record: the product code, email, or title/artist/format "
                                + "combination already exists.", e);
      case 1451:
        return new DaoException("Cannot delete: this record is used by other records "
                                + "(for example, sales transactions).", e);
      case 1452:
        return new DaoException("Invalid reference: the customer, staff member or product does not exist.", e);
      case 3819:
        return new DaoException("A value is out of the allowed range (check quantity, price, stock, "
                                + "discount and format/category).", e);
      case 1146:
        return new DaoException("Tables are missing. Run sql/schema.sql first.", e);
      default:
        return new DaoException("Database error: " + e.getMessage(), e);
    }
  }
}
