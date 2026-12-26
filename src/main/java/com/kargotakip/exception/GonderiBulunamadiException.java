package com.kargotakip.exception;

/** Takip koduna ait gönderi yoksa fırlatılır. */
public class GonderiBulunamadiException extends RuntimeException {

    public GonderiBulunamadiException(String takipKodu) {
        super("Gönderi bulunamadı: " + takipKodu);
    }
}
