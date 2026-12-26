package com.kargotakip.dto;

import com.kargotakip.model.TeslimatTipi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Yeni gönderi isteği. Burada yalnızca biçim kontrol edilir;
 * ağırlık ve mesafe sınırları UcretHesaplamaService içindedir.
 */
public record GonderiOlusturmaIstegi(
        @NotNull(message = "Ağırlık zorunludur.")
        @Digits(integer = 6, fraction = 2, message = "Ağırlık en çok 2 ondalık basamak içerebilir.")
        BigDecimal agirlikKg,

        @NotNull(message = "Mesafe zorunludur.")
        @Digits(integer = 6, fraction = 2, message = "Mesafe en çok 6 tam, 2 ondalık basamak olabilir.")
        BigDecimal mesafeKm,

        @NotNull(message = "Teslimat tipi zorunludur.")
        TeslimatTipi teslimatTipi) {
}
