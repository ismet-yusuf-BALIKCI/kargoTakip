package com.kargotakip.service;

import com.kargotakip.exception.GecersizDurumGecisiException;
import com.kargotakip.model.Gonderi;
import com.kargotakip.model.GonderiDurumu;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Gönderi durum geçiş kurallarını tek yerde tutar. */
@Service
public class GonderiDurumService {

    /** Geçersiz geçişte hata fırlatır ve gönderiyi değiştirmez. */
    public void durumDegistir(Gonderi gonderi, GonderiDurumu yeni) {
        GonderiDurumu mevcut = gonderi.getDurum();
        if (yeni == null || !izinVerilenler(mevcut).contains(yeni)) {
            throw new GecersizDurumGecisiException(mevcut, yeni);
        }
        gonderi.setDurum(yeni);
    }

    /** Bir durumdan hangi durumlara geçilebileceğini döndürür. */
    private Set<GonderiDurumu> izinVerilenler(GonderiDurumu mevcut) {
        return switch (mevcut) {
            case HAZIRLANIYOR -> Set.of(GonderiDurumu.KARGODA, GonderiDurumu.IPTAL);
            case KARGODA -> Set.of(GonderiDurumu.TESLIM_EDILDI);
            case TESLIM_EDILDI, IPTAL -> Set.of();
        };
    }
}
