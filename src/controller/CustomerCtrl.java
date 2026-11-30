package controller;

import java.util.List;
import model.Customer;
import model.CustomerDAO;
import view.UiUtil;
import view.panels.CustomerPanel;

public class CustomerCtrl {
  private final CustomerPanel view;
  private final CustomerDAO dao;

  public CustomerCtrl(CustomerPanel view, CustomerDAO dao) {
    this.view = view;
    this.dao = dao;

    view.getAddBtn().addActionListener(e -> guard(this::add));
    view.getUpdateBtn().addActionListener(e -> guard(this::update));
    view.getDeleteBtn().addActionListener(e -> guard(this::delete));
    view.getClearBtn().addActionListener(e -> view.clearForm());
    view.getViewByIdBtn().addActionListener(e -> guard(this::viewById));
    view.getShowAllBtn().addActionListener(e -> guard(this::refresh));
    view.getApplyFilterBtn().addActionListener(e -> guard(
        () -> view.showCustomers(dao.registeredIn(view.getFilterMonth(), view.getFilterYear()))));
    view.getResetFilterBtn().addActionListener(e -> guard(() -> { view.resetFilters(); refresh(); }));
  }

  private void guard(Guard.Action a) {
    Guard.run(view::showError, a);
  }

  public void refresh() throws Exception {
    view.showCustomers(dao.findAll());
  }

  private void add() throws Exception {
    dao.add(view.readForm(false));
    view.clearForm();
    refresh();
    view.setStatus("Customer added.");
  }

  private void update() throws Exception {
    Customer c = view.readForm(true);

    if (!dao.update(c)) {
      throw new IllegalArgumentException("Customer " + c.number() + " no longer exists.");
    }

    view.clearForm();
    refresh();
    view.setStatus("Customer " + c.number() + " updated.");
  }

  private void delete() throws Exception {
    int number = UiUtil.parseId(view.getNumberText(), "Customer number");

    if (view.confirm("Delete customer " + number + "?") && dao.delete(number)) {
      view.clearForm();
      refresh();
      view.setStatus("Customer " + number + " deleted.");
    }
  }

  private void viewById() throws Exception {
    int number = UiUtil.parseInt(view.getSearchText(), "Customer number", 1, Integer.MAX_VALUE);
    Customer c = dao.findById(number);
    view.showCustomers(c == null ? List.of() : List.of(c));

    if (c == null) {
      view.setStatus("No customer with number " + number + ".");
    } else {
      view.selectIfSingle();
    }
  }
}
