import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * FINANS SINIFI: fabrikanın gelir, gider ve bakiyesini yönetir.
 * Yardımcı sınıflar iç içe (nested) olarak tanımlanmıştır.
 */
public class Finans {
    public void bakiyedenDus(double enerjiTutari) {
    }

    public void karZararHesaplaVeGoster(ArrayList<Personel> personeller) {
    }

    // ================= ARAYÜZ (interface) =================

    public interface Raporlanabilir {
        public void zararGoster(YearMonth ay);
        public void kazancGoster(YearMonth ay);
        public void netGoster(YearMonth ay);
    }

    /** Gider türleri. */
    public enum GiderTuru {
        MAAS("Personel maaşları"),
        LOJISTIK("Lojistik ücreti"),
        ENERJI("Enerji masrafı"),
        BAKIM("Bakım ücreti"),
        HAMMADDE("Hammadde alımı");

        private final String ad;

        private GiderTuru(String ad) {
            this.ad = ad;
        }

        public String getAd() {
            return ad;
        }
    }

    // ================= ÖZEL HATALAR (Exception) =================

    public static class GecersizTutarException extends Exception {
        public GecersizTutarException(double tutar) {
            super("Geçersiz tutar: " + tutar + " (sıfırdan büyük olmalı)");
        }
    }

    public static class YetersizBakiyeException extends Exception {
        public YetersizBakiyeException(double bakiye, double tutar) {
            super("Yetersiz bakiye! Mevcut: " + para(bakiye) + ", gereken: " + para(tutar));
        }
    }

    // ================= SOYUT SINIF ve KALITIM =================

    /** Tüm para hareketlerinin ortak özellikleri. */
    public abstract static class Islem {
        private final double tutar;
        private final LocalDate tarih;

        protected Islem(double tutar, LocalDate tarih) {
            this.tutar = tutar;
            this.tarih = tarih;
        }

        public double getTutar() {
            return tutar;
        }

        public boolean aydaMi(YearMonth ay) {
            return YearMonth.from(tarih).equals(ay);
        }

        /** Gelir artı, gider eksi değer döndürür (çok biçimlilik). */
        public abstract double bakiyeEtkisi();
    }

    /** 1. kalıtım */
    public static class Gelir extends Islem {
        public Gelir(double tutar, LocalDate tarih) {
            super(tutar, tarih);
        }

        @Override
        public double bakiyeEtkisi() {
            return getTutar();
        }
    }

    /** 2. kalıtım */
    public static class Gider extends Islem {
        private final GiderTuru tur;

        public Gider(GiderTuru tur, double tutar, LocalDate tarih) {
            super(tutar, tarih);
            this.tur = tur;
        }

        public GiderTuru getTur() {
            return tur;
        }

        @Override
        public double bakiyeEtkisi() {
            return -getTutar();
        }
    }

    // ================= ALANLAR ve YAPILANDIRICILAR =================

    private double bakiye;
    private final List<Islem> islemler;

    public Finans() {
        this(0);
    }

    public Finans(double baslangicBakiyesi) {
        this.bakiye = baslangicBakiyesi;
        this.islemler = new ArrayList<>();
    }

    public double getBakiye() {
        return bakiye;
    }

    // ================= KAYIT (overloading) =================

    /** Toplam tutarı bilinen gider. */
    public void giderEkle(GiderTuru tur, double tutar)
            throws GecersizTutarException, YetersizBakiyeException {
        giderEkle(tur, tutar, LocalDate.now());
    }

    /** Miktar ve birim fiyatla gider (ör. 50 m hammadde). */
    public void giderEkle(GiderTuru tur, double miktar, double birimFiyat)
            throws GecersizTutarException, YetersizBakiyeException {
        tutarKontrol(miktar);
        tutarKontrol(birimFiyat);
        giderEkle(tur, miktar * birimFiyat);
    }

    /** Tarihi belirtilen gider. */
    public void giderEkle(GiderTuru tur, double tutar, LocalDate tarih)
            throws GecersizTutarException, YetersizBakiyeException {
        tutarKontrol(tutar);
        if (tutar > bakiye) {
            throw new YetersizBakiyeException(bakiye, tutar);
        }
        kaydet(new Gider(tur, tutar, tarih));
    }

    /** Toplam tutarı bilinen satış. */
    public void satisEkle(double tutar) throws GecersizTutarException {
        tutarKontrol(tutar);
        kaydet(new Gelir(tutar, LocalDate.now()));
    }

