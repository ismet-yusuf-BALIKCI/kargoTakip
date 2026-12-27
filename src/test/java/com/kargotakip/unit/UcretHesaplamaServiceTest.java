package com.kargotakip.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.kargotakip.exception.GecersizGonderiBilgisiException;
import com.kargotakip.model.TeslimatTipi;
import com.kargotakip.service.UcretHesaplamaService;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Ücret hesaplama kurallarının ve sınır değerlerinin testleri. */
class UcretHesaplamaServiceTest {

    private final UcretHesaplamaService servis = new UcretHesaplamaService();

    @DisplayName("GR-01/GR-03/GR-04 Tarife sınırlarında ücret doğru hesaplanır")
    @ParameterizedTest(name = "{0} kg, {1} km, {2} = {3} TL")
    @CsvSource({
            "0.01, 100, STANDART, 60.05",
            "1,    100, STANDART, 65.00",
            "10,   100, STANDART, 110.00",
            "10.01,100, STANDART, 195.08",
            "11,   100, STANDART, 203.00",
            "30,   100, STANDART, 355.00"
    })
    void tarifeSinirlari(BigDecimal kg, BigDecimal km, TeslimatTipi tip, BigDecimal beklenen) {
        assertEquals(beklenen, servis.hesapla(kg, km, tip));
    }

    @Test
    @DisplayName("GR-06 Hızlı teslimat ücrete %25 ekler")
    void hizliTeslimatFarki() {
        BigDecimal kg = new BigDecimal("5");
        BigDecimal km = new BigDecimal("100");

        assertEquals(new BigDecimal("85.00"), servis.hesapla(kg, km, TeslimatTipi.STANDART));
        assertEquals(new BigDecimal("106.25"), servis.hesapla(kg, km, TeslimatTipi.HIZLI));
    }

    @DisplayName("GR-01/GR-02 Geçersiz ağırlık reddedilir")
    @ParameterizedTest(name = "ağırlık = {0}")
    @ValueSource(strings = {"-1", "0", "30.01", "31"})
    void gecersizAgirlik(String kg) {
        assertThrows(GecersizGonderiBilgisiException.class,
                () -> servis.hesapla(new BigDecimal(kg), BigDecimal.TEN, TeslimatTipi.STANDART));
    }

    @DisplayName("GR-05 Geçersiz mesafe reddedilir")
    @ParameterizedTest(name = "mesafe = {0}")
    @ValueSource(strings = {"-5", "0"})
    void gecersizMesafe(String km) {
        assertThrows(GecersizGonderiBilgisiException.class,
                () -> servis.hesapla(BigDecimal.ONE, new BigDecimal(km), TeslimatTipi.STANDART));
    }

    @Test
    @DisplayName("GR-01/GR-05 Boş girdiler reddedilir")
    void bosGirdiler() {
        assertThrows(GecersizGonderiBilgisiException.class,
                () -> servis.hesapla(null, BigDecimal.TEN, TeslimatTipi.STANDART));
        assertThrows(GecersizGonderiBilgisiException.class,
                () -> servis.hesapla(BigDecimal.ONE, null, TeslimatTipi.STANDART));
        assertThrows(GecersizGonderiBilgisiException.class,
                () -> servis.hesapla(BigDecimal.ONE, BigDecimal.TEN, null));
    }

    @DisplayName("GR-05 Pozitif mesafe kabul edilir")
    @ParameterizedTest(name = "mesafe = {0} km, ücret = {1} TL")
    @CsvSource({
            "0.5, 55.05",
            "1,   55.10"
    })
    void pozitifMesafe(BigDecimal km, BigDecimal beklenen) {
        assertEquals(beklenen, servis.hesapla(BigDecimal.ONE, km, TeslimatTipi.STANDART));
    }

    @DisplayName("GR-04/GR-06 Ağır tarifede hızlı teslimat ücreti doğru hesaplanır")
    @ParameterizedTest(name = "{0} kg, 100 km, HIZLI = {1} TL")
    @CsvSource({
            "10.01, 243.85",
            "11,    253.75",
            "30,    443.75"
    })
    void agirHizliTeslimat(BigDecimal kg, BigDecimal beklenen) {
        assertEquals(beklenen, servis.hesapla(kg, new BigDecimal("100"), TeslimatTipi.HIZLI));
    }
}
