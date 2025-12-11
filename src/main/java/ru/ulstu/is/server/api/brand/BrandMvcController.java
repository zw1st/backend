package ru.ulstu.is.server.api.brand;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import ru.ulstu.is.server.entities.projections.BrandStatsProjection;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.BrandService;

@Controller
@RequestMapping("/brands")
@SessionAttributes(BrandMvcController.ATR_SEARCH_HISTORY) // ← СЕССИОННАЯ ПЕРЕМЕННАЯ
public class BrandMvcController {
    private static final String VIEW = "brands/list";
    private static final String VIEW_EDIT = "brands/edit";
    private static final String VIEW_STATS = "brands/stats";

    private static final String ATR_BRAND = "brand";
    private static final String ATR_BRANDS = "brands";
    private static final String ATR_STATS = "stats";
    private static final String ATR_PAGE = "page";
    public static final String ATR_SEARCH_HISTORY = "brandSearchHistory";
    private static final int MAX_HISTORY_SIZE = 5;

    private final BrandService brandService;

    public BrandMvcController(BrandService brandService) {
        this.brandService = brandService;
    }

    @ModelAttribute(ATR_SEARCH_HISTORY)
    public List<String> brandSearchHistory() {
        return new ArrayList<>(); // Пустой список по умолчанию
    }

    // 1. GET /brands - список брендов с пагинацией
    @GetMapping
    public String getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) String search,
            @ModelAttribute(ATR_SEARCH_HISTORY) List<String> searchHistory,
            Model model) {

        if (search != null && !search.trim().isEmpty()) {
            updateSearchHistory(searchHistory, search.trim());
            model.addAttribute("currentSearch", search);
        }

        PageRs<BrandRs> brands;
        if (search != null && !search.trim().isEmpty()) {
            brands = brandService.searchByName(search, PageHelper.toPageable(page, size));
        } else {
            brands = brandService.getAll(PageHelper.toPageable(page, size));
        }

        model.addAttribute(ATR_BRANDS, brands);
        model.addAttribute(ATR_PAGE, page);

        // История уже в модели через @ModelAttribute

        return VIEW;
    }

    // 2. GET /brands/edit - форма создания нового бренда
    @GetMapping(value = { "/edit", "/edit/" })
    public String create(@RequestParam(defaultValue = "1") int page, Model model) {
        // Пустой BrandRq для формы
        final BrandRq brand = new BrandRq("");

        model.addAttribute(ATR_BRAND, brand);
        model.addAttribute(ATR_PAGE, page);

        return VIEW_EDIT;
    }

    // 3. POST /brands/edit - обработка создания бренда
    @PostMapping(value = { "/edit", "/edit/" })
    public String create(
            @RequestParam(defaultValue = "1") int page,
            @ModelAttribute(name = ATR_BRAND) @Valid BrandRq dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(ATR_PAGE, page);
            return VIEW_EDIT;
        }

        // Создаем бренд через существующий сервис
        final BrandRs brand = brandService.create(dto);

        redirectAttributes.addAttribute(ATR_PAGE, page);
        redirectAttributes.addFlashAttribute("successSave", true);

        // В вашем случае нет отдельной страницы редактирования,
        // поэтому редиректим на список
        return "redirect:/" + ATR_BRANDS;
    }

    @GetMapping("/stats")
    public String getStatistics(Model model) {
        List<BrandStatsProjection> statistics = brandService.getStatistics();

        // Рассчитаем общую статистику
        long totalProducts = statistics.stream()
                .mapToLong(BrandStatsProjection::getProductCount)
                .sum();

        double avgPriceOverall = statistics.stream()
                .filter(stat -> stat.getAvgPrice() != null)
                .mapToDouble(BrandStatsProjection::getAvgPrice)
                .average()
                .orElse(0.0);

        model.addAttribute(ATR_STATS, statistics);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("avgPriceOverall", avgPriceOverall);
        model.addAttribute("brandsCount", statistics.size());

        return VIEW_STATS;
    }

    @PostMapping("/clear-history")
    public String clearHistory(SessionStatus sessionStatus) {
        // Очищаем ВСЕ сессионные атрибуты этого контроллера
        sessionStatus.setComplete();
        return "redirect:/brands";
    }

    // Вспомогательный метод для обновления истории
    private void updateSearchHistory(List<String> history, String newSearch) {
        // Удаляем дубликат (если есть)
        history.remove(newSearch);

        // Добавляем в начало
        history.add(0, newSearch);

        // Ограничиваем размер
        while (history.size() > MAX_HISTORY_SIZE) {
            history.remove(history.size() - 1);
        }
    }
}
