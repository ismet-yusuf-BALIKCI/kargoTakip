package com.kargotakip.controller;

import com.kargotakip.dto.DurumGuncellemeIstegi;
import com.kargotakip.dto.GonderiOlusturmaIstegi;
import com.kargotakip.dto.GonderiYaniti;
import com.kargotakip.model.Gonderi;
import com.kargotakip.service.GonderiService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gönderi REST API'si. İş kuralı içermez, işi GonderiService'e verir. */
@RestController
@RequestMapping("/api/gonderiler")
public class GonderiApiController {

    private final GonderiService service;

    public GonderiApiController(GonderiService service) {
        this.service = service;
    }

    /** Gönderi oluşturur; 201 ve yeni kaydın adresini döndürür. */
    @PostMapping
    public ResponseEntity<GonderiYaniti> olustur(@Valid @RequestBody GonderiOlusturmaIstegi istek) {
        Gonderi g = service.olustur(istek.agirlikKg(), istek.mesafeKm(), istek.teslimatTipi());
        return ResponseEntity
                .created(URI.create("/api/gonderiler/" + g.getTakipKodu()))
                .body(GonderiYaniti.from(g));
    }

    /** Takip koduyla gönderi sorgular. */
    @GetMapping("/{takipKodu}")
    public GonderiYaniti sorgula(@PathVariable String takipKodu) {
        return GonderiYaniti.from(service.bul(takipKodu));
    }

    /** Gönderinin durumunu günceller. */
    @PatchMapping("/{takipKodu}/durum")
    public GonderiYaniti durumGuncelle(@PathVariable String takipKodu,
                                       @Valid @RequestBody DurumGuncellemeIstegi istek) {
        return GonderiYaniti.from(service.durumGuncelle(takipKodu, istek.durum()));
    }
}
