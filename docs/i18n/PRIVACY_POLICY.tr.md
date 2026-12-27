# Gizlilik Politikası — HangCraft (`com.northfield.hangcraft`)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, İngiltere  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Çevrimiçi Politika URL\'si:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. Çevrimdışı Öncelikli &amp; Sıfır Takip Taahhüdü
HangCraft, galeri duvarı merkezi ölçümlerini, 57 inç müze göz hizası merkez çizgisi hizalamasını, testere dişi/tel/D-halka çivi koordinat hesaplamalarını ve taslak paylaşımını **%100 çevrimdışı**, **sıfır reklam SDK\'sı** ve **sıfır üçüncü taraf davranışsal analitiği** ile gerçekleştirmek üzere tasarlanmıştır.

## 2. Cihaz İzinleri ve Fotoğraf Seçici
- **Kamera (`android.permission.CAMERA`):** Yalnızca optik ölçek kalibrasyonu için isteğe bağlı Canlı CameraX Duvar Arka Planını etkinleştirdiğinizde kullanılır. Kamera kareleri kesinlikle cihazın geçici belleğinde kalır ve asla kaydedilmez veya yüklenmez.
- **Android Fotoğraf Seçici &amp; Paylaşım Hedefi:** HangCraft\'ta seçtiğiniz veya paylaştığınız sanat fotoğraflarına Android kapsamlı içerik URI\'leri aracılığıyla erişilir ve bunlar yerel olarak cihazınızda kalır.

## 3. İsteğe Bağlı Pro Bulut Özellikleri
- **Google Play Billing:** Abonelikler ve ömür boyu kilit açma işlemleri doğrudan Google Play tarafından işlenir. HangCraft, ödeme kartı bilgilerinizi asla toplamaz veya saklamaz.
- **İsteğe Bağlı Google ile Oturum Açma &amp; Firebase Firestore Senkronizasyonu:** Yalnızca Stüdyo Ayarları ve Senkronizasyon içinden açıkça oturum açarsanız, kaydedilen duvar düzeni projeleriniz aktarım sırasında şifrelenir ve kendi cihazlarınız arasında yedekleyip geri yükleyebilmeniz için Firestore\'daki özel kiracı izole edilmiş çalışma alanınızda (`fleet-02-maani` / veritabanı `hang-craft`) saklanır.
- **İsteğe Bağlı Gemini 2.5 Flash Duvar Küratörü (Pro):** Yalnızca "Duvarı Eleştir" veya "Oda Fotoğrafını Analiz Et" seçeneklerine açıkça dokunduğunuzda, seçilen duvar boyutlarınız ve isteğe bağlı oda fotoğrafınız, yalnızca yerleşim ve paspartu önerileri döndürmek amacıyla Firebase AI Logic aracılığıyla Google Gemini\'ye gönderilir.

## 4. Veri Saklama ve Silme
Tüm yerel duvar projeleri cihazınızın özel Room veritabanında bulunur ve istediğiniz zaman silinebilir veya JSON olarak dışa aktarılabilir. Bulut ile senkronize edilen isteğe bağlı duvar kayıtlarının silinmesini talep etmek için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.
