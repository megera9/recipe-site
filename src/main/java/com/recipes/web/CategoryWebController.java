package com.recipes.web;

import com.recipes.dto.CategoryDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryWebController {

    static final RefSection SECTION = new RefSection("categories", "Категории", "категорию",
            "Разделы, по которым сгруппированы рецепты");

    private final RefPages pages;

    public CategoryWebController(RefPages pages) {
        this.pages = pages;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search,
                       @RequestParam(name = "id", required = false) String id,
                       Model model) {
        return pages.list(SECTION, search, id, CategoryDto.class, CategoryDto[].class, model);
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return pages.form(SECTION, new CategoryDto(), model);
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("item") CategoryDto item, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, null, item, bindingResult, model, redirect);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        return pages.form(SECTION, pages.load(SECTION, id, CategoryDto.class), model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @ModelAttribute("item") CategoryDto item,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, id, item, bindingResult, model, redirect);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        return pages.delete(SECTION, id, redirect);
    }
}
