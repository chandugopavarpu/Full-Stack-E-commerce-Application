package com.example.ecommerce_backend.controller;

import com.example.ecommerce_backend.model.Product;
import com.example.ecommerce_backend.repository.OrderItemRepository;
import com.example.ecommerce_backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;

    @PostMapping("/add")
    public ResponseEntity<String> addProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam String category,
            @RequestParam String brand,
            @RequestParam int stockQuantity,
            @RequestParam boolean isAvailable,
            @RequestParam("image") MultipartFile image
    ) throws IOException {

        // Define upload folder name
        String uploadDir = "C:\\Users\\venka\\Downloads\\ecommerce-backend\\uploads";

        // Create folder if it doesn't exist
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();  // creates the folder
        }

        // Create a unique file name
        String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
        File dest = new File(uploadDir + "/" + filename);

        // Save the image to the folder
        image.transferTo(dest);

        // Now save the product
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setBrand(brand);
        product.setStockQuantity(stockQuantity);
        product.setIsAvailable(isAvailable);
        product.setImageUrl("/uploads/" + filename);

        productRepository.save(product);

        return ResponseEntity.ok("Product added successfully!");
    }

    @GetMapping("/all")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam String category,
            @RequestParam String brand,
            @RequestParam int stockQuantity,
            @RequestParam boolean isAvailable,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) throws IOException {

        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setBrand(brand);
        product.setStockQuantity(stockQuantity);
        product.setIsAvailable(isAvailable);

        if (image != null && !image.isEmpty()) {
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            File dest = new File(uploadDir + filename);
            dest.getParentFile().mkdirs();
            image.transferTo(dest);
            product.setImageUrl("/uploads/" + filename);
        }

        productRepository.save(product);
        return ResponseEntity.ok("Product updated successfully");
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
    	orderItemRepository.deleteItemsByProductId(id);
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String query) {
        return ResponseEntity.ok(productRepository.searchProducts(query));
    }

}

