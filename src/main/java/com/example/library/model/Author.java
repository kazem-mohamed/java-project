package com.example.library.model;

import jakarta.persistence.*;

@Entity @Table(name = "authors")
public class Author {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(length = 255) private String name;
    @Column(length = 60) private String country;
    protected Author() {}
    public Author(String name, String country) { this.name = name; this.country = country; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public void update(String name, String country) { this.name = name; this.country = country; }
}
