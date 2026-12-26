package com.kargotakip.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.repository.GonderiRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** API, servis ve H2 veritabanını birlikte test eder. */
@SpringBootTest
@AutoConfigureMockMvc
class GonderiApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GonderiRepository repository;

    private ResultActions olustur(String json) throws Exception {
        return mockMvc.perform(post("/api/gonderiler")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    /** Geçerli bir gönderi oluşturup takip kodunu döndürür. */
    private String yeniGonderi() throws Exception {
        String yanit = olustur("""
                {"agirlikKg": 5, "mesafeKm": 100, "teslimatTipi": "STANDART"}
                """)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(yanit, "$.takipKodu");
    }

    private ResultActions durumGuncelle(String kod, String durum) throws Exception {
        return mockMvc.perform(patch("/api/gonderiler/{kod}/durum", kod)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"durum\": \"" + durum + "\"}"));
    }

    @Test
    @DisplayName("GR-06/GR-07/GR-13 API gönderi oluşturur ve veritabanına kaydeder")
    void olusturVeKaydet() throws Exception {
        String yanit = olustur("""
                {"agirlikKg": 5, "mesafeKm": 100, "teslimatTipi": "HIZLI"}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.ucret").value(106.25))
                .andExpect(jsonPath("$.durum").value("HAZIRLANIYOR"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        String kod = JsonPath.read(yanit, "$.takipKodu");
        Gonderi kayit = repository.findByTakipKodu(kod).orElseThrow();
        assertEquals("106.25", kayit.getUcret().toPlainString());
    }

    @Test
    @DisplayName("GR-14 Takip koduyla sorgulanır")
    void sorgula() throws Exception {
        String kod = yeniGonderi();

        mockMvc.perform(get("/api/gonderiler/{kod}", kod))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.takipKodu").value(kod))
                .andExpect(jsonPath("$.ucret").value(85.0));
    }

    @Test
    @DisplayName("GR-15 Olmayan takip kodu 404 döndürür")
    void bulunamadi() throws Exception {
        mockMvc.perform(get("/api/gonderiler/KT-YOK"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mesaj").exists());
    }

    @Test
    @DisplayName("GR-08/GR-09 Durum sırayla güncellenir ve kaydedilir")
    void durumGuncellenir() throws Exception {
        String kod = yeniGonderi();

        durumGuncelle(kod, "KARGODA").andExpect(status().isOk());
        durumGuncelle(kod, "TESLIM_EDILDI").andExpect(status().isOk());

        assertEquals(GonderiDurumu.TESLIM_EDILDI,
                repository.findByTakipKodu(kod).orElseThrow().getDurum());
    }

    @Test
    @DisplayName("GR-11/GR-12 Teslim edilen iptal edilemez, kayıt değişmez")
    void teslimEdilenIptalEdilemez() throws Exception {
        String kod = yeniGonderi();
        durumGuncelle(kod, "KARGODA").andExpect(status().isOk());
        durumGuncelle(kod, "TESLIM_EDILDI").andExpect(status().isOk());

        durumGuncelle(kod, "IPTAL").andExpect(status().isConflict());

        assertEquals(GonderiDurumu.TESLIM_EDILDI,
                repository.findByTakipKodu(kod).orElseThrow().getDurum());
    }

    @DisplayName("GR-02/GR-05/GR-16 Hatalı istek 400 döndürür ve kayıt oluşmaz")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "{\"agirlikKg\": 31, \"mesafeKm\": 100, \"teslimatTipi\": \"STANDART\"}",
            "{\"agirlikKg\": 5, \"mesafeKm\": 0, \"teslimatTipi\": \"STANDART\"}",
            "{\"agirlikKg\": 5.001, \"mesafeKm\": 100, \"teslimatTipi\": \"STANDART\"}",
            "{\"mesafeKm\": 100, \"teslimatTipi\": \"STANDART\"}",
            "{\"agirlikKg\": 5, \"mesafeKm\": 100, \"teslimatTipi\": \"UCAK\"}",
            "bozuk"
    })
    void hataliIstek(String json) throws Exception {
        long onceki = repository.count();

        olustur(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mesaj").exists());

        assertEquals(onceki, repository.count());
    }
}
