package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	private String title;
	private Integer quantity;
	@Column(name = "description", length = 2000)
	private String desc;
	@DecimalMin("0.0")
	private Double price;

	// yêu cầu có userid
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	// để lấy product theo 1 category
	@ManyToOne
	@JoinColumn(name = "category_id")
	private Category category;
}
