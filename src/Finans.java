import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Finans {


    public interface Raporlanabilir {
        public void zararGoster(YearMonth ay);
        public void kazancGoster(YearMonth ay);
        public void netGoster(YearMonth ay);
    }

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

    public static class GecersizTutarException extends Exception {
        public GecersizTutarException(double tutar) {
            super("Geçersiz tutar: " + tutar + " (sıfırdan büyük olmalı)");
        }
    }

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

        public abstract double bakiyeEtkisi();
    }

    public static class Gelir extends Islem {
        public Gelir(double tutar, LocalDate tarih) {
            super(tutar, tarih);
        }

        @Override
        public double bakiyeEtkisi() {
            return getTutar();
        }
    }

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

    private double bakiye;
    private double aylikLojistikUcreti;
    private final List<Islem> islemler;

    public Finans() {
        this(0);
    }

    public Finans(double baslangicBakiyesi) {
        this(baslangicBakiyesi, 0);
    }

    public Finans(double baslangicBakiyesi, double aylikLojistikUcreti) {
        this.bakiye = baslangicBakiyesi;
        this.aylikLojistikUcreti = aylikLojistikUcreti;
        this.islemler = new ArrayList<>();
    }

    public double getBakiye() {
        return bakiye;
    }

    public void giderEkle(GiderTuru tur, double tutar)
            throws GecersizTutarException, YetersizBakiyeException {
        giderEkle(tur, tutar, LocalDate.now());
    }

    public void giderEkle(GiderTuru tur, double miktar, double birimFiyat)
            throws GecersizTutarException, YetersizBakiyeException {
        tutarKontrol(miktar);
        tutarKontrol(birimFiyat);
        giderEkle(tur, miktar * birimFiyat);
    }

    public void giderEkle(GiderTuru tur, double tutar, LocalDate tarih)
            throws GecersizTutarException, YetersizBakiyeException {
        tutarKontrol(tutar);
        if (tutar > bakiye) {
            throw new YetersizBakiyeException(
                    "Yetersiz bakiye! Mevcut: " + para(bakiye) + ", gereken: " + para(tutar));
        }
        kaydet(new Gider(tur, tutar, tarih));
    }

    public void satisEkle(double tutar) throws GecersizTutarException {
        tutarKontrol(tutar);
        kaydet(new Gelir(tutar, LocalDate.now()));
    }

    public void satisEkle(int adet, double birimFiyat) throws GecersizTutarException {
        tutarKontrol(adet);
        tutarKontrol(birimFiyat);
        satisEkle(adet * birimFiyat);
    }

    public void bakiyeyeEkle(double tutar) {
        try {
            satisEkle(tutar);
        } catch (GecersizTutarException e) {
        }
    }

    public void giderOde(GiderTuru tur, double tutar) throws YetersizBakiyeException {
        try {
            giderEkle(tur, tutar);
        } catch (GecersizTutarException e) {
        }
    }

    public double aylikGiderleriOde(List<? extends Calisan> calisanlar) throws YetersizBakiyeException {
        YearMonth ay = YearMonth.now();
        double odenen = 0;
        if (aylikLojistikUcreti > 0 && turToplami(GiderTuru.LOJISTIK, ay) == 0) {
            giderOde(GiderTuru.LOJISTIK, aylikLojistikUcreti);
            odenen += aylikLojistikUcreti;
        }
        double maasToplami = 0;
        for (Calisan c : calisanlar) {
            maasToplami += c.getMaas();
        }
        if (maasToplami > 0 && turToplami(GiderTuru.MAAS, ay) == 0) {
            giderOde(GiderTuru.MAAS, maasToplami);
            odenen += maasToplami;
        }
        return odenen;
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

    public double netKar() {
        return netKar(YearMonth.now());
    }

    public double netKar(YearMonth ay) {
        return toplamGelir(ay) - toplamGider(ay);
    }

    public void menuGoster(Scanner girdi) {
        new Ekran().menu(girdi);
    }

    public void menuGoster(Scanner girdi, List<? extends Calisan> calisanlar) {
        new Ekran(calisanlar).menu(girdi);
    }

    private static String para(double tutar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%,.2f TL", tutar);
    }

    public class Ekran implements Raporlanabilir {

        private final List<? extends Calisan> calisanlar;

        public Ekran() {
            this(new ArrayList<Calisan>());
        }

        public Ekran(List<? extends Calisan> calisanlar) {
            this.calisanlar = calisanlar;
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
                System.out.println("4) Aylık giderleri öde (maaş + lojistik)");
                System.out.println("0) Ana menüye dön");
                System.out.print("Seçiminiz: ");

                switch (girdi.next().trim()) {
                    case "1": zararGoster(ay); break;
                    case "2": kazancGoster(ay); break;
                    case "3": netGoster(ay); break;
                    case "4":
                        try {
                            double odenen = aylikGiderleriOde(calisanlar);
                            if (odenen > 0) {
                                System.out.println("Aylık giderler ödendi: " + para(odenen));
                            } else {
                                System.out.println("Bu ayın giderleri zaten ödendi.");
                            }
                        } catch (YetersizBakiyeException e) {
                            System.out.println("Hata: " + e.getMessage());
                        }
                        break;
                    case "0": return;
                    default: System.out.println("Geçersiz seçim, tekrar deneyin.");
                }
            }
        }
    }
}
