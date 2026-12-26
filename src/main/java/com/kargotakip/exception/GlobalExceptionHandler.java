package com.kargotakip.exception;

import com.kargotakip.controller.GonderiApiController;
import com.kargotakip.dto.HataYaniti;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** REST API hatalarını uygun HTTP koduna ve anlaşılır mesaja çevirir. */
@RestControllerAdvice(assignableTypes = GonderiApiController.class)
public class GlobalExceptionHandler {

    /** 400: ağırlık, mesafe veya teslimat tipi kurala uymuyor. */
    @ExceptionHandler(GecersizGonderiBilgisiException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HataYaniti gecersizBilgi(GecersizGonderiBilgisiException e) {
        return new HataYaniti(e.getMessage());
    }

    /** 400: eksik veya biçimi yanlış alan. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HataYaniti dogrulamaHatasi(MethodArgumentNotValidException e) {
        return new HataYaniti(e.getBindingResult().getFieldErrors().get(0).getDefaultMessage());
    }

    /** 400: JSON okunamıyor veya bilinmeyen bir seçenek gönderilmiş. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public HataYaniti okunamayanIstek(HttpMessageNotReadableException e) {
        return new HataYaniti("İstek okunamadı. Alanları kontrol edin.");
    }

    /** 404: takip kodu bulunamadı. */
    @ExceptionHandler(GonderiBulunamadiException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public HataYaniti bulunamadi(GonderiBulunamadiException e) {
        return new HataYaniti(e.getMessage());
    }

    /** 409: mevcut durumdan istenen duruma geçilemez. */
    @ExceptionHandler(GecersizDurumGecisiException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public HataYaniti gecersizGecis(GecersizDurumGecisiException e) {
        return new HataYaniti(e.getMessage());
    }
}
