package com.recipes.web;

import com.recipes.dto.UnitDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/units")
public class UnitWebController {

    static final RefSection SECTION = new RefSection("units", "Единицы измерения", "единицу",
            "В чём измеряется количество ингредиентов");

    private final RefPages pages;

    public UnitWebController(RefPages pages) {
        this.pages = pages;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search,
                       @RequestParam(name = "id", required = false) String id,
                       Model model) {
        return pages.list(SECTION, search, id, UnitDto.class, UnitDto[].class, model);
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return pages.form(SECTION, new UnitDto(), model);
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("item") UnitDto item, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, null, item, bindingResult, model, redirect);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        return pages.form(SECTION, pages.load(SECTION, id, UnitDto.class), model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @ModelAttribute("item") UnitDto item,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, id, item, bindingResult, model, redirect);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        return pages.delete(SECTION, id, redirect);
    }
}
