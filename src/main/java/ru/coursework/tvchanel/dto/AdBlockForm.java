package ru.coursework.tvchanel.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class AdBlockForm {
    private Long id;
    private String partner;
    private Integer durationSeconds;
    private BigDecimal revenue;
    private Long broadcastId;
    private LocalTime slotTime;
    private List<LocalTime> slotTimes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public Long getBroadcastId() {
        return broadcastId;
    }

    public void setBroadcastId(Long broadcastId) {
        this.broadcastId = broadcastId;
    }

    public LocalTime getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(LocalTime slotTime) {
        this.slotTime = slotTime;
    }

    public List<LocalTime> getSlotTimes() {
        return slotTimes;
    }

    public void setSlotTimes(List<LocalTime> slotTimes) {
        this.slotTimes = slotTimes;
    }
}
