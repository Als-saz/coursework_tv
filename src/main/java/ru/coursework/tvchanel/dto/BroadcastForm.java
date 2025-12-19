package ru.coursework.tvchanel.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class BroadcastForm {
    private Long id;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate airDate;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;
    private boolean live;
    private Long programId;
    private Long channelId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private java.util.Set<java.time.DayOfWeek> days;

    // DAILY (каждый день) или WEEKLY (конкретные дни недели)
    private String recurrenceMode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getAirDate() {
        return airDate;
    }

    public void setAirDate(LocalDate airDate) {
        this.airDate = airDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public boolean isLive() {
        return live;
    }

    public void setLive(boolean live) {
        this.live = live;
    }

    public Long getProgramId() {
        return programId;
    }

    public void setProgramId(Long programId) {
        this.programId = programId;
    }

    public Long getChannelId() {
        return channelId;
    }

    public void setChannelId(Long channelId) {
        this.channelId = channelId;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public java.util.Set<java.time.DayOfWeek> getDays() {
        return days;
    }

    public void setDays(java.util.Set<java.time.DayOfWeek> days) {
        this.days = days;
    }

    public String getRecurrenceMode() {
        return recurrenceMode;
    }

    public void setRecurrenceMode(String recurrenceMode) {
        this.recurrenceMode = recurrenceMode;
    }
}
