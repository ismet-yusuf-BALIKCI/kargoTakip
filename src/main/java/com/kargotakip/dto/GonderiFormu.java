package com.kargotakip.dto;

import com.kargotakip.model.TeslimatTipi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Web formundaki alanlar. Thymeleaf alanları okuyup yazabilsin diye getter ve setter içerir. */
public class GonderiFormu {

    @NotNull(message = "Ağırlık zorunludur.")
    @Digits(integer = 6, fraction = 2, message = "Ağırlık en çok 2 ondalık basamak içerebilir.")
    private BigDecimal agirlikKg;

    @NotNull(message = "Mesafe zorunludur.")
    @Digits(integer = 6, fraction = 2, message = "Mesafe en çok 6 tam, 2 ondalık basamak olabilir.")
    private BigDecimal mesafeKm;

    @NotNull(message = "Teslimat tipi zorunludur.")
    private TeslimatTipi teslimatTipi = TeslimatTipi.STANDART;

    public BigDecimal getAgirlikKg() { return agirlikKg; }

    public void setAgirlikKg(BigDecimal agirlikKg) { this.agirlikKg = agirlikKg; }

    public BigDecimal getMesafeKm() { return mesafeKm; }

    public void setMesafeKm(BigDecimal mesafeKm) { this.mesafeKm = mesafeKm; }

    public TeslimatTipi getTeslimatTipi() { return teslimatTipi; }

    public void setTeslimatTipi(TeslimatTipi teslimatTipi) { this.teslimatTipi = teslimatTipi; }
}
