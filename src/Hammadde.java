import java.util.ArrayList;
import java.util.Scanner;

public class Hammadde extends Stok {

    public Hammadde(int id, String ad, double ton, double birimFiyat) {
        super(id, ad, ton, birimFiyat);
    }

    public void hammaddeAl(double ton, Finans finans) throws YetersizBakiyeException {
        hammaddeAl(ton, this.birimFiyat, finans);
    }

    public void hammaddeAl(double ton, double alimFiyati, Finans finans) throws YetersizBakiyeException {
        if (ton <= 0 || alimFiyati < 0) {
            System.out.println("Geçersiz miktar veya fiyat.");
            return;
        }
        double tutar = ton * alimFiyati;
        finans.bakiyedenDus(tutar);
        finans.giderEkle("hammadde", tutar);
        this.miktar += ton;
        System.out.println(ton + " t " + ad + " satın alındı. Ödenen: " + tutar + " TL");
    }

    public void hammaddeDus(double ton) throws YetersizHammaddeException {
        if (ton <= 0) {
            return;
        }
        if (this.miktar < ton) {
            throw new YetersizHammaddeException(
                    ad + " yetersiz! Mevcut: " + miktar + "t, Gereken: " + ton + " t");
        }
        this.miktar -=ton;
    }

    @Override
    public void bilgiGoster() {
        System.out.println("Hammadde #" + id + ": " + ad
                + " | Stok: " + miktar + " t | Birim Fiyat(Kg): " + birimFiyat + " TL");
    }

    public static void hammaddeStokMenusu(Scanner oku, ArrayList<Hammadde> hammaddeler, Finans finans) {
        int secim;
        do {
            System.out.println("\n--- Hammadde Stoğu (Bakiye: " + finans.getBakiye() + " TL)    ");
            System.out.println("1) Hammadde Listesi");
            System.out.println("2) Hammadde Al");
            System.out.println("3) Geri Git");
            System.out.print("Seçiminiz: ");
            secim = oku.nextInt();

            switch (secim) {
                case 1:
                    for (Hammadde h : hammaddeler) {
                        h.bilgiGoster();
                        if (h.getMiktar() == 0) {
                            System.out.println("   -> UYARI: " + h.getAd() + " STOĞU BİTMİŞ!");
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
                    System.out.print("Alınacak miktar (ton): ");
                    double ton = oku.nextDouble();
                    try {
                        double oncekiBakiye = finans.getBakiye();
                        hammaddeler.get(hNo - 1).hammaddeAl(ton, finans);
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
        liste.add(new Hammadde(1, "Düşük Karbonlu Çelik Tel", 485, 30));
        liste.add(new Hammadde(2, "Yüksek Karbonlu Sert Çelik Tel", 350, 45));
        liste.add(new Hammadde(3, "Galvanizli Çelik Tel", 360, 55));
        liste.add(new Hammadde(4, "Paslanmaz Çelik Tel 304/316", 350,260 ));
        liste.add(new Hammadde(5, "Pirinç", 200, 450));
        liste.add(new Hammadde(6, "Bakır", 200, 650));
        liste.add(new Hammadde(7, "Alüminyum", 200, 180));
        liste.add(new Hammadde(8, "Tel Çekme Yağı", 250, 120));
        liste.add(new Hammadde(9, "Parlatma Talaşı", 480, 25));
        liste.add(new Hammadde(10, "Galvaniz/Kaplama Kimyasalı", 280, 140));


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
