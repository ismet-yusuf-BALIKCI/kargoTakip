"""Surefire ve Failsafe XML raporlarını okur."""
import re
import xml.etree.ElementTree as ET
from pathlib import Path

IZ_SINIRI = 3000
GIZLI_DESEN = re.compile(r"(AIza[0-9A-Za-z_\-]{20,}|AQ\.[0-9A-Za-z_\-]{20,}|gh[pousr]_[0-9A-Za-z]{20,})")


def gizle(metin):
    """API anahtarı ve token benzeri değerleri maskeler."""
    return GIZLI_DESEN.sub("***", metin)


def raporlari_oku(klasorler):
    """TEST-*.xml dosyalarını okur; toplam test sayısını ve hataları döndürür."""
    sonuc = {"dosya": 0, "test": 0, "hatalar": [], "okunamayan": []}
    for klasor in klasorler:
        for yol in sorted(Path(klasor).rglob("TEST-*.xml")):
            try:
                kok = ET.parse(yol).getroot()
            except ET.ParseError:
                sonuc["okunamayan"].append(yol.name)
                continue
            sonuc["dosya"] += 1
            for durum in kok.iter("testcase"):
                sonuc["test"] += 1
                for etiket in ("failure", "error"):
                    hata = durum.find(etiket)
                    if hata is None:
                        continue
                    sonuc["hatalar"].append({
                        "sinif": durum.get("classname", "?"),
                        "test": durum.get("name", "?"),
                        "mesaj": gizle(hata.get("message") or hata.get("type") or "")[:500],
                        "iz": gizle(hata.text or "")[:IZ_SINIRI],
                    })
    return sonuc
