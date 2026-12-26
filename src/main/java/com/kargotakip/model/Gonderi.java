package com.kargotakip.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** Veritabanında saklanan gönderi kaydı. İş kuralı içermez. */
@Entity
public class Gonderi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String takipKodu;

    @Column(nullable = false)
    private BigDecimal agirlikKg;

    @Column(nullable = false)
    private BigDecimal mesafeKm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeslimatTipi teslimatTipi;

    @Column(nullable = false)
    private BigDecimal ucret;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GonderiDurumu durum;

    /** JPA'nın nesne oluşturabilmesi için gereken boş kurucu. */
    protected Gonderi() {
    }

    /** Yeni gönderi oluşturur; başlangıç durumu her zaman HAZIRLANIYOR'dur. */
    public Gonderi(String takipKodu, BigDecimal agirlikKg, BigDecimal mesafeKm,
                   TeslimatTipi teslimatTipi, BigDecimal ucret) {
        this.takipKodu = takipKodu;
        this.agirlikKg = agirlikKg;
        this.mesafeKm = mesafeKm;
        this.teslimatTipi = teslimatTipi;
        this.ucret = ucret;
        this.durum = GonderiDurumu.HAZIRLANIYOR;
    }

    public Long getId() { return id; }

    public String getTakipKodu() { return takipKodu; }

    public BigDecimal getAgirlikKg() { return agirlikKg; }

    public BigDecimal getMesafeKm() { return mesafeKm; }

    public TeslimatTipi getTeslimatTipi() { return teslimatTipi; }

    public BigDecimal getUcret() { return ucret; }

    public GonderiDurumu getDurum() { return durum; }

    /** Durumu yazar. Kural kontrolü için yalnızca GonderiDurumService üzerinden çağrılmalıdır. */
    public void setDurum(GonderiDurumu durum) {
        this.durum = durum;
    }
}
