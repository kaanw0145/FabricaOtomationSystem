import java.util.ArrayList;
import java.util.Scanner;

public class Hammadde extends Stok {

    public Hammadde(int id, String ad, double metre, double birimFiyat) {
        super(id, ad, metre, birimFiyat);
    }

    public void hammaddeAl(double metre, Finans finans) throws YetersizBakiyeException {
        hammaddeAl(metre, this.birimFiyat, finans);
    }

    public void hammaddeAl(double metre, double ozelFiyat, Finans finans) throws YetersizBakiyeException {
        if (metre <= 0 || ozelFiyat < 0) {
            System.out.println("Geçersiz miktar veya fiyat.");
            return;
        }
        double tutar = metre * ozelFiyat;
        finans.bakiyedenDus(tutar);
        finans.giderEkle("hammadde", tutar);
        this.miktar += metre;
        System.out.println(metre + " m " + ad + " satın alındı. Ödenen: " + tutar + " TL");
    }

    public void hammaddeDus(double metre) throws YetersizHammaddeException {
        if (metre <= 0) {
            return;
        }
        if (this.miktar < metre) {
            throw new YetersizHammaddeException(
                    ad + " yetersiz! Mevcut: " + miktar + " m, Gereken: " + metre + " m");
        }
        this.miktar -= metre;
    }

    @Override
    public void bilgiGoster() {
        System.out.println("Hammadde #" + id + ": " + ad
                + " | Stok: " + miktar + " m | Birim Fiyat: " + birimFiyat + " TL");
    }

    public static void hammaddeStokMenusu(Scanner oku, ArrayList<Hammadde> hammaddeler, Finans finans) {
        int secim;
        do {
            System.out.println("\n--- Hammadde Stoğu (Bakiye: " + finans.getBakiye() + " TL) ---");
            System.out.println("1) Hammadde Listele");
            System.out.println("2) Hammadde Al");
            System.out.println("3) Geri Git");
            System.out.print("Seçiminiz: ");
            secim = oku.nextInt();

            switch (secim) {
                case 1:
                    for (Hammadde h : hammaddeler) {
                        h.bilgiGoster();
                        if (h.getMiktar() == 0) {
                            System.out.println("   -> UYARI: " + h.getAd() + " stoğu bitmiş!");
                        }
                    }
                    break;
                case 2:
                    for (Hammadde h : hammaddeler) {
                        h.bilgiGoster();
                    }
                    System.out.print("Alınacak hammadde no: ");
                    int hNo = oku.nextInt();
                    if (hNo < 1 || hNo > hammaddeler.size()) {
                        System.out.println("Geçersiz hammadde no.");
                        break;
                    }
                    System.out.print("Alınacak miktar (metre): ");
                    double metre = oku.nextDouble();
                    try {
                        double oncekiBakiye = finans.getBakiye();
                        hammaddeler.get(hNo - 1).hammaddeAl(metre, finans);
                        double harcanan = oncekiBakiye - finans.getBakiye();
                        if (harcanan > 0) {
                            System.out.println("Hammadde gideri: -" + harcanan + " TL | Güncel Bakiye: " + finans.getBakiye() + " TL");
                        }
                    } catch (YetersizBakiyeException e) {
                        System.out.println("Hata: " + e.getMessage());
                    }
                    break;
                case 3:
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (secim != 3);
    }

    public static ArrayList<Hammadde> tumHammaddeleriGetir() {
        ArrayList<Hammadde> liste = new ArrayList<>();
        liste.add(new Hammadde(1, "Kumaş", 120, 80));
        liste.add(new Hammadde(2, "İplik", 200, 25));
        liste.add(new Hammadde(3, "Astar", 0, 50));
        return liste;
    }

    public static Hammadde idIleBul(ArrayList<Hammadde> liste, int id) {
        for (Hammadde h : liste) {
            if (h.getId() == id) {
                return h;
            }
        }
        return null;
    }
}
