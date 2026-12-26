package com.kargotakip.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.kargotakip.exception.GecersizDurumGecisiException;
import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.model.TeslimatTipi;
import com.kargotakip.service.GonderiDurumService;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Durum geçişlerinin 16 olası birleşimini test eder. */
class GonderiDurumServiceTest {

    private final GonderiDurumService servis = new GonderiDurumService();

    /** Test için istenen duruma getirilmiş gönderi hazırlar. */
    private Gonderi gonderi(GonderiDurumu durum) {
        Gonderi g = new Gonderi("TEST-1", BigDecimal.ONE, BigDecimal.TEN,
                TeslimatTipi.STANDART, new BigDecimal("56.00"));
        g.setDurum(durum);
        return g;
    }

    @Test
    @DisplayName("GR-07 Yeni gönderi HAZIRLANIYOR durumundadır")
    void yeniGonderi() {
        Gonderi g = new Gonderi("TEST-2", BigDecimal.ONE, BigDecimal.TEN,
                TeslimatTipi.STANDART, new BigDecimal("56.00"));
        assertEquals(GonderiDurumu.HAZIRLANIYOR, g.getDurum());
    }

    @DisplayName("GR-08/GR-09/GR-10 İzin verilen geçişler yapılır")
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "HAZIRLANIYOR, KARGODA",
            "HAZIRLANIYOR, IPTAL",
            "KARGODA, TESLIM_EDILDI"
    })
    void gecerliGecis(GonderiDurumu mevcut, GonderiDurumu yeni) {
        Gonderi g = gonderi(mevcut);
        servis.durumDegistir(g, yeni);
        assertEquals(yeni, g.getDurum());
    }

    @DisplayName("GR-10/GR-11/GR-12 Geçersiz geçiş reddedilir ve durum değişmez")
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "HAZIRLANIYOR, HAZIRLANIYOR",
            "HAZIRLANIYOR, TESLIM_EDILDI",
            "KARGODA, HAZIRLANIYOR",
            "KARGODA, KARGODA",
            "KARGODA, IPTAL",
            "TESLIM_EDILDI, HAZIRLANIYOR",
            "TESLIM_EDILDI, KARGODA",
            "TESLIM_EDILDI, TESLIM_EDILDI",
            "TESLIM_EDILDI, IPTAL",
            "IPTAL, HAZIRLANIYOR",
            "IPTAL, KARGODA",
            "IPTAL, TESLIM_EDILDI",
            "IPTAL, IPTAL"
    })
    void gecersizGecis(GonderiDurumu mevcut, GonderiDurumu yeni) {
        Gonderi g = gonderi(mevcut);
        assertThrows(GecersizDurumGecisiException.class, () -> servis.durumDegistir(g, yeni));
        assertEquals(mevcut, g.getDurum());
    }
}
