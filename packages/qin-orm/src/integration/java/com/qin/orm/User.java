package com.qin.orm;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "AccountUser")
@Table(name = "\"user\"")
public class User {
    public static final String KIND = "registered";

    @Id
    public long id;

    @Transient
    private String temporary;

    public User() {
    }

    public User(long id) {
        this.id = id;
    }
}
