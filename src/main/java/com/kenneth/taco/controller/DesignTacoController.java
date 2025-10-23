package com.kenneth.taco.controller;

import java.util.Arrays;
import java.util.List;
import static java.util.stream.Collectors.toMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import lombok.extern.slf4j.Slf4j;

import com.kenneth.taco.domain.Ingredient;
import com.kenneth.taco.domain.Taco;
import com.kenneth.taco.domain.TacoOrder;
import com.kenneth.taco.domain.Ingredient.Type;

// @Slf4j (Lombok): Genererer automatisk en logger-variabel 'log' for denne klassen.
// Eliminerer behovet for: private static final Logger log = LoggerFactory.getLogger(DesignTacoController.class);
@Slf4j
// @Controller: Markerer denne klassen som en Spring MVC controller som håndterer web-requests.
// Spring registrerer automatisk denne som en bean og ruter HTTP-requests hit.
@Controller
// @RequestMapping: Alle metoder i denne controller håndterer URLs som starter med "/design".
// F.eks. GET /design, POST /design osv. - URL-prefix for hele controller.
@RequestMapping("/design")
// @SessionAttributes: Forteller Spring at "tacoOrder" skal lagres i brukerens HTTP-session.
// Dette gjør at TacoOrder bevares mellom requests, slik at brukeren kan legge til flere tacos.
@SessionAttributes("tacoOrder")
public class DesignTacoController {

    // Statisk konstant som inneholder alle tilgjengelige ingredienser for taco-design.
    // List.of() (Java 9+) skaper en immutable (uforanderlig) liste - tryggere enn ArrayList.
    // Denne listen brukes som "database" for ingredienser siden vi ikke har ekte database ennå.
    // Hver Ingredient har id, navn og type (enum) - strukturert data for enkel filtrering.
    private static final List<Ingredient> AVAILABLE_INGREDIENTS = List.of(
        new Ingredient("FLTO", "Flour Tortilla", Type.WRAP),
        new Ingredient("COTO", "Corn Tortilla", Type.WRAP),
        new Ingredient("GRBF", "Ground Beef", Type.PROTEIN),
        new Ingredient("CARN", "Carnitas", Type.PROTEIN),
        new Ingredient("TMTO", "Diced Tomatoes", Type.VEGGIES),
        new Ingredient("LETC", "Lettuce", Type.VEGGIES),
        new Ingredient("CHED", "Cheddar", Type.CHEESE),
        new Ingredient("JACK", "Monterrey Jack", Type.CHEESE),
        new Ingredient("SLSA", "Salsa", Type.SAUCE),
        new Ingredient("SRCR", "Sour Cream", Type.SAUCE)
    );

    // Denne metoden kjører automatisk før HVER request til denne controller på grunn av
    // @ModelAttribute. Den populerer Spring's Model med ingredienser organisert etter type.
    // For hver Ingredient.Type (WRAP, PROTEIN, VEGGIES, CHEESE, SAUCE) filtreres 
    // AVAILABLE_INGREDIENTS og legges i Model med type-navnet som key (lowercase).
    // Dette gjør at Thymeleaf-templatet kan aksessere f.eks. ${wrap}, ${protein} osv.
    // Kjører før både GET og POST requests, slik at ingrediensene alltid er tilgjengelige.
    @ModelAttribute
    public void addIngredientsToModel(Model model) {
        log.debug("=== DEBUG: Adding ingredients to model ===");
        
        // Ultra-moderne Java 21: var keyword, Map.of pattern, og addAllAttributes
        // Skaper et Map med alle ingredient-typer som keys og filtrerte lister som values
        var ingredientsByType = Arrays.stream(Type.values())
            .collect(toMap(
                type -> type.toString().toLowerCase(),           // Key: "wrap", "protein" etc.
                type -> filterByType(AVAILABLE_INGREDIENTS, type) // Value: filtrerte ingredienser
            ));
        
        // Debug: Log hvor mange ingredienser vi har per type
        ingredientsByType.forEach((typeName, ingredients) -> {
            log.debug("Type '{}': {} ingredients", typeName, ingredients.size());
            ingredients.forEach(ingredient -> 
                log.debug("  - {} ({})", ingredient.getName(), ingredient.getId()));
        });
        
        // Legger til alle attributes på én gang - mer effektivt enn forEach
        model.addAllAttributes(ingredientsByType);
        log.debug("Added {} ingredient types to model", ingredientsByType.size());
    }

    // Denne metoden kjører automatisk hvis "tacoOrder" ikke finnes i session.
    // Ved første besøk opprettes en ny TacoOrder og lagres i session.
    // Ved påfølgende requests hentes den eksisterende TacoOrder fra session.
    // @SessionAttributes sørger for at samme ordre bevares gjennom hele brukersesjonen.
    @ModelAttribute(name = "tacoOrder")
    public TacoOrder createEmptyTacoOrder() {
        return new TacoOrder();
    }

