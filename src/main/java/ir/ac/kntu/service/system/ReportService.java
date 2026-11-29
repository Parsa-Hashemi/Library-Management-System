package ir.ac.kntu.service.system;

import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.service.items.ItemService;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public final class ReportService {

    private static final String TD="  <td>";
    private static final String ROW_START = "<tr><td>";
    private static final String CELL = "</td><td>";
    private static final String ROW_END = "</td></tr>";
    private static final String TABLE_END = "</table></div>";
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy");

    private ReportService() {
    }

    public static void generateSellerReport(Seller seller) {
        String fileName = "report_" + seller.getCompanyName() + ".html";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writeReportHeader(writer, seller);

            writeReportTable(writer, seller);

            writer.write("<br><br><hr>");

            writeReportGraph(writer, seller);

            writer.write("</body></html>");
            System.out.println("HTML report created successfully: " + fileName);

        } catch (IOException e) {
            System.out.println("Error creating HTML report!");
        }
    }

    private static void writeReportHeader(BufferedWriter writer, Seller seller) throws IOException {
        writer.write("<html><head><meta charset='UTF-8'></head>");
        writer.write("<body style='direction: ltr; font-family: sans-serif; padding: 20px; background-color: #f8f9fa;'>");
        writer.write("<h1>Financial Performance Report: " + seller.getCompanyName() + "</h1>");
        writer.write("<p><b>Wallet Balance:</b> " + seller.getWallet().getBalance() + " Tomans</p><hr>");
    }

    private static void writeReportTable(BufferedWriter writer, Seller seller) throws IOException {
        writer.write("<h3>Your Items List:</h3>");
        writer.write("<table border='1' cellpadding='10' style='border-collapse: collapse; width: 100%; background-color: #ffffff;'>");
        writer.write("<tr style='background-color: #2c3e50; color: #ffffff;'><th>Item ID</th><th>Item Name</th><th>Sales Count</th><th>Total Borrowers (Chart)</th></tr>");

        for (String itemId : seller.getMyItemIds()) {
            Item item = ItemService.findItemById(itemId);

            int totalBorrowers = 1;
            int salesCount = 1;
            String itemName = "Sample Item Name";

            if (item != null) {
                totalBorrowers = item.getTotalBorrows();
                salesCount = item.getTotalCopies();
                itemName = item.getTitle();
            }

            String chartBar = "";
            for (int i = 0; i < totalBorrowers; i++) {
                chartBar += "&#9632;";
            }

            writer.write("<tr>");
            writer.write(TD + itemId + "</td>");
            writer.write(TD + itemName + "</td>");
            writer.write(TD + salesCount + " people</td>");
            writer.write("  <td style='color: blue;'>" + chartBar + " (" + totalBorrowers + ")</td>");
            writer.write("</tr>");
        }
        writer.write("</table>");
    }

    private static void writeReportGraph(BufferedWriter writer, Seller seller) throws IOException {
        writer.write("<h3>Sales Visual Chart</h3>");
        writer.write("<div style='background-color: #ffffff; padding: 20px; border: 1px solid #ddd; border-radius: 8px; max-width: 500px;'>");

        for (String itemId : seller.getMyItemIds()) {
            Item item = ItemService.findItemById(itemId);

            int totalBorrowers = 1;
            int salesCount = 1;

            if (item != null) {
                totalBorrowers = item.getTotalBorrows();
                salesCount = item.getTotalCopies();
            }

            int barWidth = (totalBorrowers * 100) / salesCount;
            if (barWidth > 100) {
                barWidth = 100;
            }

            writer.write("<div style='margin-bottom: 15px;'>");
            writer.write("  <div style='font-size: 14px; margin-bottom: 5px; color: #333;'><b>" + itemId + "</b> (" + salesCount + " sales)</div>");
            writer.write("  <div style='background-color: #e0e0e0; border-radius: 4px; width: 100%; height: 20px;'>");
            writer.write("    <div style='background-color: #3498db; height: 100%; border-radius: 4px; width: " + barWidth + "%;'></div>");
            writer.write("  </div>");
            writer.write("</div>");
        }
        writer.write("</div>");
    }

    public static String generateManagerReport(Manager manager)
            throws IOException {
        String fileName =
                "manager_financial_report_" + manager.getId() + ".html";
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(fileName))) {
            writeManagerHeader(writer, manager);
            writeFinancialTable(writer, manager);
            writeBorrowChart(writer);
            writeRevenueChart(writer);
            writer.write("</body></html>");
        }
        return fileName;
    }

    private static void writeManagerHeader(
            BufferedWriter writer, Manager manager
    ) throws IOException {
        writer.write("""
                <html>
                <head>
                  <meta charset='UTF-8'>
                  <style>
                    body {font-family: Arial; padding: 20px; background: #f8f9fa;}
                    h1, h2 {color: #2c3e50;}
                    .box {background: white; padding: 15px; margin-bottom: 15px;}
                    table {width: 100%; border-collapse: collapse;}
                    th, td {padding: 9px; border: 1px solid #dddddd;}
                    th {background: #3498db; color: white;}
                    .track {height: 16px; background: #e0e0e0;}
                    .bar {height: 16px; background: #2ecc71;}
                  </style>
                </head>
                <body>
                """);
        writer.write("<h1>Library Financial Report</h1>");
        writer.write(
                "<p>Manager: " + manager.getFirstName() + " "
                        + manager.getLastName() + "</p>"
        );
    }

    private static void writeFinancialTable(
            BufferedWriter writer, Manager manager
    ) throws IOException {
        writer.write("<div class='box'><h2>Financial Summary</h2>");
        writer.write("<table><tr><th>Measure</th><th>Value</th></tr>");
        writeManagerRow(
                writer, "Fine revenue",
                money(DashboardStatisticsService.getFineRevenue())
        );
        writeManagerRow(
                writer, "Outstanding fees",
                money(manager.calculateTotalUnpaidPenalties())
        );
        writeManagerRow(
                writer, "Active loans",
                String.valueOf(DashboardStatisticsService.getActiveLoans())
        );
        writeManagerRow(
                writer, "Total borrows",
                String.valueOf(DashboardStatisticsService.getTotalBorrows())
        );
        writer.write(TABLE_END);
    }

    private static void writeManagerRow(
            BufferedWriter writer, String name, String value
    ) throws IOException {
        writer.write(ROW_START + name + CELL + value + ROW_END);
    }

    private static void writeBorrowChart(BufferedWriter writer)
            throws IOException {
        List<Item> items = DashboardStatisticsService.getMostBorrowedItems();
        int biggest = 1;
        for (Item item : items) {
            biggest = Math.max(biggest, item.getTotalBorrows());
        }

        writer.write(
                "<div class='box'><h2>Most Borrowed Items Chart</h2>"
        );
        writer.write(
                "<table><tr><th>Item</th><th>Borrows</th>"
                        + "<th>Borrowing Popularity</th></tr>"
        );
        for (Item item : items) {
            int width = item.getTotalBorrows() * 100 / biggest;
            writer.write(ROW_START + item.getTitle());
            writer.write(CELL + item.getTotalBorrows());
            writer.write(CELL + makeBar(width) + ROW_END);
        }
        writer.write(TABLE_END);
    }

    private static void writeRevenueChart(BufferedWriter writer)
            throws IOException {
        Map<YearMonth, Double> revenue =
                DashboardStatisticsService.getMonthlyFineRevenue();
        double biggest = 1;
        for (double amount : revenue.values()) {
            biggest = Math.max(biggest, amount);
        }

        writer.write(
                "<div class='box'><h2>Monthly Fine Revenue Chart</h2>"
        );
        writer.write(
                "<table><tr><th>Month</th><th>Revenue</th>"
                        + "<th>Revenue Comparison</th></tr>"
        );
        for (Map.Entry<YearMonth, Double> month : revenue.entrySet()) {
            int width = (int) (month.getValue() * 100 / biggest);
            writer.write(
                    ROW_START + month.getKey().format(MONTH_FORMAT)
                            + CELL + money(month.getValue())
                            + CELL + makeBar(width) + ROW_END
            );
        }
        writer.write(TABLE_END);
    }

    private static String makeBar(int width) {
        return "<div class='track'><div class='bar' style='width:"
                + width + "%'></div></div>";
    }

    private static String money(double amount) {
        return String.format("%,.2f Tomans", amount);
    }
}
