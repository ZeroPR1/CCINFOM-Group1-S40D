package controller;

import model.DaoException;
import model.ReportDAO;
import model.ReportResult;
import view.panels.ReportPanel;
import view.panels.ReportsView;

public class ReportCtrl {
  private interface Generator {
    ReportResult run(int month, int year) throws DaoException;
  }

  public ReportCtrl(ReportsView view, ReportDAO dao) {
    wire(view.getFormatSales(), dao::monthlyFormatSales);
    wire(view.getStaffPerformance(), dao::monthlyStaffPerformance);
    wire(view.getCustomerPurchases(), dao::monthlyCustomerPurchases);
    wire(view.getProductPerformance(), dao::monthlyProductPerformance);
  }

  private void wire(ReportPanel panel, Generator generator) {
    panel.getGenerateBtn().addActionListener(e -> Guard.run(panel::showError,
        () -> panel.showResult(generator.run(panel.getMonth(), panel.getYear()))));
  }
}
