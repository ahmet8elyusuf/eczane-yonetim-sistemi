package com.eczane.istisna;

// استثناء مخصص لقواعد العمل مثل تكرار الباركود أو نقص المخزون
public class IsKuraliIstisnasi extends RuntimeException {

    public IsKuraliIstisnasi(String mesaj) {
        super(mesaj);
    }
}