    // Denne metoden kjører automatisk før hver request og legger en ny, tom Taco
    // i Spring's Model med navnet "taco". Brukes som backing object for skjemaet
    // hvor brukeren designer sin taco. En ny instans opprettes for hver request
    // (lagres IKKE i session) slik at skjemaet alltid starter tomt.
    @ModelAttribute(name = "taco")  
    public Taco taco() {
        return new Taco();
    }

    // Handler for GET-requests til /design. Viser taco-design skjemaet hvor
    // brukeren kan velge ingredienser. Når denne kjører har @ModelAttribute-metodene
    // allerede populert Model med ingredienser (wrap, protein, osv.), en tom Taco
    // for skjemaet, og en TacoOrder fra session for å samle opp designede tacos.
    @GetMapping
    public String showDesignForm(Model model) {
        log.info("=== DEBUG: Displaying taco design form ===");
        log.debug("Available ingredient types: {}", Arrays.toString(Type.values()));
        log.debug("Total ingredients loaded: {}", AVAILABLE_INGREDIENTS.size());
        
        // Debug: Log alle model attributes for debugging
        model.asMap().forEach((key, value) -> {
            if (value instanceof List<?> list) {
                log.debug("Model attribute '{}' contains {} items", key, list.size());
            } else {
                log.debug("Model attribute '{}': {}", key, value.getClass().getSimpleName());
            }
        });
        
        return "design";
    }

    // Utility-metode for filtrering av ingredienser basert på type.
    // Ultra-moderne Java 21: Stream API, method reference, og .toList()
    // Method reference (Ingredient::getType) er mer lesbar enn lambda når vi bare kaller en getter.
    // Returnerer en ny immutable liste med bare ingredienser av ønsket type.
    private List<Ingredient> filterByType(List<Ingredient> ingredients, Type type) {
        return ingredients.stream()
                         .filter(ingredient -> ingredient.getType() == type)
                         .toList(); // Java 16+ feature - mer kortfattet enn collect(Collectors.toList())
    }

    // Handler for POST-requests til /design når brukeren submitter taco-design skjemaet.
    // Spring binder automatisk form-data til Taco-objektet og henter TacoOrder fra session.
    // Validerer taco, legger den til order, og redirecter til order-siden.
    // Modern Spring MVC pattern: @ModelAttribute for automatisk data binding.
    @PostMapping
    public String processTaco(@ModelAttribute Taco taco,
                             @ModelAttribute TacoOrder tacoOrder) {
        log.info("=== DEBUG: Processing taco submission ===");
        log.debug("Received taco: {}", taco);
        log.debug("Current order has {} tacos", tacoOrder.getTacos().size());
        
        // Debug: Vis detaljert informasjon om ingredienser
        if (taco.getIngredients() != null) {
            log.debug("Selected ingredients:");
            taco.getIngredients().forEach(ingredient -> {
                log.debug("  - {} ({}): {}", ingredient.getId(), ingredient.getType(), ingredient.getName());
            });
        } else {
            log.warn("No ingredients selected!");
        }
        
        // Modern validering: Bruk domain object sine egne valideringsmetoder
        if (!taco.isValid()) {
            log.warn("=== VALIDATION FAILED ===");
            log.warn("Invalid taco submission: {}", taco);
            log.warn("Taco name: '{}'", taco.getName());
            log.warn("Ingredients count: {}", taco.getIngredients() != null ? taco.getIngredients().size() : 0);
            return "design"; // Returner til skjema med valideringsfeil
        }
        
        // Legg til designet taco i brukerens ordre (lagret i session)
        tacoOrder.addTaco(taco);
        log.info("Taco added to order. Order now contains {} tacos", tacoOrder.getTacos().size());
        
        // Ultra-moderne Java 21: Text blocks for strukturert logging med placeholders
        // Stream API med method reference og .toList() for å vise ingrediens-navn
        log.info("""
                === TACO PROCESSED SUCCESSFULLY ===
                - Name: {}
                - Ingredients: {}
                - Total ingredients: {}
                - Order total tacos: {}
                """, 
                taco.getName(), 
                taco.getIngredients().stream()
                    .map(Ingredient::getName)  // Method reference kunne vært ::getName
                    .toList(),                 // Java 16+ feature
                taco.getIngredients().size(),
                tacoOrder.getTacos().size());
        
        // POST-Redirect-GET pattern: Redirect for å unngå duplicate submissions
        return "redirect:/orders/current";
    }
}