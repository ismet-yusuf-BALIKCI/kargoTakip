package com.kargotakip.integration;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.model.TeslimatTipi;
import com.kargotakip.repository.GonderiRepository;
import com.kargotakip.service.GonderiService;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** HTML sayfalarını ve formları test eder. */
@SpringBootTest
@AutoConfigureMockMvc
class GonderiWebIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GonderiRepository repository;

    @Autowired
    private GonderiService service;

    private ResultActions formGonder(String agirlik, String mesafe) throws Exception {
        return mockMvc.perform(post("/gonderiler")
                .param("agirlikKg", agirlik)
                .param("mesafeKm", mesafe)
                .param("teslimatTipi", "STANDART"));
    }

    private Gonderi yeniGonderi() {
        return service.olustur(new BigDecimal("5"), new BigDecimal("100"), TeslimatTipi.STANDART);
    }

    @Test
    @DisplayName("Ana sayfa iki formla açılır")
    void anaSayfa() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KargoTakip")))
                .andExpect(content().string(containsString("olustur-btn")))
                .andExpect(content().string(containsString("sorgula-btn")));
    }

    @Test
    @DisplayName("GR-13 Geçerli form gönderi oluşturur ve detaya yönlendirir")
    void formlaOlusturur() throws Exception {
        long onceki = repository.count();

        formGonder("5", "100")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/gonderiler/KT-*"));

        assertEquals(onceki + 1, repository.count());
    }

    @DisplayName("GR-02/GR-05/GR-16 Hatalı form mesaj gösterir ve kayıt oluşmaz")
    @ParameterizedTest(name = "ağırlık={0}, mesafe={1}")
    @CsvSource({
            "31, 100, aşamaz",
            "5, 0, Mesafe 0 km",
            "abc, 100, geçerli bir sayı",
            "'', 100, Ağırlık zorunludur",
            "5.001, 100, 2 ondalık"
    })
    void hataliForm(String agirlik, String mesafe, String mesaj) throws Exception {
        long onceki = repository.count();

        formGonder(agirlik, mesafe)
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString(mesaj)));

        assertEquals(onceki, repository.count());
    }

    @Test
    @DisplayName("GR-14 Detay sayfası bilgileri ve durumu gösterir")
    void detaySayfasi() throws Exception {
        Gonderi g = yeniGonderi();
        service.durumGuncelle(g.getTakipKodu(), GonderiDurumu.KARGODA);

        mockMvc.perform(get("/gonderiler/{kod}", g.getTakipKodu()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(g.getTakipKodu())))
                .andExpect(content().string(containsString("85,00 TL")))
                .andExpect(content().string(containsString("<span>Kargoda</span>")));
    }

    @Test
    @DisplayName("GR-14 Sorgulama formu detay sayfasına yönlendirir")
    void sorgulama() throws Exception {
        Gonderi g = yeniGonderi();

        mockMvc.perform(get("/sorgula").param("takipKodu", g.getTakipKodu()))
                .andExpect(redirectedUrlPattern("/gonderiler/KT-*"));
    }

    @Test
    @DisplayName("GR-15 Olmayan kod için hata gösterilir")
    void olmayanKod() throws Exception {
        mockMvc.perform(get("/sorgula").param("takipKodu", "KT-YOK"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KT-YOK")));

        mockMvc.perform(get("/gonderiler/KT-YOK"))
                .andExpect(status().isNotFound());
    }
}
