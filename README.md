# Araç Kiralama ve Oto Galeri Yönetim Sistemi

Java + JavaFX + SQLite ile yazılmış masaüstü uygulaması. Arayüz `.fxml` dosyalarıyla kurulduğu için
Gluon Scene Builder'da görsel olarak düzenlenebilir.

## Gerekenler
- JDK 17 veya 21
- Maven (IntelliJ IDEA / Eclipse / VS Code içinde zaten gelir)
- İnternet (ilk çalıştırmada JavaFX ve SQLite sürücüsü indirilir)

## Çalıştırma
```
mvn clean javafx:run
```
IntelliJ IDEA: `pom.xml` dosyasını "Open as Project" ile açın, sağdaki Maven panelinde
`Plugins > javafx > javafx:run` komutuna çift tıklayın.

İlk açılışta `galeri.db` dosyası ve tablolar **otomatik** oluşur. Veritabanını sıfırlamak için uygulamayı kapatıp `galeri.db` dosyasını silmeniz yeterli.

## Klasör yapısı
```
src/main/java/com/galeri/
  Main.java                      -> uygulamanın başlangıcı
  model/                         -> Arac (abstract), BinekArac, SUV, TicariArac, Musteri, Kiralama, AracDurumu (enum)
  database/                      -> VeritabaniBaglantisi (Singleton), AracDAO, MusteriDAO, KiralamaDAO
  controller/                    -> ekran kodları (her .fxml için bir controller) + UiYardimci
src/main/resources/view/         -> ana-pencere.fxml, dashboard.fxml, arac.fxml, musteri.fxml, kiralama.fxml, style.css
```

## Scene Builder ile düzenleme
1. Scene Builder'ı açın: `File > Open` ile `src/main/resources/view/*.fxml` dosyalarından birini seçin.
2. Sol alttaki **Controller** bölümünde `fx:id` ve `onAction` isimlerini görürsünüz. Bunlar controller sınıflarındaki
   `@FXML` alan ve metot isimleriyle **aynı** olmalıdır; birini yeniden adlandırırsanız Java tarafını da değiştirin.
3. Stil dosyası her `.fxml` içinde `stylesheets="@style.css"` ile bağlıdır, bu yüzden önizleme de renkli görünür.

## Fiyat kuralları (Polymorphism örneği)
| Sınıf | `fiyatHesapla(gun)` |
|---|---|
| BinekArac | günlük ücret × gün; 7 gün ve üzeri için %10 indirim |
| SUV | günlük ücret × gün × 1,25 + 150 TL sabit sigorta |
| TicariArac | günlük ücret × gün × 1,10 + her gün için 60 TL yük sigortası |

Çarpanları değiştirmek için ilgili sınıfın en üstündeki `private static final` sabitlerini düzenleyin.

## İş kuralları
- Kiralama onaylanınca araç **KIRADA** olur, iade alınınca **BOSTA** olur. İkisi de tek bir veritabanı işleminde (transaction) yapılır; hata olursa hiçbir değişiklik kalmaz.
- Kiradaki araç silinemez, durumu elle değiştirilemez; "Kirada" durumu sadece Kiralama ekranından verilir.
- Kiralama geçmişi olan araç veya müşteri silinemez (veri tutarlılığı için).
- Aynı plaka veya aynı ehliyet numarası iki kez kaydedilemez.
- Bitiş tarihi, başlangıç tarihinden en az 1 gün sonra olmalıdır. Gün sayısı = bitiş − başlangıç.
- Dashboard'daki "Toplam ciro", yapılan tüm kiralamaların (aktif + iade edilmiş) tutar toplamıdır.
- Teslim tarihi geçmiş kiralamalar dashboard'da kırmızımsı görünür.

## Fikirler (kendiniz eklemek isterseniz)
- Geç iade için günlük ceza ücreti
- Kiralama geçmişi sayfası (`kiralamalar` tablosunda iade edilmiş kayıtlar zaten duruyor)
- Araç satış modülü ("galeri" tarafı)
- Örnek veri ekleme düğmesi
