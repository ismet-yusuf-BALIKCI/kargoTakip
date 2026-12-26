package com.kargotakip.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kargotakip.exception.GecersizDurumGecisiException;
import com.kargotakip.exception.GecersizGonderiBilgisiException;
import com.kargotakip.exception.GonderiBulunamadiException;
import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.model.TeslimatTipi;
import com.kargotakip.repository.GonderiRepository;
import com.kargotakip.service.GonderiDurumService;
import com.kargotakip.service.GonderiService;
import com.kargotakip.service.TakipKoduUretici;
import com.kargotakip.service.UcretHesaplamaService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** GonderiService testleri; veritabanı ve kod üretici Mockito ile taklit edilir. */
@ExtendWith(MockitoExtension.class)
class GonderiServiceTest {

    @Mock
    private GonderiRepository repository;

    @Mock
    private TakipKoduUretici kodUretici;

    private GonderiService servis;

    @BeforeEach
    void hazirla() {
        servis = new GonderiService(repository, new UcretHesaplamaService(),
                new GonderiDurumService(), kodUretici);
    }

    private Gonderi gonderi() {
        return new Gonderi("KT-ABCDEFGH", BigDecimal.ONE, BigDecimal.TEN,
                TeslimatTipi.STANDART, new BigDecimal("56.00"));
    }

    @Test
    @DisplayName("GR-07/GR-13 Kod çakışırsa yenisi üretilir ve gönderi kaydedilir")
    void benzersizKodlaOlusturur() {
        when(kodUretici.uret()).thenReturn("KT-DOLU2222", "KT-BOS33333");
        when(repository.existsByTakipKodu("KT-DOLU2222")).thenReturn(true);
        when(repository.existsByTakipKodu("KT-BOS33333")).thenReturn(false);
        when(repository.save(any(Gonderi.class))).thenAnswer(c -> c.getArgument(0));

        Gonderi sonuc = servis.olustur(new BigDecimal("5"), new BigDecimal("100"),
                TeslimatTipi.STANDART);

        assertEquals("KT-BOS33333", sonuc.getTakipKodu());
        assertEquals(new BigDecimal("85.00"), sonuc.getUcret());
        assertEquals(GonderiDurumu.HAZIRLANIYOR, sonuc.getDurum());
    }

    @Test
    @DisplayName("GR-02 Geçersiz gönderi kaydedilmez")
    void gecersizGonderiKaydedilmez() {
        assertThrows(GecersizGonderiBilgisiException.class, () -> servis.olustur(
                new BigDecimal("31"), BigDecimal.TEN, TeslimatTipi.STANDART));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("GR-14 Takip kodu küçük harfle yazılsa da bulunur")
    void takipKoduylaBulur() {
        Gonderi kayit = gonderi();
        when(repository.findByTakipKodu("KT-ABCDEFGH")).thenReturn(Optional.of(kayit));

        assertEquals(kayit, servis.bul(" kt-abcdefgh "));
    }

    @Test
    @DisplayName("GR-15 Bulunamayan kod hata verir")
    void bulunamayanKod() {
        when(repository.findByTakipKodu("KT-YOK")).thenReturn(Optional.empty());

        assertThrows(GonderiBulunamadiException.class, () -> servis.bul("KT-YOK"));
    }

    @Test
    @DisplayName("GR-12 Geçersiz durum geçişi kaydedilmez")
    void gecersizGecisKaydedilmez() {
        when(repository.findByTakipKodu("KT-ABCDEFGH")).thenReturn(Optional.of(gonderi()));

        assertThrows(GecersizDurumGecisiException.class,
                () -> servis.durumGuncelle("KT-ABCDEFGH", GonderiDurumu.TESLIM_EDILDI));
        verify(repository, never()).save(any());
    }
}
