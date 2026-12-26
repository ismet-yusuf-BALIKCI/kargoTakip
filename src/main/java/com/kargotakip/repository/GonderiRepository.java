package com.kargotakip.repository;

import com.kargotakip.model.Gonderi;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Gönderi tablosuna erişim. Metotların kodunu Spring Data üretir. */
public interface GonderiRepository extends JpaRepository<Gonderi, Long> {

    /** Takip koduna ait gönderiyi arar. */
    Optional<Gonderi> findByTakipKodu(String takipKodu);

    /** Takip kodunun daha önce kullanılıp kullanılmadığını söyler. */
    boolean existsByTakipKodu(String takipKodu);
}
