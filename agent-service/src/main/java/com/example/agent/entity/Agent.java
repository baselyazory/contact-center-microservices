package com.example.agent.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="agents")
public class Agent {
 @Id @Column(length=36,updatable=false) private String id;
 @Column(name="full_name",nullable=false,length=120) private String fullName;
 @Column(nullable=false,unique=true,length=160) private String email;
 @Column(nullable=false,unique=true,length=20) private String extension;
 @Column(nullable=false,length=30) private String role;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AgentStatus status;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 protected Agent(){}
 public Agent(String n,String e,String x,String r,AgentStatus s){id=UUID.randomUUID().toString();fullName=n;email=e;extension=x;role=r;status=s;createdAt=Instant.now();}
 public void setStatus(AgentStatus s){status=s;}
 public String getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;}
 public String getExtension(){return extension;} public String getRole(){return role;} public AgentStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
