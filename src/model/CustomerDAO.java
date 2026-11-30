package model;

import java.time.LocalDate;
import java.util.List;

/** Database logic for customer records. */
public class CustomerDAO extends BaseDAO {
  private static final String SELECT =
      "SELECT customer_number, last_name, first_name, email, registration_date FROM customer ";

  private static final RowMapper<Customer> MAPPER = rs -> new Customer(
      rs.getInt("customer_number"), rs.getString("last_name"), rs.getString("first_name"),
      rs.getString("email"), rs.getObject("registration_date", LocalDate.class));

  public void add(Customer c) throws DaoException {
    execute("INSERT INTO customer (last_name, first_name, email, registration_date) VALUES (?,?,?,?)",
            c.lastName(), c.firstName(), c.email(), c.registrationDate());
  }

  public boolean update(Customer c) throws DaoException {
    return execute("UPDATE customer SET last_name=?, first_name=?, email=?, registration_date=? " +
                   "WHERE customer_number=?",
                   c.lastName(), c.firstName(), c.email(), c.registrationDate(), c.number()) > 0;
  }

  public boolean delete(int number) throws DaoException {
    return execute("DELETE FROM customer WHERE customer_number=?", number) > 0;
  }

  public Customer findById(int number) throws DaoException {
    List<Customer> found = query(SELECT + "WHERE customer_number=?", MAPPER, number);

    return found.isEmpty() ? null : found.get(0);
  }

  public List<Customer> findAll() throws DaoException {
    return query(SELECT + "ORDER BY last_name, first_name", MAPPER);
  }

  /** Customers who registered during the given month and year. */
  public List<Customer> registeredIn(int month, int year) throws DaoException {
    LocalDate from = LocalDate.of(year, month, 1);

    return query(SELECT + "WHERE registration_date >= ? AND registration_date < ? " +
                 "ORDER BY registration_date, last_name", MAPPER, from, from.plusMonths(1));
  }
}
