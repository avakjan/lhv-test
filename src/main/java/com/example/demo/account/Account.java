package com.example.demo.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "phone_nr")
    private String phoneNr;

    @Column(name = "created_dtime", nullable = false, updatable = false)
    private LocalDateTime createdDtime;

    @Column(name = "modified_dtime", nullable = false)
    private LocalDateTime modifiedDtime;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdDtime = now;
        modifiedDtime = now;
    }

    @PreUpdate
    void onUpdate() {
        modifiedDtime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNr() {
        return phoneNr;
    }

    public void setPhoneNr(String phoneNr) {
        this.phoneNr = phoneNr;
    }

    public LocalDateTime getCreatedDtime() {
        return createdDtime;
    }

    public void setCreatedDtime(LocalDateTime createdDtime) {
        this.createdDtime = createdDtime;
    }

    public LocalDateTime getModifiedDtime() {
        return modifiedDtime;
    }

    public void setModifiedDtime(LocalDateTime modifiedDtime) {
        this.modifiedDtime = modifiedDtime;
    }
}
