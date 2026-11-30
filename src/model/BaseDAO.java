package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Small helpers shared by every DAO so each one stays short. */
abstract class BaseDAO {
  interface RowMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }

  protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws DaoException {
    try (Connection c = DbConnector.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
      bind(ps, params);

      try (ResultSet rs = ps.executeQuery()) {
        List<T> out = new ArrayList<>();

        while (rs.next()) {
          out.add(mapper.map(rs));
        }

        return out;
      }
    } catch (SQLException e) {
      throw DaoException.from(e);
    }
  }

  protected int execute(String sql, Object... params) throws DaoException {
    try (Connection c = DbConnector.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
      bind(ps, params);
      return ps.executeUpdate();
    } catch (SQLException e) {
      throw DaoException.from(e);
    }
  }

  static void bind(PreparedStatement ps, Object... params) throws SQLException {
    for (int i = 0; i < params.length; i++) {
      ps.setObject(i + 1, params[i]);
    }
  }

  protected static boolean isSet(String filter) {
    return filter != null && !filter.isBlank() && !"All".equalsIgnoreCase(filter);
  }
}
