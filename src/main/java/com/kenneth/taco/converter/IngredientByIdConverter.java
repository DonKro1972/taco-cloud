package com.kenneth.taco.converter;

import java.util.Map;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import com.kenneth.taco.domain.Ingredient;
import com.kenneth.taco.domain.Ingredient.Type;

/**
 * Spring Converter som konverterer String ID til Ingredient objekter.
 * 
 * @Component: Registrerer denne som en Spring bean som automatisk brukes
 * av Spring MVC for type conversion når form data bindes til domain objects.
 * 
 * Converter<String, Ingredient>: Interface som definerer konvertering fra String til Ingredient.
 * Spring kaller automatisk convert() metoden når den møter en String som skal bli en Ingredient.
 */
@Slf4j
@Component
public class IngredientByIdConverter implements Converter<String, Ingredient> {
    
    // Statisk Map med alle tilgjengelige ingredienser - fungerer som in-memory database.
    // Map.of() (Java 9+) skaper en immutable (uforanderlig) Map - tryggere enn HashMap.
    // Denne brukes for rask oppslag av ingredienser basert på ID fra web forms.
    private static final Map<String, Ingredient> INGREDIENT_MAP = Map.of(
        "FLTO", new Ingredient("FLTO", "Flour Tortilla", Type.WRAP),
        "COTO", new Ingredient("COTO", "Corn Tortilla", Type.WRAP),
        "GRBF", new Ingredient("GRBF", "Ground Beef", Type.PROTEIN),
        "CARN", new Ingredient("CARN", "Carnitas", Type.PROTEIN),
        "TMTO", new Ingredient("TMTO", "Diced Tomatoes", Type.VEGGIES),
        "LETC", new Ingredient("LETC", "Lettuce", Type.VEGGIES),
        "CHED", new Ingredient("CHED", "Cheddar", Type.CHEESE),
        "JACK", new Ingredient("JACK", "Monterrey Jack", Type.CHEESE),
        "SLSA", new Ingredient("SLSA", "Salsa", Type.SAUCE),
        "SRCR", new Ingredient("SRCR", "Sour Cream", Type.SAUCE)
    );

    /**
     * Konverterer en String ID til et Ingredient objekt.
     * 
     * Spring kaller automatisk denne metoden når:
     * - Form data (checkbox verdier) skal bindes til Taco.ingredients List
     * - String arrays fra HTML checkboxes konverteres til Ingredient objekter
     * - @ModelAttribute binding krever type conversion
     * 
     * @param id String ID fra web form (f.eks. "FLTO", "CHED")
     * @return Ingredient objekt eller null hvis ID ikke finnes
     */
    @Override
    public Ingredient convert(String id) {
        log.info("🔄 CONVERTER CALLED! Converting String '{}' to Ingredient", id);
        
        Ingredient ingredient = INGREDIENT_MAP.get(id);
        
        if (ingredient != null) {
            log.info("✅ Conversion SUCCESS: '{}' → {} ({})", 
                     id, ingredient.getName(), ingredient.getType());
        } else {
            log.warn("❌ Conversion FAILED: Unknown ingredient ID '{}'", id);
        }
        
        return ingredient;
    }
}
