package org.example.garbageclassification.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "garbage_item")
public class GarbageItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "item_name", nullable = false, unique = true)
    private String itemName;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "difficulty_level")
    private Integer difficultyLevel;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    // 非数据库字段，用于返回给前端
    @Transient
    private String categoryName;

    @Transient
    private String color;

    // 构造方法
    public GarbageItem() {}

    // Getter和Setter
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(Integer difficultyLevel) { this.difficultyLevel = difficultyLevel; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    @Override
    public String toString() {
        return "GarbageItem{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", categoryId=" + categoryId +
                ", imageUrl='" + imageUrl + '\'' +
                ", difficultyLevel=" + difficultyLevel +
                ", explanation='" + explanation + '\'' +
                ", categoryName='" + categoryName + '\'' +
                ", color='" + color + '\'' +
                '}';
    }
}