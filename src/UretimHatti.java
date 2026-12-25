import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class UretimHatti {
    private String ad;
    private ArrayList<Istasyon> istasyonlar;
    private ArrayList<Hammadde> hammaddeler;
    private Finans finans;
    private int toplamUretim;

    public class Istasyon {
        private String ad;
        private int uretilenAdet;
        private double harcananHammaddeTon;
        private double enerjiGideri;

        public Istasyon(String ad) {
            this.ad = ad;
            this.uretilenAdet = 0;
            this.harcananHammaddeTon = 0;
            this.enerjiGideri = 0;
        }

        public String getAd() {
            return ad;
        }

        public int getUretilenAdet() {
            return uretilenAdet;
        }

        public double gerekenHammaddeTon(Urun urun, int adet) {
            return adet * urun.getGerekenHammaddeGram() / 1000000.0;
        }

        public void uret(Urun urun, int adet) throws YetersizHammaddeException, YetersizBakiyeException {
            Hammadde hammadde = Hammadde.idIleBul(hammaddeler, urun.getHammaddeId());
            if (hammadde == null) {
                System.out.println("Bu ürünün hammaddesi bulunamadı.");
                return;
            }
            double gerekenTon = gerekenHammaddeTon(urun, adet);
            double enerjiTutari = adet * urun.getEnerjiMaliyeti();

            if (finans.getBakiye() < enerjiTutari) {
                throw new YetersizBakiyeException("Enerji gideri için bakiye yetersiz! Mevcut: "
                        + finans.getBakiye() + " TL, Gereken: " + enerjiTutari + " TL");
            }
            hammadde.hammaddeDus(gerekenTon);
            finans.bakiyedenDus(enerjiTutari);
            finans.giderEkle("enerji", enerjiTutari);
            urun.stogaEkle(adet);

            uretilenAdet += adet;
            harcananHammaddeTon += gerekenTon;
            enerjiGideri += enerjiTutari;
            toplamUretim += adet;
            System.out.println("[" + UretimHatti.this.ad + " / " + ad + "] " + adet + " adet "
                    + urun.getAd() + " üretildi. Harcanan " + hammadde.getAd() + ": "
                    + String.format("%.2f", gerekenTon) + " t | Enerji: " + enerjiTutari + " TL");
        }

        public String ozet() {
            return ad + " | Üretilen: " + uretilenAdet + " adet | Harcanan hammadde: "
                    + String.format("%.2f", harcananHammaddeTon) + " t | Enerji gideri: " + enerjiGideri + " TL";
        }
    }

    public UretimHatti(String ad, ArrayList<Hammadde> hammaddeler, Finans finans) {
        this.ad = ad;
        this.hammaddeler = hammaddeler;
        this.finans = finans;
        this.istasyonlar = new ArrayList<Istasyon>();
        this.toplamUretim = 0;
    }

    public String getAd() {
        return ad;
    }

    public int getToplamUretim() {
        return toplamUretim;
    }

    public int istasyonSayisi() {
        return istasyonlar.size();
    }

    public void istasyonEkle(String istasyonAdi) {
        istasyonlar.add(new Istasyon(istasyonAdi));
    }

    public void istasyonEkle(String istasyonAdi, int adet) {
        for (int i = 1; i <= adet; i++) {
            istasyonEkle(istasyonAdi + i);
        }
    }

    public void uretimYap(int istasyonNo, Urun urun, int adet)
            throws YetersizHammaddeException, YetersizBakiyeException {
        if (istasyonNo < 1 || istasyonNo > istasyonlar.size()) {
            System.out.println("Geçersiz istasyon numarası.");
            return;
        }
        if (adet <= 0) {
            System.out.println("Üretim adedi 0'dan büyük olmalı.");
            return;
        }
        istasyonlar.get(istasyonNo - 1).uret(urun, adet);
    }

    public void uretimYap(Urun urun, int adet)
            throws YetersizHammaddeException, YetersizBakiyeException {
        if (istasyonlar.isEmpty()) {
            System.out.println("Hatta hiç istasyon yok.");
            return;
        }
        int enAz = 0;
        for (int i = 1; i < istasyonlar.size(); i++) {
            if (istasyonlar.get(i).getUretilenAdet() < istasyonlar.get(enAz).getUretilenAdet()) {
                enAz = i;
            }
        }
        uretimYap(enAz + 1, urun, adet);
    }

    public void istasyonlariListele() {
        for (int i = 0; i < istasyonlar.size(); i++) {
            System.out.println((i + 1) + ") " + istasyonlar.get(i).getAd());
        }
    }

    public void raporYazdir() {
        System.out.println("\n--- " + ad + " Üretim Raporu --- Toplam: " + toplamUretim + " adet");
        for (Istasyon ist : istasyonlar) {
            System.out.println("   " + ist.ozet());
        }
    }

    public void raporYazdir(int istasyonNo) {
        if (istasyonNo < 1 || istasyonNo > istasyonlar.size()) {
            System.out.println("Geçersiz istasyon numarası.");
            return;
        }
        System.out.println(istasyonlar.get(istasyonNo - 1).ozet());
    }

    private static int tamSayiAl(Scanner oku, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return oku.nextInt();
            } catch (InputMismatchException e) {
                oku.nextLine();
                System.out.println("Geçerli bir sayı giriniz.");
            }
        }
    }

    public static void uretimMenusu(Scanner oku, UretimHatti hat, ArrayList<Urun> urunler, Finans finans) {
        int secim;
        do {
            System.out.println("\n--- Üretim İmalat (Bakiye: " + finans.getBakiye() + " TL) ---");
            System.out.println("1) Üretim Yap");
            System.out.println("2) Üretim Raporu");
            System.out.println("3) Geri Git");
            secim = tamSayiAl(oku, "Seçiminiz: ");

            switch (secim) {
                case 1:
                    for (Urun u : urunler) {
                        u.bilgiGoster();
                    }
                    int uNo = tamSayiAl(oku, "Üretilecek ürün no: ");
                    if (uNo < 1 || uNo > urunler.size()) {
                        System.out.println("Geçersiz ürün no.");
                        break;
                    }
                    int adet = tamSayiAl(oku, "Üretim adedi: ");
                    hat.istasyonlariListele();
                    int iNo = tamSayiAl(oku, "İstasyon no (0 = otomatik): ");
                    try {
                        if (iNo == 0) {
                            hat.uretimYap(urunler.get(uNo - 1), adet);
                        } else {
                            hat.uretimYap(iNo, urunler.get(uNo - 1), adet);
                        }
                    } catch (YetersizHammaddeException e) {
                        System.out.println("Hata: " + e.getMessage());
                    } catch (YetersizBakiyeException e) {
                        System.out.println("Hata: " + e.getMessage());
                    }
                    break;
                case 2:
                    hat.raporYazdir();
                    break;
                case 3:
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (secim != 3);
    }
}
