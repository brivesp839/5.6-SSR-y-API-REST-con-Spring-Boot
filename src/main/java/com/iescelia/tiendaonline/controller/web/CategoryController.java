package com.iescelia.tiendaonline.controller.web;

import com.iescelia.tiendaonline.dto.CategoryForm;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.mapper.CategoryMapper;
import com.iescelia.tiendaonline.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private static final String FORM_VIEW = "categories/form";
    private static final String REDIRECT_LIST = "redirect:/categories";

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("categoryForm", new CategoryForm());
        return FORM_VIEW;
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("categoryForm", categoryMapper.toForm(categoryService.findById(id)));
        return FORM_VIEW;
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            categoryService.save(form);
        } catch (DuplicateResourceException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("success", "Categoría guardada correctamente");
        return REDIRECT_LIST;
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Categoría eliminada correctamente");
        } catch (ResourceInUseException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_LIST;
    }
}