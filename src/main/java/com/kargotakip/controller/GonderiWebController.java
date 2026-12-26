package com.kargotakip.controller;

import com.kargotakip.dto.GonderiFormu;
import com.kargotakip.dto.GonderiYaniti;
import com.kargotakip.exception.GecersizGonderiBilgisiException;
import com.kargotakip.exception.GonderiBulunamadiException;
import com.kargotakip.model.Gonderi;
import com.kargotakip.service.GonderiService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HTML sayfalarını yönetir. İş kuralı içermez, işi GonderiService'e verir. */
@Controller
public class GonderiWebController {

    private final GonderiService service;

    public GonderiWebController(GonderiService service) {
        this.service = service;
    }

    /** Ana sayfayı boş formla açar. */
    @GetMapping("/")
    public String anaSayfa(Model model) {
        model.addAttribute("istek", new GonderiFormu());
        return "index";
    }

    /** Formu kontrol eder, gönderiyi oluşturur ve detay sayfasına yönlendirir. */
    @PostMapping("/gonderiler")
    public String olustur(@Valid @ModelAttribute("istek") GonderiFormu istek,
                          BindingResult sonuc, Model model, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            return "index";
        }
        try {
            Gonderi g = service.olustur(istek.getAgirlikKg(), istek.getMesafeKm(),
                    istek.getTeslimatTipi());
            // Sayfa yenilenince gönderi ikinci kez oluşmasın diye yönlendirme yapılır
            yonlendirme.addFlashAttribute("yeni", true);
            yonlendirme.addAttribute("takipKodu", g.getTakipKodu());
            return "redirect:/gonderiler/{takipKodu}";
        } catch (GecersizGonderiBilgisiException e) {
            model.addAttribute("hata", e.getMessage());
            return "index";
        }
    }

    /** Sorgulama formundan gelen kodu arar. */
    @GetMapping("/sorgula")
    public String sorgula(@RequestParam(defaultValue = "") String takipKodu, Model model,
                          RedirectAttributes yonlendirme) {
        if (takipKodu.isBlank()) {
            return sorguHatasi(model, "Takip kodu girin.");
        }
        try {
            yonlendirme.addAttribute("takipKodu", service.bul(takipKodu).getTakipKodu());
            return "redirect:/gonderiler/{takipKodu}";
        } catch (GonderiBulunamadiException e) {
            return sorguHatasi(model, e.getMessage());
        }
    }

    /** Gönderi bilgilerini ve durum göstergesini gösterir. */
    @GetMapping("/gonderiler/{takipKodu}")
    public String detay(@PathVariable String takipKodu, Model model, HttpServletResponse yanit) {
        try {
            model.addAttribute("gonderi", GonderiYaniti.from(service.bul(takipKodu)));
            return "gonderi-detay";
        } catch (GonderiBulunamadiException e) {
            yanit.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return sorguHatasi(model, e.getMessage());
        }
    }

    private String sorguHatasi(Model model, String mesaj) {
        model.addAttribute("istek", new GonderiFormu());
        model.addAttribute("sorguHatasi", mesaj);
        return "index";
    }
}
