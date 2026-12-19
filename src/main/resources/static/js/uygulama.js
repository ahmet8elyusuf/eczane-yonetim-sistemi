// متغير لحفظ نموذج الحذف المراد تأكيده حالياً
var aktifSilmeFormu = null;

// دالة لعرض نافذة التأكيد قبل حذف دواء من النظام
function silmeOnayiGoster(eleman, ilacAdi) {
    aktifSilmeFormu = eleman.tagName === 'FORM' ? eleman : eleman.closest('form');
    var mesajAlani = document.getElementById('silmeOnayMesaji');
    var kutu = document.getElementById('silmeOnayKutusu');

    if (mesajAlani && kutu) {
        mesajAlani.textContent = '"' + ilacAdi + '" adlı ilacı silmek istediğinize emin misiniz?';
        kutu.classList.add('acik');
        return false;
    }
    return confirm('"' + ilacAdi + '" adlı ilacı silmek istediğinize emin misiniz?');
}

// دالة لتنفيذ الحذف بعد موافقة المستخدم
function silmeyiOnayla() {
    var kutu = document.getElementById('silmeOnayKutusu');
    if (kutu) {
        kutu.classList.remove('acik');
    }
    if (aktifSilmeFormu) {
        var gonderilecekForm = aktifSilmeFormu;
        aktifSilmeFormu = null;
        gonderilecekForm.submit();
    }
}

// دالة لإلغاء عملية الحذف وإغلاق نافذة التأكيد
function silmeyiIptalEt() {
    aktifSilmeFormu = null;
    var kutu = document.getElementById('silmeOnayKutusu');
    if (kutu) {
        kutu.classList.remove('acik');
    }
}