    /** Adet ve birim fiyatla satış. */
    public void satisEkle(int adet, double birimFiyat) throws GecersizTutarException {
        tutarKontrol(adet);
        tutarKontrol(birimFiyat);
        satisEkle(adet * birimFiyat);
    }

    private void tutarKontrol(double tutar) throws GecersizTutarException {
        if (tutar <= 0) {
            throw new GecersizTutarException(tutar);
        }
    }

    private void kaydet(Islem islem) {
        islemler.add(islem);
        bakiye += islem.bakiyeEtkisi();
    }

    // ================= HESAPLAMA =================

    public double turToplami(GiderTuru tur, YearMonth ay) {
        double toplam = 0;
        for (Islem islem : islemler) {
            if (islem instanceof Gider && ((Gider) islem).getTur() == tur && islem.aydaMi(ay)) {
                toplam += islem.getTutar();
            }
        }
        return toplam;
    }

    public double toplamGider(YearMonth ay) {
        double toplam = 0;
        for (GiderTuru tur : GiderTuru.values()) {
            toplam += turToplami(tur, ay);
        }
        return toplam;
    }

    public double toplamGelir(YearMonth ay) {
        double toplam = 0;
        for (Islem islem : islemler) {
            if (islem instanceof Gelir && islem.aydaMi(ay)) {
                toplam += islem.getTutar();
            }
        }
        return toplam;
    }

    /** Bu ayın net kârı. */
    public double netKar() {
        return netKar(YearMonth.now());
    }

    /** İstenen ayın net kârı. */
    public double netKar(YearMonth ay) {
        return toplamGelir(ay) - toplamGider(ay);
    }

    // ================= ARAYÜZ (EKRAN) =================

    public void menuGoster(Scanner girdi) {
        new Ekran().menu(girdi);
    }

    private static String para(double tutar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%,.2f TL", tutar);
    }

    /** İç içe sınıf: rapor ekranı. Arayüzü uygular. */
    public class Ekran implements Raporlanabilir {

        public Ekran() {
        }

        private void satirYaz(String baslik, double tutar) {
            System.out.printf("  %-22s %18s%n", baslik, para(tutar));
        }

        @Override
        public void zararGoster(YearMonth ay) {
            System.out.println("\n--- ZARAR (GİDERLER) ---");
            for (GiderTuru tur : GiderTuru.values()) {
                satirYaz(tur.getAd(), turToplami(tur, ay));
            }
            satirYaz("TOPLAM ZARAR", toplamGider(ay));
        }

        @Override
        public void kazancGoster(YearMonth ay) {
            System.out.println("\n--- KAZANILAN ---");
            satirYaz("TOPLAM SATIŞ", toplamGelir(ay));
        }

        @Override
        public void netGoster(YearMonth ay) {
            double net = netKar(ay);
            System.out.println("\n--- NET DURUM ---");
            satirYaz(net >= 0 ? "NET KÂR" : "NET ZARAR", Math.abs(net));
            satirYaz("Kasadaki bakiye", bakiye);
        }

        public void menu(Scanner girdi) {
            while (true) {
                YearMonth ay = YearMonth.now();
                System.out.println("\n===== FİNANS KONTROL (" + ay + ") =====");
                System.out.println("1) Zararı göster");
                System.out.println("2) Kazanılanı göster");
                System.out.println("3) Net kalanı göster");
                System.out.println("0) Ana menüye dön");
                System.out.print("Seçiminiz: ");

                switch (girdi.nextLine().trim()) {
                    case "1": zararGoster(ay); break;
                    case "2": kazancGoster(ay); break;
                    case "3": netGoster(ay); break;
                    case "0": return;
                    default: System.out.println("Geçersiz seçim, tekrar deneyin.");
                }
            }
        }
    }

    /** Sadece deneme amaçlıdır; birleştirirken silinebilir. */
    public static void main(String[] args) {
        Finans finans = new Finans(200000);
        try {
            finans.giderEkle(GiderTuru.MAAS, 60000);
            finans.giderEkle(GiderTuru.HAMMADDE, 500, 50);   // 500 m x 50 TL
            finans.giderEkle(GiderTuru.ENERJI, 3500);
            finans.satisEkle(100, 1300.0);                   // 100 adet x 1300 TL
            finans.giderEkle(GiderTuru.BAKIM, 999999);       // hata örneği
        } catch (GecersizTutarException | YetersizBakiyeException hata) {
            System.out.println("HATA: " + hata.getMessage());
        }
        Scanner girdi = new Scanner(System.in);
        finans.menuGoster(girdi);
        girdi.close();
    }
}
