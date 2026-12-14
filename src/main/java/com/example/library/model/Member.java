package com.example.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "members")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(length = 255) private String name;
    @Column(length = 255) private String email;
    @Column(name = "joined_on") private LocalDate joinedOn;
    protected Member() {}
    public Member(String name, String email, LocalDate joinedOn) { update(name, email, joinedOn); }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public LocalDate getJoinedOn() { return joinedOn; }
    public void update(String name, String email, LocalDate joinedOn) { this.name = name; this.email = email; this.joinedOn = joinedOn; }
}
