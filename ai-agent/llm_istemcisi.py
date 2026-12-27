"""Gemini API'ye istek gönderen küçük istemci (yalnızca standart kütüphane)."""
import json
import time
import urllib.error
import urllib.request

ADRES = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
VARSAYILAN_MODEL = "gemini-3.8-flash"
GECICI_HATALAR = {429, 500, 502, 503, 504}
DENEME_SAYISI = 3
ZAMAN_ASIMI = 180  # saniye; ücretsiz katmanda yanıt gecikebiliyor


class LLMHatasi(Exception):
    """LLM'den kullanılabilir bir yanıt alınamadığında fırlatılır."""


def sor(istem, anahtar, model=VARSAYILAN_MODEL, ac=urllib.request.urlopen, bekle=time.sleep):
    """İstemi gönderir ve yanıt metnini döndürür; geçici hatalarda yeniden dener."""
    if not anahtar:
        raise LLMHatasi("GEMINI_API_KEY tanımlı değil.")
    istek = urllib.request.Request(
        ADRES.format(model=model),
        data=json.dumps({
            "contents": [{"parts": [{"text": istem}]}],
            # "low": daha az düşünme süresi, daha hızlı yanıt
            "generationConfig": {"thinkingConfig": {"thinkingLevel": "low"}},
        }).encode("utf-8"),
        headers={"Content-Type": "application/json", "x-goog-api-key": anahtar},
        method="POST",
    )
    for deneme in range(1, DENEME_SAYISI + 1):
        try:
            with ac(istek, timeout=ZAMAN_ASIMI) as yanit:
                return _metni_al(json.load(yanit))
        except urllib.error.HTTPError as hata:
            sorun = f"HTTP {hata.code}"
            if hata.code not in GECICI_HATALAR:
                break
        except (urllib.error.URLError, TimeoutError, ConnectionError) as hata:
            sorun = f"Bağlantı hatası: {getattr(hata, 'reason', hata)}"
        except json.JSONDecodeError:
            sorun = "Yanıt JSON değil."
        if deneme < DENEME_SAYISI:
            bekle(deneme * 10)
    raise LLMHatasi(f"Gemini API çağrısı başarısız ({sorun}).")


def _metni_al(veri):
    """Yanıt JSON'undan metni çıkarır; boş yanıt da hata sayılır."""
    try:
        parcalar = veri["candidates"][0]["content"]["parts"]
        metin = "".join(p.get("text", "") for p in parcalar if not p.get("thought"))
    except (KeyError, IndexError, TypeError):
        raise LLMHatasi("Gemini yanıtında metin yok.")
    if not metin.strip():
        raise LLMHatasi("Gemini boş yanıt döndürdü.")
    return metin.strip()
