package com.example.customer.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="customers")
public class Customer {
 @Id @Column(length=36,updatable=false) private String id;
 @Column(name="full_name",nullable=false,length=120) private String fullName;
 @Column(nullable=false,length=30) private String phone;
 @Column(length=160) private String email;
 @Column(length=1000) private String notes;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 protected Customer() {}
 public Customer(String n,String p,String e,String notes) { id=UUID.randomUUID().toString(); fullName=n; phone=p; email=e; this.notes=notes; createdAt=Instant.now(); }
 public String getId(){return id;} public String getFullName(){return fullName;} public String getPhone(){return phone;}
 public String getEmail(){return email;} public String getNotes(){return notes;} public Instant getCreatedAt(){return createdAt;}
}
