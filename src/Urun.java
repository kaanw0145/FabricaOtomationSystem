import java.util.ArrayList;
import java.util.Scanner;

public class Urun extends Stok {
    private double gerekenHammaddeMetre;
    private double enerjiMaliyeti;
    private int hammaddeId;

    public Urun(int id, String ad, int adet, double satisFiyati,
                double gerekenHammaddeMetre, double enerjiMaliyeti, int hammaddeId) {
        super(id, ad, adet, satisFiyati);
        this.gerekenHammaddeMetre = gerekenHammaddeMetre;
        this.enerjiMaliyeti = enerjiMaliyeti;
        this.hammaddeId = hammaddeId;
    }

    public double urunSat(int adet, Finans finans) {
        return urunSat(adet, 0, finans);
    }

    public double urunSat(int adet, double indirimOrani, Finans finans) {
        if (adet <= 0 || indirimOrani < 0 || indirimOrani > 100) {
            System.out.println("Geçersiz adet veya indirim oranı.");
            return 0;
        }
        if (this.miktar < adet) {
            System.out.println("Yetersiz ürün stoğu! Mevcut: " + (int) miktar + " adet");
            return 0;
        }
        this.miktar -= adet;
        double tutar = adet * this.birimFiyat;
        tutar = tutar - (tutar * indirimOrani / 100);
        finans.bakiyeyeEkle(tutar);
        return tutar;
    }

    public void stogaEkle(int adet) {
        if (adet > 0) {
            this.miktar += adet;
        }
    }

    @Override
    public void bilgiGoster() {
        System.out.println("Ürün #" + id + ": " + ad
                + " | Stok: " + (int) miktar + " adet | Satış: " + birimFiyat
                + " TL | Gereken Hammadde: " + gerekenHammaddeMetre + " m | Enerji: " + enerjiMaliyeti + " TL");
    }

    public static void urunStokMenusu(Scanner oku, ArrayList<Urun> urunler, Finans finans) {
        int secim;
        do {
            System.out.println("\n--- Ürün Stoğu (Bakiye: " + finans.getBakiye() + " TL) ---");
            System.out.println("1) Ürün Listele");
            System.out.println("2) Ürün Sat");
            System.out.println("3) Geri Git");
            System.out.print("Seçiminiz: ");
            secim = oku.nextInt();

            switch (secim) {
                case 1:
                    for (Urun u : urunler) {
                        u.bilgiGoster();
                    }
                    break;
                case 2:
                    for (Urun u : urunler) {
                        u.bilgiGoster();
                    }
                    System.out.print("Satılacak ürün no: ");
                    int uNo = oku.nextInt();
                    if (uNo < 1 || uNo > urunler.size()) {
                        System.out.println("Geçersiz ürün no.");
                        break;
                    }
                    System.out.print("Satılacak adet: ");
                    int adet = oku.nextInt();
                    double tutar = urunler.get(uNo - 1).urunSat(adet, finans);
                    if (tutar > 0) {
                        System.out.println("Satış geliri: +" + tutar + " TL | Güncel Bakiye: " + finans.getBakiye() + " TL");
                    }
                    break;
                case 3:
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (secim != 3);
    }

    public double getGerekenHammaddeMetre() {
        return gerekenHammaddeMetre;
    }

    public double getEnerjiMaliyeti() {
        return enerjiMaliyeti;
    }

    public int getHammaddeId() {
        return hammaddeId;
    }

    public static ArrayList<Urun> tumUrunleriGetir() {
        ArrayList<Urun> liste = new ArrayList<>();
        liste.add(new Urun(1, "Tişört", 15, 350, 2.0, 15, 1));
        liste.add(new Urun(2, "Gömlek", 10, 600, 3.0, 22, 2));
        liste.add(new Urun(3, "Ceket", 5, 1200, 4.5, 40, 3));
        return liste;
    }
}
