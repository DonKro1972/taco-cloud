package com.kenneth.taco.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import com.kenneth.taco.domain.TacoOrder;

/**
 * Moderne Spring MVC Controller som håndterer ordre-relaterte requests.
 * 
 * @Controller: Markerer denne klassen som en Spring MVC controller.
 * @RequestMapping: Alle metoder håndterer URLs som starter med "/orders".
 * 
 * Moderne tilnærming: Bruker HttpSession direkte i stedet for @SessionAttributes.
 * Dette gir mer eksplisitt kontroll over session-håndtering.
 */
@Slf4j
@Controller
@RequestMapping("/orders")
public class OrderController {

    /**
     * Viser gjeldende ordre med alle tacos som er lagt til.
     * 
     * MODERNE TILNÆRMING: Eksplisitt session-håndtering med HttpSession.
     * Dette gir full kontroll og er lettere å forstå enn @SessionAttributes.
     * 
     * @param session HTTP session for å hente TacoOrder
     * @param model Spring's Model for å sende data til template
     * @return Template navn for å vise ordren
     */
    @GetMapping("/current")
    public String orderForm(HttpSession session, Model model) {
        log.info("=== ORDER CONTROLLER: Displaying current order (moderne versjon) ===");
        
        // Eksplisitt henting av TacoOrder fra session
        var tacoOrder = (TacoOrder) session.getAttribute("tacoOrder");
        
        if (tacoOrder == null) {
            log.warn("No TacoOrder found in session, creating new empty order");
            tacoOrder = new TacoOrder();
            session.setAttribute("tacoOrder", tacoOrder);
        }
        
        log.debug("Order contains {} tacos", tacoOrder.getTacos().size());
        
        // Log alle tacos i ordren
        tacoOrder.getTacos().forEach(taco -> {
            log.debug("Taco '{}' with {} ingredients: {}", 
                     taco.getName(), 
                     taco.getIngredients().size(),
                     taco.getIngredients().stream()
                         .map(ingredient -> ingredient.getName())
                         .toList());
        });
        
        model.addAttribute("order", tacoOrder);
        return "orderForm";  // Returnerer orderForm.html template
    }

    @PostMapping
    public String processOrder(@ModelAttribute TacoOrder order, HttpSession session) {
        log.info("=== ORDER SUBMISSION (moderne versjon) ===");
        log.info("Order submitted: {}", order);
        
        // Moderne session-rensing (ikke sessionStatus.setComplete())
        session.removeAttribute("tacoOrder");
        log.info("Session cleared after order submission");
        
        return "redirect:/";
    }
}
