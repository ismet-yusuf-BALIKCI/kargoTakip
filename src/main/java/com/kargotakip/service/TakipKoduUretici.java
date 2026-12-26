package com.kargotakip.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/** KT-XXXXXXXX biçiminde rastgele takip kodu üretir. */
@Component
public class TakipKoduUretici {

    /** Karışabilen karakterler (0, O, 1, I) bilerek çıkarıldı. */
    private static final String KARAKTERLER = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int UZUNLUK = 8;

    private final SecureRandom rastgele = new SecureRandom();

    /** Yeni bir kod döndürür; benzersizlik kontrolünü GonderiService yapar. */
    public String uret() {
        StringBuilder kod = new StringBuilder("KT-");
        for (int i = 0; i < UZUNLUK; i++) {
            kod.append(KARAKTERLER.charAt(rastgele.nextInt(KARAKTERLER.length())));
        }
        return kod.toString();
    }
}
