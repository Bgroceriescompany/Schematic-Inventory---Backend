package com.bgroceries.mapping.dto;

public class DashboardMetricsDto {
    private int totalLocations;
    private int occupiedLocations;
    private double locationsOccupiedPct;
    private int emptySlotsCount;
    private int productsWithoutLocationCount;
    private int belowMinSlotsCount;
    private int expiringSoonCount;
    private int expiring7Days;
    private int expiring14Days;
    private int expiring30Days;
    private int openReplenishTasksCount;
    private int openCycleCountSessionsCount;

    public DashboardMetricsDto() {}

    public int getTotalLocations() { return totalLocations; }
    public void setTotalLocations(int totalLocations) { this.totalLocations = totalLocations; }

    public int getOccupiedLocations() { return occupiedLocations; }
    public void setOccupiedLocations(int occupiedLocations) { this.occupiedLocations = occupiedLocations; }

    public double getLocationsOccupiedPct() { return locationsOccupiedPct; }
    public void setLocationsOccupiedPct(double locationsOccupiedPct) { this.locationsOccupiedPct = locationsOccupiedPct; }

    public int getEmptySlotsCount() { return emptySlotsCount; }
    public void setEmptySlotsCount(int emptySlotsCount) { this.emptySlotsCount = emptySlotsCount; }

    public int getProductsWithoutLocationCount() { return productsWithoutLocationCount; }
    public void setProductsWithoutLocationCount(int productsWithoutLocationCount) { this.productsWithoutLocationCount = productsWithoutLocationCount; }

    public int getBelowMinSlotsCount() { return belowMinSlotsCount; }
    public void setBelowMinSlotsCount(int belowMinSlotsCount) { this.belowMinSlotsCount = belowMinSlotsCount; }

    public int getExpiringSoonCount() { return expiringSoonCount; }
    public void setExpiringSoonCount(int expiringSoonCount) { this.expiringSoonCount = expiringSoonCount; }

    public int getExpiring7Days() { return expiring7Days; }
    public void setExpiring7Days(int expiring7Days) { this.expiring7Days = expiring7Days; }

    public int getExpiring14Days() { return expiring14Days; }
    public void setExpiring14Days(int expiring14Days) { this.expiring14Days = expiring14Days; }

    public int getExpiring30Days() { return expiring30Days; }
    public void setExpiring30Days(int expiring30Days) { this.expiring30Days = expiring30Days; }

    public int getOpenReplenishTasksCount() { return openReplenishTasksCount; }
    public void setOpenReplenishTasksCount(int openReplenishTasksCount) { this.openReplenishTasksCount = openReplenishTasksCount; }

    public int getOpenCycleCountSessionsCount() { return openCycleCountSessionsCount; }
    public void setOpenCycleCountSessionsCount(int openCycleCountSessionsCount) { this.openCycleCountSessionsCount = openCycleCountSessionsCount; }
}
