"""Agent testleri. Gerçek API çağrısı yapılmaz; LLM taklit edilir."""
import io
import json
import urllib.error

import pytest

from agent import calistir
from gereksinim_analizi import eksik_gereksinimler, gereksinimleri_oku, kapsama_tablosu
from llm_istemcisi import LLMHatasi, sor
from log_analizi import gizle, raporlari_oku

BASARILI = '<testsuite><testcase classname="A" name="gecer"/></testsuite>'
BASARISIZ = ('<testsuite><testcase classname="A" name="kalir">'
             '<failure message="expected 5 but was 6">iz</failure></testcase></testsuite>')


def proje_kur(kok, rapor=BASARILI):
    """Geçici klasörde küçük bir proje oluşturur."""
    (kok / "docs").mkdir()
    (kok / "docs" / "gereksinimler.md").write_text(
        "| Kimlik | Kural |\n|---|---|\n| GR-01 | Bir |\n| GR-02 | İki |\n", encoding="utf-8")
    (kok / "src" / "test").mkdir(parents=True)
    (kok / "src" / "test" / "ATest.java").write_text('@DisplayName("GR-01 test")', encoding="utf-8")
    if rapor:
        (kok / "target" / "surefire-reports").mkdir(parents=True)
        (kok / "target" / "surefire-reports" / "TEST-A.xml").write_text(rapor, encoding="utf-8")


def test_eksik_gereksinim_bulunur(tmp_path):
    proje_kur(tmp_path)
    reqs = gereksinimleri_oku(tmp_path / "docs" / "gereksinimler.md")
    tablo = kapsama_tablosu(reqs, {"A.java": '@DisplayName("GR-01 x")'})
    assert eksik_gereksinimler(tablo) == ["GR-02"]


def test_egik_cizgili_kimlikler_ayri_sayilir():
    tablo = kapsama_tablosu({"GR-01": "a", "GR-02": "b"}, {"A.java": '@DisplayName("GR-01/GR-02 x")'})
    assert eksik_gereksinimler(tablo) == []


def test_hata_raporu_okunur(tmp_path):
    proje_kur(tmp_path, BASARISIZ)
    sonuc = raporlari_oku([tmp_path / "target" / "surefire-reports"])
    assert sonuc["test"] == 1
    assert sonuc["hatalar"][0]["mesaj"] == "expected 5 but was 6"


def test_anahtar_maskelenir():
    assert gizle("key=AIza" + "x" * 35) == "key=***"


def test_basarili_analiz_sifir_dondurur(tmp_path):
    proje_kur(tmp_path)
    rapor, kod = calistir(tmp_path, lambda istem: "öneri")
    assert kod == 0
    assert "Testi olmayan gereksinimler: GR-02" in rapor


def test_hata_varsa_kok_neden_istenir(tmp_path):
    proje_kur(tmp_path, BASARISIZ)
    istemler = []
    rapor, kod = calistir(tmp_path, lambda istem: istemler.append(istem) or "neden")
    assert kod == 0
    assert len(istemler) == 2
    assert "expected 5 but was 6" in istemler[1]
    assert "## 4. Hata analizi" in rapor


def test_llm_hatasi_basarili_sayilmaz(tmp_path):
    proje_kur(tmp_path, BASARISIZ)

    def bozuk(istem):
        raise LLMHatasi("kota doldu")

    rapor, kod = calistir(tmp_path, bozuk)
    assert kod == 2
    assert "ANALİZ YAPILAMADI" in rapor
    assert "expected 5 but was 6" in rapor


def test_rapor_yoksa_basarisiz(tmp_path):
    proje_kur(tmp_path, rapor=None)
    rapor, kod = calistir(tmp_path, lambda istem: "öneri")
    assert kod == 1
    assert "Test raporu bulunamadı" in rapor


def test_anahtar_yoksa_hata():
    with pytest.raises(LLMHatasi):
        sor("x", "")


def test_yanit_metni_alinir():
    govde = {"candidates": [{"content": {"parts": [{"text": "merhaba"}]}}]}
    assert sor("x", "k", ac=lambda i, timeout: io.BytesIO(json.dumps(govde).encode())) == "merhaba"


@pytest.mark.parametrize("kod, beklenen_deneme", [(503, 3), (429, 3), (400, 1), (403, 1)])
def test_yalnizca_gecici_hatalar_yeniden_denenir(kod, beklenen_deneme):
    denemeler = []

    def ac(istek, timeout):
        denemeler.append(1)
        raise urllib.error.HTTPError(istek.full_url, kod, "hata", None, None)

    with pytest.raises(LLMHatasi, match=f"HTTP {kod}"):
        sor("x", "k", ac=ac, bekle=lambda s: None)
    assert len(denemeler) == beklenen_deneme
