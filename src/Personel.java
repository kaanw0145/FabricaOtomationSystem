import java.util.*;
public class Personel extends Calisan{
    private String departman;
    private String vardiya;
    private String gorevYeri;


    public Personel(int id, String ad, String soyad,int yas, double maas,String departman,String vardiya,String gorevYeri,int tecrubeYili,String egitimDurumu,String medeniHal){
        super(id,ad,soyad,yas,maas,tecrubeYili,egitimDurumu,medeniHal);
        this.departman = departman;
        this.vardiya = vardiya;
        this.gorevYeri = gorevYeri;
    }

    @Override
    public void bilgiGoster() {
        System.out.println("Personel #" + id + ": " + ad + " " + soyad
                + " | Departman: " + departman + " | Vardiya: " + vardiya
                + " | Görev Yeri: " + gorevYeri + " | Maaş: " + maas + " TL"+"| Eğitim: " + egitimDurumu + " | Medeni Hal: "+medeniHal);
    }

    public static ArrayList<Personel> tumPersonelleriGetir() {
        ArrayList<Personel> liste = new ArrayList<>();
        liste.add(new Personel(1, "Ali", "Demir",28, 46000, "Üretim", "Gündüz", "makina1",7,"lise","Bekar"));
        liste.add(new Personel(2, "Mehmet", "Kaya", 30,46000, "Üretim", "Gece", "makina1",8,"lise","Evli"));
        liste.add(new Personel(3,"Ahmet","Yıldırım",33,44000,"üretim","Gündüz","makina2",5,"OrtaOkul","Evli"));
        liste.add(new Personel(4,"Hüseyin","Yıldız",24,42000,"üretim","Gece","makina2",3,"Önlisans Makina","Bekar"));
        liste.add(new Personel(5,"Veli","Seker",37,48000,"üretim","Gündüz","makina3",10,"OrtaOkul","Evli"));
        liste.add(new Personel(6,"Duran","Kılıç",42,46000,"Üretim","Gece","makina3",8,"İlkokul Terk","Bekar"));
        liste.add(new Personel(7,"Veysi","Yıldırım",38,42000,"Güvenlik","Gündüz","FabrikaÖnü",4,"lise","Bekar"));
        liste.add(new Personel(8,"Polat","Çakır",30,40000,"Güvenlik","Gece","FabrikaÖnü",2,"Lise","Bekar"));
        liste.add(new Personel(9,"Nuray","Gül",38,49000,"DestekPersonel","TamGün","Fabrika",9,"OrtaOkul","Bekar"));
        liste.add(new Personel(10,"Buse","Çiçek",23,55000,"YönetimOfisi","Tamgün","Ofis",0,"Eü İşletme","Bekar"));
        return liste;
    }

}
