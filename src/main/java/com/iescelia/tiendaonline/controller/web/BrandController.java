package com.iescelia.tiendaonline.controller.web;

import com.iescelia.tiendaonline.dto.BrandForm;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.mapper.BrandMapper;
import com.iescelia.tiendaonline.service.BrandService;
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
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {

    private static final String FORM_VIEW = "brands/form";
    private static final String REDIRECT_LIST = "redirect:/brands";

    private final BrandService brandService;
    private final BrandMapper brandMapper;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("brands", brandService.findAll());
        return "brands/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("brandForm", new BrandForm());
        return FORM_VIEW;
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("brandForm", brandMapper.toForm(brandService.findById(id)));
        return FORM_VIEW;
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("brandForm") BrandForm form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            brandService.save(form);
        } catch (DuplicateResourceException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("success", "Marca guardada correctamente");
        return REDIRECT_LIST;
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            brandService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Marca eliminada correctamente");
        } catch (ResourceInUseException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_LIST;
    }
}