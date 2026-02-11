package service;

import dao.CompetitorDAO;
import model.Competitor;

import java.sql.SQLException;

public class Manager {
    private final CompetitorDAO competitorDAO = new CompetitorDAO();
    private final CompetitorList list = new CompetitorList();
    private final ReportService reportService = new ReportService();

    public void refreshFromDB() throws SQLException {
        list.setAll(competitorDAO.findAll());
    }

    public String finalReport() {
        return reportService.buildFinalReport(list);
    }

    public String shortDetailsById(int competitorId) throws SQLException {
        Competitor c = competitorDAO.findById(competitorId);
        return (c == null) ? "Invalid Competitor ID." : c.getShortDetails();
    }

    public CompetitorList getList() {
        return list;
    }
}
