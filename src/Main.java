import java.util.*;

public class Main {
    static void main() {
        System.out.println("first");
        Scanner oku = new Scanner(System.in);
        ArrayList<Yonetici> yoneticiler = Yonetici.tumYoneticileriGetir();
        ArrayList<Personel> personeller = Personel.tumPersonelleriGetir();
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
                secim = -1;     // switch'te default bloğuna düşmesi için
                oku.nextLine(); // hatalı girişi temizle (yoksa sonsuz döngüye girer)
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

                    break;
                case 3:

                    break;
                case 4:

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
