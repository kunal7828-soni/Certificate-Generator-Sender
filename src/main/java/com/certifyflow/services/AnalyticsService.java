package com.certifyflow.services;

import com.certifyflow.database.SQLiteManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Service to generate analytics data from the database.
 */
public class AnalyticsService {

    /**
     * Gets success vs failure rates for a pie chart.
     */
    public ObservableList<PieChart.Data> getSuccessRateData() {
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        String query = "SELECT SUM(success_count) as total_success, SUM(fail_count) as total_fail FROM history";
        
        Connection conn = SQLiteManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            if (rs.next()) {
                int success = rs.getInt("total_success");
                int fail = rs.getInt("total_fail");
                
                pieChartData.add(new PieChart.Data("Success (" + success + ")", success));
                pieChartData.add(new PieChart.Data("Failed (" + fail + ")", fail));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return pieChartData;
    }

    /**
     * Gets generation history over time for a line or bar chart.
     */
    public XYChart.Series<String, Number> getGenerationHistorySeries() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Certificates Generated");

        String query = "SELECT timestamp, success_count FROM history ORDER BY timestamp DESC LIMIT 10";
        
        Connection conn = SQLiteManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            while (rs.next()) {
                String date = rs.getString("timestamp").split(" ")[0]; // Just the date part
                int count = rs.getInt("success_count");
                series.getData().add(new XYChart.Data<>(date, count));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return series;
    }
}
