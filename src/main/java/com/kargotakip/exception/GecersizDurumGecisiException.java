package com.kargotakip.exception;

import com.kargotakip.model.GonderiDurumu;

/** İzin verilmeyen bir durum değişikliği istendiğinde fırlatılır. */
public class GecersizDurumGecisiException extends RuntimeException {

    public GecersizDurumGecisiException(GonderiDurumu mevcut, GonderiDurumu yeni) {
        super("Geçersiz durum geçişi: " + mevcut + " -> " + yeni);
    }
}
