package com.eczane.varlik;

// تعداد يحدد نوع حركة المخزون: إدخال أو إخراج
public enum HareketTuru {
    GIRIS("Stok Girişi"),
    CIKIS("Stok Çıkışı");

    private final String etiket;

    HareketTuru(String etiket) {
        this.etiket = etiket;
    }

    // إرجاع التسمية التركية المناسبة للعرض في الواجهة
    public String getEtiket() {
        return etiket;
    }
}
