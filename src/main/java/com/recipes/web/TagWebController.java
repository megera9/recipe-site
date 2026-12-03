package com.recipes.web;

import com.recipes.dto.TagDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tags")
public class TagWebController {

    static final RefSection SECTION = new RefSection("tags", "Теги", "тег",
            "Метки, по которым удобно подбирать рецепты");

    private final RefPages pages;

    public TagWebController(RefPages pages) {
        this.pages = pages;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search,
                       @RequestParam(name = "id", required = false) String id,
                       Model model) {
        return pages.list(SECTION, search, id, TagDto.class, TagDto[].class, model);
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return pages.form(SECTION, new TagDto(), model);
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("item") TagDto item, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, null, item, bindingResult, model, redirect);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        return pages.form(SECTION, pages.load(SECTION, id, TagDto.class), model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @ModelAttribute("item") TagDto item,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        return pages.save(SECTION, id, item, bindingResult, model, redirect);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        return pages.delete(SECTION, id, redirect);
    }
}
