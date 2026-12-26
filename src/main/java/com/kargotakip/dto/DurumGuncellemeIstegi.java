package com.kargotakip.dto;

import com.kargotakip.model.GonderiDurumu;
import jakarta.validation.constraints.NotNull;

/** Durum değiştirme isteği. */
public record DurumGuncellemeIstegi(
        @NotNull(message = "Durum zorunludur.")
        GonderiDurumu durum) {
}
