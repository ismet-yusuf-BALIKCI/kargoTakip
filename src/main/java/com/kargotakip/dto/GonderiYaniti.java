package com.kargotakip.dto;

import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import com.kargotakip.model.TeslimatTipi;
import java.math.BigDecimal;

/** İstemciye döndürülen gönderi bilgisi; veritabanı kimliği dışarı verilmez. */
public record GonderiYaniti(
        String takipKodu,
        BigDecimal agirlikKg,
        BigDecimal mesafeKm,
        TeslimatTipi teslimatTipi,
        BigDecimal ucret,
        GonderiDurumu durum) {

    /** Entity nesnesinden yanıt nesnesi üretir. */
    public static GonderiYaniti from(Gonderi g) {
        return new GonderiYaniti(g.getTakipKodu(), g.getAgirlikKg(), g.getMesafeKm(),
                g.getTeslimatTipi(), g.getUcret(), g.getDurum());
    }
}
