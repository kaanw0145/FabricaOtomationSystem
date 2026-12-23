import java.util.*;
public class Yonetici extends Calisan{
    protected String kullaniciAdi;
    protected String parola;
    public Yonetici(int id,String ad,String soyad,int yas,double maas,String kullaniciAdi,String parola,int tecrubeYili,String egitimDurumu,String medeniHal){
        super(id,ad,soyad,yas,maas,tecrubeYili,egitimDurumu,medeniHal);
        this.kullaniciAdi = kullaniciAdi;
        this.parola = parola;
    }
    @Override
    public void bilgiGoster() {
        System.out.println("Yönetici #" + id + ": " + ad + " " + soyad + "| Yaş:" + yas +" | Eğitim: " + egitimDurumu + " | Tecrübe: " + tecrubeYili + " | Maaş: " + maas + " TL");
    }

    public static ArrayList<Yonetici> tumYoneticileriGetir() {
        ArrayList<Yonetici> liste = new ArrayList<>();
        liste.add(new Yonetici(1, "Ahmet", "Yılmaz",42, 90000, "admin", "1234",11,"Cbü Makina Mühendisliği","Evli"));
        liste.add(new Yonetici(2, "Mehmet", "Arslan", 39,87000, "admin2", "5678",10,"Ktü Mekatronik Mühendisliği","Evli"));
        return liste;
    }
}
