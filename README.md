# 💻 BT Envanter ve Zimmet Yönetim Sistemi

Kurum içi donanım envanterini, taşınabilir cihazları, sistem odası demirbaşlarını, GSM/veri hatlarını ve personel zimmet süreçlerini tek ekrandan yönetmek üzere geliştirilmiş BT yönetim sistemi.

---

### 🌟 Temel Özellikler

* **Merkezi Envanter Takibi:** Taşınabilir cihazlar (PC, MacBook, Tablet, Barkod vb.) ve Sistem Odası ekipmanlarının (Sunucu, Switch, UPS, Router) durum, seri no ve lokasyon bazlı takibi.
* **Personel & Zimmet Yönetimi:** Personel bazlı cihaz atama, zimmet teslim alma/iade etme süreçleri.
* **Otomatik E-Posta Taslağı:** Zimmet atamalarında tek tıkla kurum içi teslim tutanağı/e-posta taslağı oluşturma.
* **Excel İçe / Dışa Aktarım (Batch Import & Export):** Mevcut envanterleri toplu Excel formatında yükleme (`POST /api/excel/upload`) ve dışa aktarma (`GET /api/excel/indir`).
* **Canlı Durum Takibi:** Bekleyen zimmet güncellemelerini anlık bildirim rozetleriyle takip etme.

---

### 🖥️ Uygulama Ekran Görüntüleri

#### 1. Kontrol Paneli (Dashboard)
Sistem genelindeki cihaz, personel, depo stoğu ve sistem odası ekipmanlarının anlık özet istatistikleri:

![Ana Sayfa](images/homepage.png)

---

#### 2. Taşınabilir Cihaz & Sistem Odası Yönetimi
Donanım tipi filtreleme, garanti durumu, lokasyon ve sorumlu personel takibi:

| Taşınabilir Cihazlar | Sistem Odası Ekipmanları |
| :---: | :---: |
| <img src="images/device.png" width="480" alt="Taşınabilir Cihazlar" /> | <img src="images/system-room.png" width="480" alt="Sistem Odası" /> |

---

#### 3. Personel & Zimmet Süreçleri
Personel kartları, zimmet güncelleme modalı ve otomatik bildirim taslağı:

| Personel Listesi | Zimmet Düzenleme |
| :---: | :---: |
| <img src="images/personel.png" width="480" alt="Personel Listesi" /> | <img src="images/personel-duzenleme.png" width="480" alt="Personel Düzenleme" /> |

| Bekleyen Güncellemeler | Otomatik E-Posta Taslağı |
| :---: | :---: |
| <img src="images/guncellemeler.png" width="480" alt="Güncellemeler Paneli" /> | <img src="images/e-posta-taslagi.png" width="480" alt="E-posta Taslağı" /> |

---

#### 4. GSM / Data Hatları & Excel Veri Aktarımı

| GSM & Veri Hatları | Excel İçe Aktarma Servisi |
| :---: | :---: |
| <img src="images/gsm.png" width="480" alt="GSM Hatları" /> | <img src="images/excel-page.png" width="480" alt="Excel İçe Aktar" /> |

---

### 🔌 API Uç Noktaları (Excel Modülü)

| Metot | Endpoint | Açıklama |
| :--- | :--- | :--- |
| `GET` | `/api/excel/indir` | Güncel envanter verisini Excel dosyası olarak indirir. |
| `POST` | `/api/excel/upload` | Hazırlanan `.xlsx` envanter tablosunu veritabanına toplu aktarır. |

---

### 🛠️ Teknolojiler

* **Arayüz:** Modern Dark-Theme Dashboard UI, Responsive Grid
* **Backend:** REST API Mimarisi, Excel Entegrasyonu
* **Veritabanı:** İlişkisel Veritabanı Yönetimi (Personel, Cihaz, Zimmet Tabloları)
