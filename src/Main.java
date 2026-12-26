import java.util.*;

public class Main {
    public Main() {
    }

    public static void main(String[] args) {

        Scanner oku = new Scanner(System.in);
        ArrayList<Yonetici> yoneticiler = Yonetici.tumYoneticileriGetir();
        ArrayList<Personel> personeller = Personel.tumPersonelleriGetir();
        ArrayList<Hammadde> hammaddeler = Hammadde.tumHammaddeleriGetir();
        ArrayList<Urun> urunler = Urun.tumUrunleriGetir();
        Finans finans = new Finans(100000, 8000);

        ArrayList<Calisan> tumCalisanlar = new ArrayList<>();
        tumCalisanlar.addAll(yoneticiler);
        tumCalisanlar.addAll(personeller);

        UretimHatti hat = new UretimHatti("Hat-A", hammaddeler, finans);
        hat.istasyonEkle("makina", 3);

        int secim;
        do {
            System.out.println("---FabricaOtomationSystem----");
            System.out.println(" ");
            System.out.println("      1) Personel Bilgisi    ");
            System.out.println("      2) Stok Kontrolü");
            System.out.println("      3) Üretim İmalat");
            System.out.println("      4) Finans Kontrol");
            System.out.println("      5) Kapat");
            System.out.println(" ");
            System.out.println("-----------------------------");
            System.out.print("Seçiminiz: ");

            try {
                secim = oku.nextInt();
            } catch (InputMismatchException e) {
                secim = -1;
                oku.nextLine();
            }

            switch (secim) {
                case 1:
                    System.out.println("");
                    for (Yonetici y : yoneticiler) {
                        y.bilgiGoster();
                    }
                    System.out.println("");
                    for (Personel p : personeller) {
                        p.bilgiGoster();
                    }
                    System.out.println("");
                    break;
                case 2:
                    Stok.stokMenusu(oku, urunler, hammaddeler, finans);

                    break;
                case 3:
                    UretimHatti.uretimMenusu(oku, hat, urunler, finans);
                    break;
                case 4:
                    finans.menuGoster(oku, tumCalisanlar);
                    break;
                case 5:
                    System.out.println("Program kapatıldı.");
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (secim != 5);

        oku.close();
    }
}
