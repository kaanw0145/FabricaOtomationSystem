import java.util.ArrayList;
import java.util.Locale;

public class Finans {
    private double bakiye;
    private double aylikLojistikUcreti;
    private double aylikEnerjiGideri;
    private double aylikBakimGideri;
    private double aylikHammaddeGideri;
    private double aylikMaasGideri;
    private double ekGider;
    private double toplamGelir;

    public Finans(double baslangicBakiye, double aylikLojistikUcreti) {
        this.bakiye = baslangicBakiye;
        this.aylikLojistikUcreti = aylikLojistikUcreti;
        this.aylikEnerjiGideri = 0;
        this.aylikBakimGideri = 0;
        this.aylikHammaddeGideri = 0;
        this.aylikMaasGideri = 0;
        this.ekGider = 0;
        this.toplamGelir = 0;
    }

    public void bakiyeyeEkle(double tutar) {
        if (tutar > 0) {
            this.bakiye += tutar;
            this.toplamGelir += tutar;
        }
    }

    public void bakiyedenDus(double tutar) throws YetersizBakiyeException {
        if (this.bakiye < tutar) {
            throw new YetersizBakiyeException(
                    "Yetersiz bakiye! Mevcut: " + bakiye + " TL, Gereken: " + tutar + " TL");
        }
        this.bakiye -= tutar;
    }

    public void giderEkle(double tutar) {
        if (tutar > 0) {
            this.ekGider += tutar;
        }
    }

    public void giderEkle(String giderTuru, double tutar) {
        if (tutar <= 0) {
            return;
        }
        switch (giderTuru.toLowerCase(Locale.ROOT)) {
            case "enerji":
                this.aylikEnerjiGideri += tutar;
                break;
            case "bakim":
                this.aylikBakimGideri += tutar;
                break;
            case "hammadde":
                this.aylikHammaddeGideri += tutar;
                break;
            case "lojistik":
                this.aylikLojistikUcreti += tutar;
                break;
            default:
                this.ekGider += tutar;
                break;
        }
    }

    public double personelMaaslariniHesapla(ArrayList<Personel> personeller) {
        double toplam = 0;
        for (Personel p : personeller) {
            toplam += p.getMaas();
        }
        this.aylikMaasGideri = toplam;
        return toplam;
    }

    public FinansRaporu karZararHesaplaVeGoster(ArrayList<Personel> personeller) {
        personelMaaslariniHesapla(personeller);
        double toplamZarar = getToplamGider();
        FinansRaporu rapor = new FinansRaporu(toplamZarar, toplamGelir);
        rapor.raporuYazdir();
        return rapor;
    }

    public double getBakiye() {
        return bakiye;
    }

    public double getToplamGelir() {
        return toplamGelir;
    }

    public double getToplamGider() {
        return aylikMaasGideri + aylikLojistikUcreti + aylikEnerjiGideri
                + aylikBakimGideri + aylikHammaddeGideri + ekGider;
    }

    public class FinansRaporu {
        private double toplamZarar;
        private double kazanilan;
        private double netKalan;

        public FinansRaporu(double toplamZarar, double kazanilan) {
            this.toplamZarar = toplamZarar;
            this.kazanilan = kazanilan;
            this.netKalan = kazanilan - toplamZarar;
        }

        public void raporuYazdir() {
            System.out.println("\n--- Aylık Finans Raporu ---");
            System.out.println("Maaş Gideri:     " + Finans.this.aylikMaasGideri + " TL");
            System.out.println("Lojistik Gideri: " + Finans.this.aylikLojistikUcreti + " TL");
            System.out.println("Enerji Gideri:   " + Finans.this.aylikEnerjiGideri + " TL");
            System.out.println("Bakım Gideri:    " + Finans.this.aylikBakimGideri + " TL");
            System.out.println("Hammadde Gideri: " + Finans.this.aylikHammaddeGideri + " TL");
            System.out.println("---------------------------");
            System.out.println("1) Zarar (Toplam Gider): " + toplamZarar + " TL");
            System.out.println("2) Kazanılan (Satış):    " + kazanilan + " TL");
            System.out.println("3) Net Elde Kalan:       " + netKalan + " TL");
            System.out.println("Güncel Kasa Bakiyesi:    " + Finans.this.bakiye + " TL");
        }
    }
}
