package com.kenneth.taco.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import com.kenneth.taco.domain.Ingredient;

/**
 * Spring Converter som konverterer Ingredient objekter til String ID.
 * 
 * Dette er den motsatte retningen av IngredientByIdConverter.
 * Spring bruker denne når Ingredient objekter skal konverteres til Strings
 * for HTML forms, URL parameters, osv.
 */
@Slf4j
@Component
public class IngredientToStringConverter implements Converter<Ingredient, String> {

    /**
     * Konverterer et Ingredient objekt til String ID.
     * 
     * Spring kaller automatisk denne metoden når:
     * - Thymeleaf trenger å vise Ingredient som String i HTML
     * - Form fields trenger String-representasjon av Ingredient
     * - URL parameters bygges med Ingredient objekter
     * 
     * @param ingredient Ingredient objekt som skal konverteres
     * @return String ID (f.eks. "FLTO", "CHED") eller null hvis ingredient er null
     */
    @Override
    public String convert(Ingredient ingredient) {
        if (ingredient == null) {
            log.warn("⚠️  REVERSE CONVERTER: Received null ingredient");
            return null;
        }
        
        String id = ingredient.getId();
        log.info("🔄 REVERSE CONVERTER CALLED! Converting Ingredient '{}' ({}) to String '{}'", 
                 ingredient.getName(), ingredient.getType(), id);
        
        return id;
    }
}
