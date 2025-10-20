package com.kenneth.taco.domain;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * Modern Java 21 Taco representation with enhanced functionality
 */
@Data
public class Taco {
    
    private String name;
    
    // Modern Java: Initialize with mutable list for better usability
    private List<Ingredient> ingredients = new ArrayList<>();
    
    // Modern Java 21: Enhanced methods with better validation
    public void addIngredient(Ingredient ingredient) {
        if (ingredient != null) {
            ingredients.add(ingredient);
        }
    }
    
    public boolean hasIngredient(Ingredient ingredient) {
        return ingredients.contains(ingredient);
    }
    
    // Modern Java: Stream API for ingredient filtering
    public List<Ingredient> getIngredientsByType(Ingredient.Type type) {
        return ingredients.stream()
                         .filter(ingredient -> ingredient.getType() == type)
                         .toList(); // Java 16+ feature
    }
    
    // Modern validation
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() 
               && ingredients != null && !ingredients.isEmpty();
    }
    
    // Modern Java: Better string representation with text blocks capability
    @Override
    public String toString() {
        return """
               Taco{name='%s', ingredients=%d}
               """.formatted(name, ingredients.size());
    }
}
