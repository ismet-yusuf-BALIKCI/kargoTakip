"""Gereksinimleri testlerle karşılaştırır. Bu kısım LLM kullanmaz."""
import re
from pathlib import Path

GEREKSINIM_SATIRI = re.compile(r"^\|\s*(GR-\d+)\s*\|\s*(.+?)\s*\|\s*$", re.MULTILINE)
TEST_ADI = re.compile(r'@DisplayName\("((?:[^"\\]|\\.)*)"\)')
KIMLIK = re.compile(r"GR-\d+")


def gereksinimleri_oku(dosya):
    """Markdown tablosundan {kimlik: kural} sözlüğü üretir."""
    metin = Path(dosya).read_text(encoding="utf-8")
    return dict(GEREKSINIM_SATIRI.findall(metin))


def testleri_oku(test_klasoru):
    """Tüm Java test dosyalarını {dosya adı: kaynak kod} olarak döndürür."""
    return {yol.name: yol.read_text(encoding="utf-8")
            for yol in sorted(Path(test_klasoru).rglob("*.java"))}


def kapsama_tablosu(gereksinimler, testler):
    """Her gereksinim için onu @DisplayName içinde anan testleri listeler."""
    tablo = {kimlik: [] for kimlik in gereksinimler}
    for dosya, kaynak in testler.items():
        for ad in TEST_ADI.findall(kaynak):
            for kimlik in KIMLIK.findall(ad):
                if kimlik in tablo:
                    tablo[kimlik].append(f"{dosya}: {ad}")
    return tablo


def eksik_gereksinimler(tablo):
    """Hiç testi olmayan gereksinim kimliklerini döndürür."""
    return [kimlik for kimlik, testler in tablo.items() if not testler]
