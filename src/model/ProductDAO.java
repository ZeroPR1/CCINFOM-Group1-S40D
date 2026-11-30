package model;

import java.util.ArrayList;
import java.util.List;

/** Database logic for product records. */
public class ProductDAO extends BaseDAO {
  private static final String SELECT =
      "SELECT product_code, title, artist_director, `format`, media_category, genre, " +
      "total_run_time, stock, price FROM product ";

  private static final RowMapper<Product> MAPPER = rs -> new Product(
      rs.getString("product_code"), rs.getString("title"), rs.getString("artist_director"),
      rs.getString("format"), rs.getString("media_category"), rs.getString("genre"),
      rs.getInt("total_run_time"), rs.getInt("stock"), rs.getBigDecimal("price"));

  public void add(Product p) throws DaoException {
    execute("INSERT INTO product (product_code, title, artist_director, `format`, media_category, " +
            "genre, total_run_time, stock, price) VALUES (?,?,?,?,?,?,?,?,?)",
            p.code(), p.title(), p.artistDirector(), p.format(), p.category(), p.genre(),
            p.runTime(), p.stock(), p.price());
  }

  /** @return false when no product has that code */
  public boolean update(Product p) throws DaoException {
    return execute("UPDATE product SET title=?, artist_director=?, `format`=?, media_category=?, " +
                   "genre=?, total_run_time=?, stock=?, price=? WHERE product_code=?",
                   p.title(), p.artistDirector(), p.format(), p.category(), p.genre(),
                   p.runTime(), p.stock(), p.price(), p.code()) > 0;
  }

  public boolean delete(String code) throws DaoException {
    return execute("DELETE FROM product WHERE product_code=?", code) > 0;
  }

  public Product findById(String code) throws DaoException {
    List<Product> found = query(SELECT + "WHERE product_code=?", MAPPER, code);

    return found.isEmpty() ? null : found.get(0);
  }

  public List<Product> findAll() throws DaoException {
    return query(SELECT + "ORDER BY title, `format`", MAPPER);
  }

  /**
   * Filters by format, media category and stock status.
   * Any argument that is null or "All" is ignored; stockStatus is "In stock" or "Out of stock".
   */
  public List<Product> filter(String format, String category, String stockStatus) throws DaoException {
    StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
    List<Object> params = new ArrayList<>();

    if (isSet(format)) {
      sql.append(" AND `format` = ?");
      params.add(format);
    }

    if (isSet(category)) {
      sql.append(" AND media_category = ?");
      params.add(category);
    }

    if ("In stock".equals(stockStatus)) {
      sql.append(" AND stock > 0");
    } else if ("Out of stock".equals(stockStatus)) {
      sql.append(" AND stock = 0");
    }

    sql.append(" ORDER BY title, `format`");
    return query(sql.toString(), MAPPER, params.toArray());
  }
}
