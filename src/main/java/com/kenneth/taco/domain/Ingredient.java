package com.kenneth.taco.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

// @Getter (Lombok): Genererer automatisk getter-metoder for alle felter.
// F.eks. getId(), getName(), getType() - så du slipper å skrive dem manuelt!
@Getter
// @AllArgsConstructor (Lombok): Genererer konstruktør med alle felter som parametere.
// F.eks. public Ingredient(String id, String name, Type type) - helt automatisk!
@AllArgsConstructor
public class Ingredient {
    private final String id;
    private final String name;
    private final Type type;

    public enum Type {
        WRAP, PROTEIN, VEGGIES, CHEESE, SAUCE
    }
}
