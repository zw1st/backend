package ru.ulstu.is.server.api.category;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import ru.ulstu.is.server.entities.projections.CategoryStatsProjection;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.CategoryService;

@Profile("mvc")
@Controller
@RequestMapping("/categories")
public class CategoryMvcController {
    private static final String VIEW = "categories/list";
    private static final String VIEW_STATS = "categories/stats";
    private static final String VIEW_EDIT = "categories/edit";

    private static final String ATR_CATEGORY = "category";
    private static final String ATR_CATEGORIES = "categories";
    private static final String ATR_STATS = "stats";

    private static final String ATR_PAGE = "page";

    private final CategoryService categoryService;

    public CategoryMvcController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            Model model) {

        final PageRs<CategoryRs> categories = categoryService.getAll(
                PageHelper.toPageable(page, size));

        if (categories.itemsCount() == 0 && page > 1) {
            return "redirect:/categories";
        }

        model.addAttribute(ATR_CATEGORIES, categories);
        model.addAttribute(ATR_PAGE, page);

        return VIEW;
    }

    @GetMapping(value = { "/edit", "/edit/" })
    public String create(@RequestParam(defaultValue = "1") int page, Model model) {
        // Предполагаем, что у вас есть CategoryRq
        final CategoryRq category = new CategoryRq("");

        model.addAttribute(ATR_CATEGORY, category);
        model.addAttribute(ATR_PAGE, page);

        return VIEW_EDIT;
    }

    @PostMapping(value = { "/edit", "/edit/" })
    public String create(
            @RequestParam(defaultValue = "1") int page,
            @ModelAttribute(name = ATR_CATEGORY) @Valid CategoryRq dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(ATR_PAGE, page);
            return VIEW_EDIT;
        }

        categoryService.create(dto);

        redirectAttributes.addAttribute("page", page);
        redirectAttributes.addFlashAttribute("success", "Категория успешно создана!");

        return "redirect:/categories";
    }

    @GetMapping("/stats")
    public String getStatistics(Model model) {
        List<CategoryStatsProjection> statistics = categoryService.getStatistics();

        long totalProducts = statistics.stream()
                .mapToLong(
                        CategoryStatsProjection::getProductCount)
                .sum();

        double avgPriceOverall = statistics.stream()
                .filter(stat -> stat.getAvgPrice() != null)
                .mapToDouble(
                        CategoryStatsProjection::getAvgPrice)
                .average()
                .orElse(0.0);

        model.addAttribute(ATR_STATS, statistics);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("avgPriceOverall", avgPriceOverall);
        model.addAttribute("categoriesCount", statistics.size());

        return VIEW_STATS;
    }
}
