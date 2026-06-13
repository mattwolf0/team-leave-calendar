package com.teamcalendar.teamleavecalendar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private int rotationOrder;

    protected TeamMember() {
    }

    public TeamMember(String name, int rotationOrder) {
        this.name = name;
        this.rotationOrder = rotationOrder;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRotationOrder() {
        return rotationOrder;
    }

    public void setRotationOrder(int rotationOrder) {
        this.rotationOrder = rotationOrder;
    }
}
