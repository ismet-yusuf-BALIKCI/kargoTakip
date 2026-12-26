package com.kargotakip.model;

/** Bir gönderinin alabileceği durumlar. Geçiş kuralları GonderiDurumService içindedir. */
public enum GonderiDurumu {
    HAZIRLANIYOR,
    KARGODA,
    TESLIM_EDILDI,
    IPTAL
}
