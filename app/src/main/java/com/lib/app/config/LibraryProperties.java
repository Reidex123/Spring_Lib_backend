package com.university.library.config;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "library")
public class LibraryProperties {
    private int loanPeriodDays = 14;
    private int pickupWindowDays = 4;
    private int reservationExpiryDays = 14;
    private int maxRenewals = 2;
    private BigDecimal dailyOverdueFine = new BigDecimal("1.50");

    public int getLoanPeriodDays() { return loanPeriodDays; }
    public void setLoanPeriodDays(int loanPeriodDays) { this.loanPeriodDays = loanPeriodDays; }
    public int getPickupWindowDays() { return pickupWindowDays; }
    public void setPickupWindowDays(int pickupWindowDays) { this.pickupWindowDays = pickupWindowDays; }
    public int getReservationExpiryDays() { return reservationExpiryDays; }
    public void setReservationExpiryDays(int reservationExpiryDays) { this.reservationExpiryDays = reservationExpiryDays; }
    public int getMaxRenewals() { return maxRenewals; }
    public void setMaxRenewals(int maxRenewals) { this.maxRenewals = maxRenewals; }
    public BigDecimal getDailyOverdueFine() { return dailyOverdueFine; }
    public void setDailyOverdueFine(BigDecimal dailyOverdueFine) { this.dailyOverdueFine = dailyOverdueFine; }
}
