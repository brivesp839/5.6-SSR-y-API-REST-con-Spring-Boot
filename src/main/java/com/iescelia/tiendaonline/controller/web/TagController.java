package com.iescelia.tiendaonline.controller.web;

import com.iescelia.tiendaonline.dto.TagForm;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.mapper.TagMapper;
import com.iescelia.tiendaonline.service.TagService;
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
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private static final String FORM_VIEW = "tags/form";
    private static final String REDIRECT_LIST = "redirect:/tags";

    private final TagService tagService;
    private final TagMapper tagMapper;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("tagForm", new TagForm());
        return FORM_VIEW;
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("tagForm", tagMapper.toForm(tagService.findById(id)));
        return FORM_VIEW;
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("tagForm") TagForm form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            tagService.save(form);
        } catch (DuplicateResourceException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("success", "Etiqueta guardada correctamente");
        return REDIRECT_LIST;
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            tagService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Etiqueta eliminada correctamente");
        } catch (ResourceInUseException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_LIST;
    }
}