package com.abts.dto;

import java.math.BigDecimal;

public class ReportSummaryResponse {
    private long totalVehicles;
    private long activeMaintenances;
    private long openFaults;
    private BigDecimal monthlyEstimatedCost;
    private BigDecimal monthlyCost;

    public long getTotalVehicles() {
        return totalVehicles;
    }

    public void setTotalVehicles(long totalVehicles) {
        this.totalVehicles = totalVehicles;
    }

    public long getActiveMaintenances() {
        return activeMaintenances;
    }

    public void setActiveMaintenances(long activeMaintenances) {
        this.activeMaintenances = activeMaintenances;
    }

    public long getOpenFaults() {
        return openFaults;
    }

    public void setOpenFaults(long openFaults) {
        this.openFaults = openFaults;
    }

    public BigDecimal getMonthlyCost() {
        return monthlyCost;
    }

    public void setMonthlyCost(BigDecimal monthlyCost) {
        this.monthlyCost = monthlyCost;
    }

    public BigDecimal getMonthlyEstimatedCost() {
        return monthlyEstimatedCost;
    }

    public void setMonthlyEstimatedCost(BigDecimal monthlyEstimatedCost) {
        this.monthlyEstimatedCost = monthlyEstimatedCost;
    }
}
