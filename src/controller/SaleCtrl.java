package controller;

import java.util.List;
import model.CustomerDAO;
import model.ProductDAO;
import model.Sale;
import model.SaleDAO;
import model.SaleRow;
import model.Staff;
import model.StaffDAO;
import view.UiUtil;
import view.panels.SalesPanel;

public class SaleCtrl {
  private final SalesPanel view;
  private final SaleDAO dao;
  private final CustomerDAO customers;
  private final StaffDAO staff;
  private final ProductDAO products;

  public SaleCtrl(SalesPanel view, SaleDAO dao, CustomerDAO customers, StaffDAO staff,
                  ProductDAO products, Staff loggedIn) {
    this.view = view;
    this.dao = dao;
    this.customers = customers;
    this.staff = staff;
    this.products = products;
    view.setCurrentStaff(loggedIn.id());

    view.getAddBtn().addActionListener(e -> guard(this::add));
    view.getUpdateBtn().addActionListener(e -> guard(this::update));
    view.getDeleteBtn().addActionListener(e -> guard(this::delete));
    view.getClearBtn().addActionListener(e -> view.clearForm());
    view.getViewByIdBtn().addActionListener(e -> guard(this::viewById));
    view.getShowAllBtn().addActionListener(e -> guard(this::refresh));
    view.getApplyFilterBtn().addActionListener(e -> guard(this::filterByDate));
    view.getResetFilterBtn().addActionListener(e -> guard(() -> { view.resetFilters(); refresh(); }));
  }

  private void guard(Guard.Action a) {
    Guard.run(view::showError, a);
  }

  /** Reloads the drop-downs (so new customers/products and stock levels show) and the table. */
  public void refresh() throws Exception {
    view.setLookups(customers.findAll(), staff.filter("Active", null), products.findAll());
    view.showSales(dao.findAll());
  }

  private void add() throws Exception {
    int id = dao.add(view.readForm(false));
    view.clearForm();
    refresh();
    view.setStatus("Transaction " + id + " recorded and stock updated.");
  }

  private void update() throws Exception {
    Sale s = view.readForm(true);

    if (!dao.update(s)) {
      throw new IllegalArgumentException("Transaction " + s.id() + " no longer exists.");
    }

    view.clearForm();
    refresh();
    view.setStatus("Transaction " + s.id() + " updated and stock adjusted.");
  }

  private void delete() throws Exception {
    int id = UiUtil.parseId(view.getIdText(), "Transaction ID");

    if (view.confirm("Delete transaction " + id + "? Its quantity will be returned to stock.")
        && dao.delete(id)) {
      view.clearForm();
      refresh();
      view.setStatus("Transaction " + id + " deleted and stock restored.");
    }
  }

  private void viewById() throws Exception {
    int id = UiUtil.parseInt(view.getSearchText(), "Transaction ID", 1, Integer.MAX_VALUE);
    SaleRow row = dao.findById(id);
    view.showSales(row == null ? List.of() : List.of(row));

    if (row == null) {
      view.setStatus("No transaction with ID " + id + ".");
    } else {
      view.selectIfSingle();
    }
  }

  private void filterByDate() throws Exception {
    view.showSales(dao.findByDate(UiUtil.parseDate(view.getFilterDate(), "Date")));
  }
}
