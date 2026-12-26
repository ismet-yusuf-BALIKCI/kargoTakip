package com.kargotakip.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Uygulamayı rastgele bir portta açar ve Chrome üzerinden kullanıcı gibi test eder.
 * Tarayıcıyı görerek izlemek için -Dheadless=false verilir.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GonderiAkisiE2E {

    private static WebDriver tarayici;

    @LocalServerPort
    private int port;

    /** Testlerden önce tek bir Chrome açar; sürücüyü Selenium kendisi bulur. */
    @BeforeAll
    static void tarayiciyiAc() {
        ChromeOptions secenekler = new ChromeOptions();
        if (!"false".equals(System.getProperty("headless"))) {
            secenekler.addArguments("--headless=new");
        }
        secenekler.addArguments("--window-size=1280,900");
        tarayici = new ChromeDriver(secenekler);
    }

    @AfterAll
    static void tarayiciyiKapat() {
        if (tarayici != null) {
            tarayici.quit();
        }
    }

    private void anaSayfayaGit() {
        tarayici.get("http://localhost:" + port + "/");
    }

    /** Öğe ekranda görünene kadar en çok 10 saniye bekler. */
    private WebElement bekle(String id) {
        return new WebDriverWait(tarayici, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    private String metin(String id) {
        return bekle(id).getText();
    }

    private void formuGonder(String agirlik, String mesafe, String teslimatTipi) {
        anaSayfayaGit();
        bekle("agirlikKg").sendKeys(agirlik);
        bekle("mesafeKm").sendKeys(mesafe);
        new Select(bekle("teslimatTipi")).selectByValue(teslimatTipi);
        bekle("olustur-btn").click();
    }

    private void sorgula(String takipKodu) {
        anaSayfayaGit();
        bekle("sorgu-takipKodu").sendKeys(takipKodu);
        bekle("sorgula-btn").click();
    }

    @Test
    @DisplayName("Ana sayfa başlık ve formlarla açılır")
    void anaSayfaAcilir() {
        anaSayfayaGit();

        assertEquals("KargoTakip", tarayici.getTitle());
        assertTrue(bekle("olustur-btn").isDisplayed());
        assertTrue(bekle("sorgula-btn").isDisplayed());
    }

    @Test
    @DisplayName("GR-06/GR-07/GR-14 Gönderi oluşturulur ve takip koduyla sorgulanır")
    void olusturVeSorgula() {
        formuGonder("5", "100", "HIZLI");

        String kod = metin("takip-kodu");
        assertTrue(kod.startsWith("KT-"));
        assertEquals("106,25 TL", metin("ucret"));

        sorgula(kod.toLowerCase(java.util.Locale.ROOT));

        assertEquals(kod, metin("takip-kodu"));
        assertEquals("Hazırlanıyor", metin("durum"));
        assertEquals("5 kg", metin("agirlik"));
        assertEquals("100 km", metin("mesafe"));
        assertEquals("Hızlı", metin("teslimat"));
        assertEquals("106,25 TL", metin("ucret"));
    }

    @Test
    @DisplayName("GR-02 30 kg üstü gönderi için hata gösterilir")
    void agirGonderiReddedilir() {
        formuGonder("31", "100", "STANDART");

        assertEquals("Ağırlık 30 kg'ı aşamaz.", metin("hata"));
    }

    @Test
    @DisplayName("GR-15 Olmayan takip kodu için hata gösterilir")
    void olmayanKod() {
        sorgula("KT-YOK");

        assertTrue(metin("sorgu-hatasi").contains("KT-YOK"));
    }
}
