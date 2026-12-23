import java.util.ArrayList;
import java.util.Scanner;

public abstract class Stok {
    protected int id;
    protected String ad;
    protected double miktar;
    protected String boyut;
    protected double birimFiyat;

    public Stok(int id, String ad, double miktar, double birimFiyat) {
        this.id = id;
        this.ad = ad;
        this.miktar = miktar;
        this.boyut = boyut;
        this.birimFiyat = birimFiyat;
    }

    public abstract void bilgiGoster();

    public static void stokMenusu(Scanner oku, ArrayList<Urun> urunler,
                                  ArrayList<Hammadde> hammaddeler, Finans finans) {
        int stokSecim;
        do {
            System.out.println("\n--- Stok Kontrolü (Bakiye: " + finans.getBakiye() + " TL)    ");
            System.out.println("1) Ürün Stoğu");
            System.out.println("2) Hammadde Stoğu");
            System.out.println("3) Geri Git");
            System.out.print("Seçiminiz: ");
            stokSecim = oku.nextInt();

            switch (stokSecim) {
                case 1:
                    Urun.urunStokMenusu(oku, urunler, finans);
                    break;
                case 2:
                    Hammadde.hammaddeStokMenusu(oku, hammaddeler, finans);
                    break;
                case 3:
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (stokSecim != 3);
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public double getMiktar() {
        return miktar;
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }
}
