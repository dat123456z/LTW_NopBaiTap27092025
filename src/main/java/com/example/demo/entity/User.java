package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Set;

@Entity @Table(name="users")
 @NoArgsConstructor 
 @AllArgsConstructor
 @Builder
 @Data
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank private String fullname;
  @Email @Column(unique = true) private String email;
  @NotBlank private String password;
  @Pattern(regexp="^\\+?\\d{8,15}$")
  private String phone;

  // many-to-many với Category
  @ManyToMany
  @JoinTable(name="user_categories",
           joinColumns=@JoinColumn(name="user_id"),
           inverseJoinColumns=@JoinColumn(name="category_id"))
  private Set<Category> categories;
}