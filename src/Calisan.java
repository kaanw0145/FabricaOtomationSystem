public abstract class Calisan {
    protected int id;
    protected String ad;
    protected String soyad;
    protected int yas;
    protected double maas;
    protected int tecrubeYili;
    protected String egitimDurumu;
    protected String medeniHal;


    public Calisan(int id, String ad, String soyad,int yas, double maas,int tecrubeYili,String egitimDurumu,String medeniHal) {
        this.tecrubeYili = tecrubeYili;
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.yas = yas;
        this.maas = maas;
        this.egitimDurumu = egitimDurumu;
        this.medeniHal = medeniHal;
    }
    public double getMaas() {
        return maas;
    }


    public abstract void bilgiGoster();

}
