package com.recipes.web;

import com.recipes.dto.IngredientDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ingredients")
public class IngredientWebController {

    static final RefSection SECTION = new RefSection("ingredients", "Ингредиенты", "ингредиент",
            "Продукты и их калорийность на 100 г");

    private final RefPages pages;

    public IngredientWebController(RefPages pages) {
        this.pages = pages;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search,
                       @RequestParam(name = "id", required = false) String id,
                       Model model) {
        return pages.list(SECTION, search, id, IngredientDto.class, IngredientDto[].class, model);
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return pages.form(SECTION, new IngredientDto(), model);
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("item") IngredientDto item, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, null, item, bindingResult, model, redirect);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        return pages.form(SECTION, pages.load(SECTION, id, IngredientDto.class), model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @ModelAttribute("item") IngredientDto item,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, id, item, bindingResult, model, redirect);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        return pages.delete(SECTION, id, redirect);
    }
}
