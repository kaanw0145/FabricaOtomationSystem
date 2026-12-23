import java.util.ArrayList;
import java.util.Scanner;

public class Urun extends Stok {
    private double gerekenHammaddeGram;
    private double enerjiMaliyeti;
    private int hammaddeId;
    private String boyut;

    public Urun(int id, String ad, int adet,String boyut,double satisFiyati,
                double gerekenHammaddeGram, double enerjiMaliyeti, int hammaddeId) {
        super(id, ad, adet, satisFiyati);
        this.gerekenHammaddeGram = gerekenHammaddeGram;
        this.enerjiMaliyeti = enerjiMaliyeti;
        this.hammaddeId = hammaddeId;
        this.boyut = boyut;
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
                + " | Stok: " + (int) miktar + " adet | olcu:"+ boyut+"| Satış: " + birimFiyat
                + " TL | Gereken Hammadde: " + gerekenHammaddeGram + " g | Enerji: " + enerjiMaliyeti + " TL");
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

    public double getGerekenHammaddeGram() {
        return gerekenHammaddeGram;
    }

    public double getEnerjiMaliyeti() {
        return enerjiMaliyeti;
    }

    public int getHammaddeId() {
        return hammaddeId;
    }

    public String getBoyut(){return boyut;}

    public static ArrayList<Urun> tumUrunleriGetir() {
        ArrayList<Urun> liste = new ArrayList<>();
        liste.add(new Urun(1, "Standart İnşaat Çivisi", 500000, "2,5 x 50mm", 11, 235, 0.48, 1));
        liste.add(new Urun(2, "Beton Çivisi", 400000, "3,0 x 50mm", 24, 333, 0.82, 2));
        liste.add(new Urun(3, "Galvanizli çivi", 400000, "3,0 x 60mm", 32, 370, 0.72, 3));
        liste.add(new Urun(4, "Paslanmaz Çivi", 400000, "2,5 x 50mm", 88, 238, 0.70, 4));
        liste.add(new Urun(5, "Palet ve Ambalaj Çivisi", 500000, "2,8 x 70mm", 19, 385, 0.78,1));
        liste.add(new Urun(6, "Oluklu Levha Çivisi", 400000, "3,5 x 70mm", 56, 645, 1.31, 3));
        liste.add(new Urun(7, "Bakır Çivi", 400000, "2,0 x 40mm", 97, 125, 0.37,6));
        liste.add(new Urun(8, "Alüminyum Çivi", 350000, "2,5 x 50mm", 22, 85, 0.13, 7));
        liste.add(new Urun(9, "Şerit Çivisi", 250000, "2,5 x 50mm", 13, 267, 0.66,1));
        liste.add(new Urun(10, "Başlıksız Çivi", 300000, "1,6 x 40mm", 4, 67, 0.20, 1));
        return liste;
    }
}
