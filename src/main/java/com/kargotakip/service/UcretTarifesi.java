package com.kargotakip.service;

import java.math.BigDecimal;

/** Bütün ücret değerleri ve sınırlar. Tarife değişirse yalnızca bu dosya düzenlenir. */
public final class UcretTarifesi {

    public static final BigDecimal EN_YUKSEK_AGIRLIK_KG = new BigDecimal("30");
    public static final BigDecimal STANDART_UST_SINIR_KG = new BigDecimal("10");

    public static final BigDecimal STANDART_TABAN = new BigDecimal("50");
    public static final BigDecimal STANDART_KG_UCRETI = new BigDecimal("5");
    public static final BigDecimal STANDART_KM_UCRETI = new BigDecimal("0.10");

    public static final BigDecimal AGIR_TABAN = new BigDecimal("100");
    public static final BigDecimal AGIR_KG_UCRETI = new BigDecimal("8");
    public static final BigDecimal AGIR_KM_UCRETI = new BigDecimal("0.15");

    /** Hızlı teslimat: %25 ek ücret. */
    public static final BigDecimal HIZLI_CARPAN = new BigDecimal("1.25");

    private UcretTarifesi() {
    }
}
