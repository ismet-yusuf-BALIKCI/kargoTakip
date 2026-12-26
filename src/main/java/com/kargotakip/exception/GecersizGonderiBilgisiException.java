package com.kargotakip.exception;

/** Ağırlık, mesafe veya teslimat tipi geçersiz olduğunda fırlatılır. */
public class GecersizGonderiBilgisiException extends RuntimeException {

    public GecersizGonderiBilgisiException(String mesaj) {
        super(mesaj);
    }
}
