package com.kargotakip.service;

import com.kargotakip.exception.GecersizGonderiBilgisiException;
import com.kargotakip.model.TeslimatTipi;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/** Kargo ücretini ağırlık, mesafe ve teslimat tipine göre hesaplar. */
@Service
public class UcretHesaplamaService {

    /** Girdileri doğrular ve ücreti TL olarak, iki ondalık basamakla döndürür. */
    public BigDecimal hesapla(BigDecimal agirlikKg, BigDecimal mesafeKm, TeslimatTipi tip) {
        dogrula(agirlikKg, mesafeKm, tip);

        boolean agir = agirlikKg.compareTo(UcretTarifesi.STANDART_UST_SINIR_KG) > 0;
        BigDecimal taban = agir ? UcretTarifesi.AGIR_TABAN : UcretTarifesi.STANDART_TABAN;
        BigDecimal kgUcreti = agir ? UcretTarifesi.AGIR_KG_UCRETI : UcretTarifesi.STANDART_KG_UCRETI;
        BigDecimal kmUcreti = agir ? UcretTarifesi.AGIR_KM_UCRETI : UcretTarifesi.STANDART_KM_UCRETI;

        BigDecimal ucret = taban
                .add(agirlikKg.multiply(kgUcreti))
                .add(mesafeKm.multiply(kmUcreti));

        if (tip == TeslimatTipi.HIZLI) {
            ucret = ucret.multiply(UcretTarifesi.HIZLI_CARPAN);
        }
        // Yuvarlama yalnızca en sonda yapılır
        return ucret.setScale(2, RoundingMode.HALF_UP);
    }

    /** Sınır dışı veya eksik girdileri reddeder. */
    private void dogrula(BigDecimal agirlikKg, BigDecimal mesafeKm, TeslimatTipi tip) {
        if (agirlikKg == null || agirlikKg.signum() <= 0) {
            throw new GecersizGonderiBilgisiException("Ağırlık 0 kg'dan büyük olmalıdır.");
        }
        if (agirlikKg.compareTo(UcretTarifesi.EN_YUKSEK_AGIRLIK_KG) > 0) {
            throw new GecersizGonderiBilgisiException("Ağırlık 30 kg'ı aşamaz.");
        }
        if (mesafeKm == null || mesafeKm.signum() <= 0) {
            throw new GecersizGonderiBilgisiException("Mesafe 0 km'den büyük olmalıdır.");
        }
        if (tip == null) {
            throw new GecersizGonderiBilgisiException("Teslimat tipi seçilmelidir.");
        }
    }
}
