package ru.coursework.tvchanel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "presenters")
public class Presenter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    private String bio;

    private BigDecimal feePerEpisode; // гонорар за выпуск

    public Presenter() {
    }

    public Presenter(String fullName, String bio) {
        this.fullName = fullName;
        this.bio = bio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public BigDecimal getFeePerEpisode() {
        return feePerEpisode;
    }

    public void setFeePerEpisode(BigDecimal feePerEpisode) {
        this.feePerEpisode = feePerEpisode;
    }
}
