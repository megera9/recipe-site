package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.client.ApiException;
import com.recipes.dto.HasId;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Component
public class RefPages {

    private final ApiClient api;

    public RefPages(ApiClient api) {
        this.api = api;
    }

    public <T extends HasId> String list(RefSection section, String search, String id,
                                         Class<T> type, Class<T[]> arrayType, Model model) {
        List<T> items;
        if (id != null && !id.isBlank()) {
            items = findById(section, id, type, model);
        } else {
            items = api.getList(section.getApiPath(), ApiClient.params("search", search), arrayType);
        }
        model.addAttribute("section", section);
        model.addAttribute("items", items);
        model.addAttribute("search", search);
        model.addAttribute("id", id);
        return "ref/list";
    }

    private <T> List<T> findById(RefSection section, String id, Class<T> type, Model model) {
        try {
            Long parsed = WebUtils.parseIdOrNull(id);
            return List.of(api.get(section.getApiPath() + "/{id}", type, parsed));
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Id должен быть целым числом");
        } catch (ApiException e) {
            if (e.getStatus() != 404) {
                throw e;
            }
            model.addAttribute("error", e.getMessage());
        }
        return List.of();
    }

    public String form(RefSection section, Object item, Model model) {
        model.addAttribute("section", section);
        model.addAttribute("item", item);
        return "ref/form";
    }

    public <T> T load(RefSection section, Long id, Class<T> type) {
        return api.get(section.getApiPath() + "/{id}", type, id);
    }

    /** Создание (id == null) или изменение записи через API. */
    public String save(RefSection section, Long id, HasId item, BindingResult bindingResult,
                       Model model, RedirectAttributes redirect) {
        item.setId(id);
        if (bindingResult.hasErrors()) {
            return form(section, item, model);
        }
        try {
            if (id == null) {
                api.post(section.getApiPath(), item, Map.class);
                redirect.addFlashAttribute("success", "Запись добавлена");
            } else {
                api.put(section.getApiPath() + "/{id}", item, Map.class, id);
                redirect.addFlashAttribute("success", "Изменения сохранены");
            }
            return "redirect:/" + section.getPath();
        } catch (ApiException e) {
            if (e.getStatus() != 400) {
                throw e;
            }
            WebUtils.applyApiErrors(e, bindingResult);
            return form(section, item, model);
        }
    }

    public String delete(RefSection section, Long id, RedirectAttributes redirect) {
        try {
            api.delete(section.getApiPath() + "/{id}", id);
            redirect.addFlashAttribute("success", "Запись удалена");
        } catch (ApiException e) {
            if (e.getStatus() != 404 && e.getStatus() != 409) {
                throw e;
            }
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/" + section.getPath();
    }
}
