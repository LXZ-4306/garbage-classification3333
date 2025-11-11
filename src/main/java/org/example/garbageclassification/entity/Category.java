package org.example.garbageclassification.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "garbage_category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name", nullable = false, unique = true)
    private String categoryName;

    @Column(name = "color")
    private String color;

    @Column(name = "description")
    private String description;

    // 构造方法
    public Category() {}

    public Category(Integer categoryId, String categoryName, String color, String description) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.color = color;
        this.description = description;
    }

    // Getter和Setter
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Category{" +
                "categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", color='" + color + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}