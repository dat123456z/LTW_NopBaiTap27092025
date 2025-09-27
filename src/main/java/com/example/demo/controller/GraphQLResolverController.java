package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.graphql.data.method.annotation.*;

import java.util.*;

@Controller
@RequiredArgsConstructor
@Transactional
public class GraphQLResolverController {

  private final ProductRepository productRepo;
  private final UserRepository userRepo;
  private final CategoryRepository categoryRepo;

  enum SortDir { ASC, DESC }

  @QueryMapping
  public List<Product> productsByPrice(@Argument Optional<SortDir> sort) {
    return sort.orElse(SortDir.ASC) == SortDir.ASC
        ? productRepo.findAllByOrderByPriceAsc()
        : productRepo.findAllByOrderByPriceDesc();
  }

  @QueryMapping
  public List<Product> productsByCategory(@Argument("categoryId") Long categoryId) {
    return productRepo.findByCategory_Id(categoryId);
  }

  @QueryMapping public List<User> users() { return userRepo.findAll(); }
  @QueryMapping public List<Category> categories() { return categoryRepo.findAll(); }
  @QueryMapping public List<Product> products() { return productRepo.findAll(); }

  // ----- Mutations -----
  public record UserInput(String fullname,String email,String password,String phone,List<Long> categoryIds){}
  public record CategoryInput(String name,String images){}
  public record ProductInput(String title,Integer quantity,String desc,Double price,Long userId,Long categoryId){}

  @MutationMapping
  public User createUser(@Argument UserInput input) {
    User u = User.builder().fullname(input.fullname()).email(input.email())
        .password(input.password()).phone(input.phone()).build();
    if (input.categoryIds()!=null && !input.categoryIds().isEmpty())
      u.setCategories(new HashSet<>(categoryRepo.findAllById(input.categoryIds())));
    return userRepo.save(u);
  }

  @MutationMapping
  public User updateUser(@Argument Long id, @Argument UserInput input) {
    User u = userRepo.findById(id).orElseThrow();
    u.setFullname(input.fullname()); u.setEmail(input.email());
    u.setPassword(input.password()); u.setPhone(input.phone());
    u.setCategories(input.categoryIds()==null? Set.of() :
        new HashSet<>(categoryRepo.findAllById(input.categoryIds())));
    return userRepo.save(u);
  }

  @MutationMapping public Boolean deleteUser(@Argument Long id){ userRepo.deleteById(id); return true; }

  @MutationMapping
  public Category createCategory(@Argument CategoryInput input){
    return categoryRepo.save(Category.builder().name(input.name()).images(input.images()).build());
  }

  @MutationMapping
  public Category updateCategory(@Argument Long id,@Argument CategoryInput input){
    Category c = categoryRepo.findById(id).orElseThrow();
    c.setName(input.name()); c.setImages(input.images()); return categoryRepo.save(c);
  }

  @MutationMapping public Boolean deleteCategory(@Argument Long id){ categoryRepo.deleteById(id); return true; }

  @MutationMapping
  public Product createProduct(@Argument ProductInput input){
    User u = userRepo.findById(input.userId()).orElseThrow();
    Category c = categoryRepo.findById(input.categoryId()).orElseThrow();
    Product p = Product.builder()
        .title(input.title()).quantity(input.quantity())
        .desc(input.desc()).price(input.price())
        .user(u).category(c).build();
    return productRepo.save(p);
  }

  @MutationMapping
  public Product updateProduct(@Argument Long id,@Argument ProductInput input){
    Product p = productRepo.findById(id).orElseThrow();
    p.setTitle(input.title()); p.setQuantity(input.quantity());
    p.setDesc(input.desc()); p.setPrice(input.price());
    p.setUser(userRepo.findById(input.userId()).orElseThrow());
    p.setCategory(categoryRepo.findById(input.categoryId()).orElseThrow());
    return productRepo.save(p);
  }

  @MutationMapping public Boolean deleteProduct(@Argument Long id){ productRepo.deleteById(id); return true; }
}