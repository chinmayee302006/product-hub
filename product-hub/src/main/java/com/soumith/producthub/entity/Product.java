package com.soumith.producthub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 140) private String title;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal price;
    @Column(nullable = false, length = 80) private String category;
    @Column(nullable = false, length = 1200) private String description;
    @Column(length = 500) private String imageUrl;

    protected Product() {}
    public Product(String title, BigDecimal price, String category, String description, String imageUrl) {
        this.title=title; this.price=price; this.category=category; this.description=description; this.imageUrl=imageUrl;
    }
    public Long getId(){return id;} public String getTitle(){return title;} public BigDecimal getPrice(){return price;}
    public String getCategory(){return category;} public String getDescription(){return description;} public String getImageUrl(){return imageUrl;}
    public void setTitle(String v){title=v;} public void setPrice(BigDecimal v){price=v;} public void setCategory(String v){category=v;}
    public void setDescription(String v){description=v;} public void setImageUrl(String v){imageUrl=v;}
}
