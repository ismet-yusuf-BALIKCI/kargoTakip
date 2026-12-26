package com.kargotakip.service;

import com.kargotakip.exception.GonderiBulunamadiException;
import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.model.TeslimatTipi;
import com.kargotakip.repository.GonderiRepository;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gönderi oluşturma, sorgulama ve durum güncelleme işlemlerini yönetir. */
@Service
public class GonderiService {

    private final GonderiRepository repository;
    private final UcretHesaplamaService ucretService;
    private final GonderiDurumService durumService;
    private final TakipKoduUretici kodUretici;

    public GonderiService(GonderiRepository repository, UcretHesaplamaService ucretService,
                          GonderiDurumService durumService, TakipKoduUretici kodUretici) {
        this.repository = repository;
        this.ucretService = ucretService;
        this.durumService = durumService;
        this.kodUretici = kodUretici;
    }

    /** Ücreti hesaplar, benzersiz takip kodu verir ve gönderiyi kaydeder. */
    @Transactional
    public Gonderi olustur(BigDecimal agirlikKg, BigDecimal mesafeKm, TeslimatTipi tip) {
        BigDecimal ucret = ucretService.hesapla(agirlikKg, mesafeKm, tip);
        return repository.save(new Gonderi(benzersizKod(), agirlikKg, mesafeKm, tip, ucret));
    }

    /** Takip koduna göre gönderiyi getirir; büyük/küçük harf fark etmez. */
    @Transactional(readOnly = true)
    public Gonderi bul(String takipKodu) {
        // Locale.ROOT: Türkçe sistemde "i" harfinin "İ" olmasını engeller
        String kod = takipKodu.trim().toUpperCase(Locale.ROOT);
        return repository.findByTakipKodu(kod)
                .orElseThrow(() -> new GonderiBulunamadiException(kod));
    }

    /** Durum kuralını denetler; geçiş geçersizse hiçbir şey kaydedilmez. */
    @Transactional
    public Gonderi durumGuncelle(String takipKodu, GonderiDurumu yeniDurum) {
        Gonderi gonderi = bul(takipKodu);
        durumService.durumDegistir(gonderi, yeniDurum);
        return repository.save(gonderi);
    }

    /** Veritabanında olmayan bir kod bulana kadar üretir. */
    private String benzersizKod() {
        String kod = kodUretici.uret();
        while (repository.existsByTakipKodu(kod)) {
            kod = kodUretici.uret();
        }
        return kod;
    }
}
