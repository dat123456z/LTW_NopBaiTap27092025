package com.example.demo.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
  private final UserRepository userRepo;
  private final CategoryRepository categoryRepo;
  private final ProductRepository productRepo;

  @Override public void run(String... args) {
    if (categoryRepo.count()>0) return;

    Category c1 = categoryRepo.save(Category.builder().name("Phone").images("phone.jpg").build());
    Category c2 = categoryRepo.save(Category.builder().name("Laptop").images("laptop.jpg").build());

    User u1 = userRepo.save(User.builder().fullname("Nguyen Van A").email("a@mail.com").password("123").phone("+84123456789").categories(Set.of(c1,c2)).build());
    User u2 = userRepo.save(User.builder().fullname("Tran Thi B").email("b@mail.com").password("123").phone("+84123456780").categories(Set.of(c2)).build());

    productRepo.save(Product.builder().title("iPhone 14").quantity(10).desc("Like new").price(700.0).user(u1).category(c1).build());
    productRepo.save(Product.builder().title("Galaxy S23").quantity(8).desc("New").price(650.0).user(u2).category(c1).build());
    productRepo.save(Product.builder().title("Dell XPS 13").quantity(5).desc("Ultra").price(1200.0).user(u1).category(c2).build());
    productRepo.save(Product.builder().title("HP 840 G8").quantity(7).desc("Biz").price(900.0).user(u2).category(c2).build());
  }
}