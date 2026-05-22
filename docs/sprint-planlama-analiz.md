# Sprint Planlama Ekranı — Analiz Dokümanı

| Alan | Değer |
|------|-------|
| Doküman | Sprint Planlama Aracı |
| Versiyon | 0.2 (Taslak) |
| Tarih | 21.05.2026 |
| Durum | İnceleme / Detaylandırma bekliyor |

---

## 1. Amaç ve Kapsam

### 1.1 Amaç

Takımın sprint bazlı iş planlamasını tek ekrandan yönetebileceği bir araç tasarlanacaktır. Araç; **developer**, **analist** ve **tester** rollerine sahip kullanıcıların sprint içindeki görevlerle eşleştirilmesini, görevlerin eforlanmasını ve kapasite takibini destekleyecektir.

### 1.2 Kapsam (MVP)

**Dahil:**
- Sprint oluşturma ve yönetme
- Kullanıcı ve rol yönetimi (developer, analist, tester)
- Task oluşturma, düzenleme, silme
- Task–kullanıcı ilişkilendirme (atama)
- Rol bazlı efor girişi ve toplam efor hesaplama
- Sprint planlama ekranı (board / tablo görünümü)
- Kapasite vs planlanan efor karşılaştırması

**Dahil değil (ilk faz):**
- Entegrasyonlar (Jira, Azure DevOps vb.)
- Otomatik sprint önerisi / AI planlama
- Zaman takibi (timesheet)
- Bildirim / e-posta
- Çoklu proje / portfolio yönetimi

> **Not:** Kapsam maddeleri ekip görüşmesi sonrası güncellenecektir.

---

## 2. Paydaşlar ve Kullanıcı Rolleri

### 2.1 Sistem Rolleri (Uygulama İçi)

| Rol | Kod | Açıklama |
|-----|-----|----------|
| Developer | `DEVELOPER` | Geliştirme görevlerini üstlenir, teknik efor girer |
| Analist | `ANALYST` | Analiz, gereksinim ve kabul kriteri görevlerini üstlenir |
| Tester | `TESTER` | Test senaryosu, test ve regresyon görevlerini üstlenir |

### 2.2 Çoklu Rol Modeli (Karar: Onaylandı)

Bir kullanıcı **en az bir**, **en fazla üç** iş rolüne sahip olabilir. Roller birbirinden bağımsız kombinasyonlanabilir.

| Senaryo | Roller | Örnek |
|---------|--------|-------|
| Tek rol | Sadece developer | Ali → `[DEVELOPER]` |
| İki rol | Analist + tester | Ayşe → `[ANALYST, TESTER]` |
| Üç rol | Developer + analist + tester | Mehmet → `[DEVELOPER, ANALYST, TESTER]` |

**Temel kurallar:**

| Kural | Açıklama |
|-------|----------|
| BR-ROLE-01 | Her kullanıcının en az bir rolü olmalıdır |
| BR-ROLE-02 | Aynı rol bir kullanıcıya yalnızca bir kez atanabilir |
| BR-ROLE-03 | Task atamasında, çok rollü kullanıcı için **hangi rol ile atandığı** açıkça seçilmelidir |
| BR-ROLE-04 | Kullanıcının sprint kapasitesi **kişi bazında tektir**; tüm rollerdeki eforlar aynı kapasiteye yazılır |
| BR-ROLE-05 | Kullanıcı yalnızca sahip olduğu rollere karşılık gelen efor alanlarına atanabilir |

**Örnek — Ayşe (`ANALYST`, `TESTER`), kapasite: 32 saat**

| Task | Atama rolü | Task efor alanı | Ayşe'ye yazılan yük |
|------|------------|-----------------|---------------------|
| TASK-201 | ANALYST | effortAnalyst = 8s | +8s |
| TASK-202 | TESTER | effortTester = 12s | +12s |
| **Toplam** | — | — | **20s / 32s** |

**Kapasite paneli davranışı:**

- Kullanıcı, sahip olduğu **her rol grubunda ayrı satır** olarak listelenir
- Her satırda aynı kapasite değeri gösterilir; yük, o role atanan task eforlarının toplamıdır
- Kullanıcının **gerçek toplam yükü** (tüm rollerdeki efor toplamı) ayrıca gösterilir; kapasite aşımı bu toplam üzerinden hesaplanır

```
Ayşe (ANALYST)  →  8/32s   (analist eforları)
Ayşe (TESTER)   →  12/32s  (tester eforları)
Ayşe TOPLAM     →  20/32s  ⚠ kapasite kontrolü bu değere göre
```

> **Not:** Kapasite panelinde rol bazlı satırlar bilgi amaçlıdır; aşım uyarısı kullanıcının **tüm rollere ait eforlarının toplamına** göre verilir.

### 2.3 Yetki Rolleri (Opsiyonel — karar bekliyor)

| Yetki | Açıklama |
|-------|----------|
| Admin | Kullanıcı, sprint ve tüm task yönetimi |
| Scrum Master / Planlayıcı | Sprint planlama, atama, efor onayı |
| Takım Üyesi | Kendi task'larını görür, efor günceller |
| Salt Okunur | Raporlama / izleme |

> **Açık soru:** Yetki modeli ayrı mı tanımlanacak, yoksa sadece iş rolü (developer/analist/tester) yeterli mi?

---

## 3. Kullanıcı Hikayeleri

### 3.1 Planlayıcı / Scrum Master

| ID | Hikaye | Kabul Kriteri |
|----|--------|---------------|
| US-01 | Sprint oluşturmak istiyorum | Başlangıç/bitiş tarihi, sprint adı ve hedef tanımlanabilmeli |
| US-02 | Task'ları sprint'e eklemek istiyorum | Task oluşturulabilmeli, sprint'e atanabilmeli |
| US-03 | Task'ları kullanıcılara atamak istiyorum | Her task en az bir kullanıcıya atanabilmeli; çok rollü kullanıcıda atama rolü seçilebilmeli |
| US-04 | Rol bazlı efor girmek istiyorum | Aynı task için developer/analist/tester eforları ayrı girilebilmeli |
| US-05 | Kapasiteyi görmek istiyorum | Kullanıcı bazlı toplam efor vs kapasite karşılaştırılmalı |
| US-06 | Sprint tahtasını görmek istiyorum | Task'lar durum, atanan kişi ve efor bilgisiyle listelenmeli |

### 3.2 Takım Üyesi (Developer / Analist / Tester)

| ID | Hikaye | Kabul Kriteri |
|----|--------|---------------|
| US-07 | Sprint'teki kendi task'larımı görmek istiyorum | Filtre ile "bana atanan" task'lar listelenmeli |
| US-08 | Task eforumu güncellemek istiyorum | Task'ta atandığı role karşılık gelen efor alanını düzenleyebilmeli |
| US-10 | Birden fazla role sahibim | Task'a farklı rollerle atanabilmeli; her atamada yalnızca ilgili rol eforu kapasiteme yazılmalı |
| US-09 | Task durumunu güncellemek istiyorum | Durum geçişleri tanımlı akışa uygun olmalı |

---

## 4. Fonksiyonel Gereksinimler

### 4.1 Sprint Yönetimi

| ID | Gereksinim | Öncelik |
|----|------------|---------|
| FR-01 | Sprint CRUD (oluştur, oku, güncelle, sil) | Must |
| FR-02 | Sprint durumu: `PLANNED`, `ACTIVE`, `COMPLETED`, `CANCELLED` | Must |
| FR-03 | Sprint tarih aralığı tanımı | Must |
| FR-04 | Sprint hedefi (goal) alanı | Should |
| FR-05 | Aynı anda yalnızca bir aktif sprint | Should |

### 4.2 Kullanıcı Yönetimi

| ID | Gereksinim | Öncelik |
|----|------------|---------|
| FR-10 | Kullanıcı CRUD | Must |
| FR-11 | Kullanıcıya bir veya birden fazla iş rolü atama (min: 1, max: 3) | Must |
| FR-12 | Kullanıcı kapasitesi (sprint başına saat; kişi bazında tek değer) | Must |
| FR-13 | Kullanıcı aktif/pasif durumu | Should |
| FR-14 | Çok rollü kullanıcıların kapasite panelinde rol gruplarına göre listelenmesi | Must |
| FR-15 | Kullanıcının tüm rollerdeki toplam eforunun ayrı gösterimi | Must |

### 4.3 Task Yönetimi

| ID | Gereksinim | Öncelik |
|----|------------|---------|
| FR-20 | Task CRUD | Must |
| FR-21 | Task alanları: başlık, açıklama, öncelik, durum, sprint | Must |
| FR-22 | Task durumları: `BACKLOG`, `TODO`, `IN_PROGRESS`, `IN_REVIEW`, `DONE`, `BLOCKED` | Must |
| FR-23 | Task önceliği: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` | Should |
| FR-24 | Task tipi / kategori (bug, feature, analiz, test vb.) | Should |
| FR-25 | Task bağımlılığı (blocked by / blocks) | Could |

### 4.4 Atama ve Efor

| ID | Gereksinim | Öncelik |
|----|------------|---------|
| FR-30 | Task'a kullanıcı atama (çoklu atama desteklenmeli) | Must |
| FR-31 | Atama sırasında kullanıcının sahip olduğu rollerden birinin seçilmesi (`assignedRole`) | Must |
| FR-31a | Aynı kullanıcı aynı task'a farklı rollerle birden fazla atanabilmeli | Should |
| FR-31b | Kullanıcı, sahip olmadığı role atanamaz | Must |
| FR-31c | Atanan role göre ilgili efor alanının gösterilmesi | Must |
| FR-32 | Efor birimi: saat (varsayılan) | Must |
| FR-33 | Task toplam efor = developer + analist + tester efor toplamı | Must |
| FR-34 | Kullanıcı sprint toplam eforu hesaplama | Must |
| FR-35 | Kapasite aşımı uyarısı (kullanıcı ve sprint seviyesinde) | Must |
| FR-36 | Efor revizyon geçmişi | Could |

#### Efor Modeli (Önerilen)

```
Task
├── Developer Efor (saat)     → Atanan developer(lar)
├── Analist Efor (saat)       → Atanan analist(ler)
└── Tester Efor (saat)        → Atanan tester(lar)

Toplam Task Eforu = dev_efor + analist_efor + tester_efor
```

**Çok rollü kullanıcıda efor akışı:**

1. Kullanıcı task'a belirli bir `assignedRole` ile atanır
2. İlgili task efor alanı doldurulur (örn. `assignedRole = ANALYST` → `effortAnalyst`)
3. Efor, atanan kullanıcının **toplam kapasitesine** eklenir
4. Aynı kullanıcı aynı task'ta hem analist hem tester olarak atanabilir; her atama kendi efor alanına yazılır

> **Karar:** Efor task bazında rol alanlarında tutulur. Kapasite hesabı, kullanıcıya yapılan tüm atamalardaki (tüm roller) efor toplamı üzerinden yapılır.

### 4.5 Sprint Planlama Ekranı

| ID | Gereksinim | Öncelik |
|----|------------|---------|
| FR-40 | Sprint seçici (dropdown / takvim) | Must |
| FR-41 | Task listesi / kanban görünümü | Must |
| FR-42 | Kullanıcı kapasite paneli (developer / analist / tester gruplu; çok rollü kullanıcı ilgili gruplarda tekrarlanır) | Must |
| FR-43 | Sprint özet paneli (toplam task, toplam efor, tamamlanan %) | Must |
| FR-44 | Filtreler: rol, kullanıcı, durum, öncelik | Should |
| FR-45 | Sürükle-bırak ile durum değiştirme (kanban) | Should |
| FR-46 | Inline efor düzenleme | Should |

---

## 5. Ekran Tasarımı (Kavramsal)

### 5.1 Sprint Planlama Ana Ekranı

```
┌─────────────────────────────────────────────────────────────────────────┐
│  Sprint Planlama          [ Sprint: Sprint 24 ▼ ]  [ + Yeni Task ]      │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─ Sprint Özeti ──────────────────────────────────────────────────┐   │
│  │  Tarih: 26.05 – 09.06   │  Task: 18  │  Efor: 240s  │  Done: %35 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─ Kapasite ───────────────┐  ┌─ Task Board / Liste ───────────────┐  │
│  │ DEVELOPER                │  │ [Filtre: Rol ▼] [Kullanıcı ▼]      │  │
│  │  Ali    32/40s  ████░    │  │                                    │  │
│  │  Veli   45/40s  █████ ⚠  │  │  BACKLOG │ TODO │ IN_PROG │ DONE │  │
│  │                          │  │  ─────────────────────────────────  │  │
│  │ ANALYST                  │  │  [Task-101] Login API               │  │
│  │  Ayşe   8/32s   ██░░░    │  │   Dev:8s An:4s Test:6s             │  │
│  │                          │  │   Ali(D), Ayşe(A), Zeynep(T)        │  │
│  │ TESTER                   │  │                                    │  │
│  │  Ayşe   12/32s  ███░░    │  │  [Task-102] Sprint raporu          │  │
│  │  Zeynep 20/32s  ████░    │  │   Ayşe(A+T): An:6s Test:4s         │  │
│  │                          │  │                                    │  │
│  │ Ayşe TOPLAM: 20/32s      │  │                                    │  │
│  └──────────────────────────┘  └────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Task Detay / Düzenleme Modalı

| Alan | Tip | Zorunlu |
|------|-----|---------|
| Başlık | Text | Evet |
| Açıklama | Textarea | Hayır |
| Sprint | Select | Evet |
| Durum | Select | Evet |
| Öncelik | Select | Hayır |
| Atanan Kullanıcılar | Multi-select + rol seçimi | Hayır |
| Atama Rolü | Select (kullanıcının sahip olduğu roller) | Atama varsa Evet |
| Developer Efor (saat) | Number | Hayır |
| Analist Efor (saat) | Number | Hayır |
| Tester Efor (saat) | Number | Hayır |
| Toplam Efor | Readonly (hesaplanan) | — |

### 5.3 Kullanıcı Yönetimi Ekranı

| Alan | Tip | Zorunlu |
|------|-----|---------|
| Ad Soyad | Text | Evet |
| E-posta | Email | Evet |
| Roller | Multi-select (DEVELOPER, ANALYST, TESTER); en az 1 zorunlu | Evet |
| Sprint Kapasitesi (saat) | Number; kişi bazında tek değer | Evet |
| Aktif | Toggle | Evet |

**Rol seçimi UX notu:** Checkbox veya chip tabanlı multi-select kullanılmalı. Seçilen roller kullanıcı kartında etiket olarak gösterilmeli (örn. `Developer`, `Analist + Tester`).

---

## 6. Veri Modeli (Taslak)

### 6.1 Entity İlişkileri

```
User ──────────────┐
  │ roles[] (1..3) │
  │ capacityHours  │  (kişi bazında tek kapasite)
  │                │
  │                │  TaskAssignment (taskId + userId + assignedRole)
  │                ├──────────────── Task
  │                │                    │
  └────────────────┘                    ├── sprintId → Sprint
                                        ├── status, priority
                                        ├── effortDeveloper
                                        ├── effortAnalyst
                                        └── effortTester

UserRole (alternatif normalizasyon — opsiyonel)
  userId + role → kullanıcının sahip olduğu roller
```

### 6.2 Entity Tanımları

#### User
| Alan | Tip | Açıklama |
|------|-----|----------|
| id | UUID/Long | PK |
| fullName | String | Ad soyad |
| email | String | Unique |
| roles | Enum[] | DEVELOPER, ANALYST, TESTER; min 1, max 3, unique |
| capacityHours | Decimal | Sprint başına kişi bazında toplam kapasite |
| active | Boolean | Aktif kullanıcı |

#### UserRole (Opsiyonel — normalizasyon tercih edilirse)
| Alan | Tip | Açıklama |
|------|-----|----------|
| id | UUID/Long | PK |
| userId | FK | User |
| role | Enum | DEVELOPER, ANALYST, TESTER |

> Unique constraint: `(userId, role)`

#### Sprint
| Alan | Tip | Açıklama |
|------|-----|----------|
| id | UUID/Long | PK |
| name | String | Sprint adı |
| goal | String | Sprint hedefi |
| startDate | Date | Başlangıç |
| endDate | Date | Bitiş |
| status | Enum | PLANNED, ACTIVE, COMPLETED, CANCELLED |

#### Task
| Alan | Tip | Açıklama |
|------|-----|----------|
| id | UUID/Long | PK |
| title | String | Task başlığı |
| description | Text | Detay |
| sprintId | FK | Bağlı sprint |
| status | Enum | Task durumu |
| priority | Enum | Öncelik |
| effortDeveloper | Decimal | Developer eforu (saat) |
| effortAnalyst | Decimal | Analist eforu (saat) |
| effortTester | Decimal | Tester eforu (saat) |
| createdAt | DateTime | Oluşturulma |
| updatedAt | DateTime | Güncellenme |

#### TaskAssignment
| Alan | Tip | Açıklama |
|------|-----|----------|
| id | UUID/Long | PK |
| taskId | FK | Task |
| userId | FK | Atanan kullanıcı |
| assignedRole | Enum | Kullanıcının bu task'taki rolü; User.roles içinde olmalı |

> Unique constraint (öneri): `(taskId, userId, assignedRole)` — aynı kullanıcı aynı task'ta aynı rolle yalnızca bir kez atanabilir

---

## 7. İş Kuralları

| ID | Kural |
|----|-------|
| BR-01 | Bitmiş (`COMPLETED`) sprint'e yeni task eklenemez |
| BR-02 | Efor değerleri negatif olamaz |
| BR-03 | Kullanıcı kapasitesi aşıldığında uyarı gösterilir; kayıt engellenmez (MVP) |
| BR-04 | Task en az bir role ait efor içermeden `IN_PROGRESS` durumuna geçemez |
| BR-05 | Pasif kullanıcıya yeni task atanamaz |
| BR-06 | Sprint bitiş tarihi başlangıçtan önce olamaz |
| BR-07 | Toplam task eforu, üç rol efor alanının toplamıdır |
| BR-08 | Kullanıcının en az bir rolü olmalıdır |
| BR-09 | Task atamasında `assignedRole`, kullanıcının sahip olduğu rollerden biri olmalıdır |
| BR-10 | Çok rollü kullanıcının kapasite aşımı, tüm rollerdeki efor toplamına göre hesaplanır |
| BR-11 | Kullanıcı kapasitesi kişi bazında tektir; role göre ayrı kapasite tanımlanmaz |

> **Açık soru:** Kapasite aşımında kayıt engellensin mi, yoksa sadece uyarı mı verilsin?

---

## 8. Hesaplama ve Metrikler

### 8.1 Kapasite Kullanım Oranı

```
Kullanım % = (Kullanıcıya atanan task efor toplamı / Kullanıcı kapasitesi) × 100
```

**Efor dağıtımı (MVP):**
- Atama yapılırken `assignedRole` seçilir
- İlgili task efor alanının tamamı, atanan kullanıcının yüküne eklenir
- Örnek: Ali (`DEVELOPER`) → Task-101 `effortDeveloper = 8s` → Ali'ye +8s
- Örnek: Ayşe (`ANALYST`, `TESTER`) → Task-202'ye ANALYST olarak atanır, `effortAnalyst = 6s` → Ayşe'ye +6s; aynı task'ta TESTER olarak atanır, `effortTester = 4s` → Ayşe'ye +4s → **toplam +10s**

**Kapasite hesabı (çok rollü kullanıcı):**

```
Kullanıcı Toplam Yük = Σ (atandığı tüm task'lardaki, assignedRole'e karşılık gelen efor)
Kapasite Kullanım % = (Kullanıcı Toplam Yük / capacityHours) × 100
```

> **Açık soru:** Bir task'ta birden fazla developer varsa efor eşit mi bölünecek?

### 8.2 Sprint Metrikleri

| Metrik | Formül |
|--------|--------|
| Toplam Task Sayısı | Sprint'teki task count |
| Toplam Efor | Σ (dev + analist + tester efor) |
| Tamamlanan Task | status = DONE count |
| Tamamlanma % | DONE task / toplam task |
| Rol Bazlı Efor | Σ effortDeveloper, Σ effortAnalyst, Σ effortTester |

---

## 9. Kullanıcı Akışları

### 9.1 Sprint Planlama Akışı

```
1. Planlayıcı yeni sprint oluşturur
2. Takım üyelerinin kapasiteleri kontrol edilir / güncellenir
3. Backlog'dan task'lar sprint'e eklenir
4. Task'lara kullanıcılar atanır (çok rollü kullanıcıda atama rolü seçilir)
5. Rol bazlı eforlar girilir (atama rolüne karşılık gelen alanlar)
6. Kapasite panelinde aşım / boşluk kontrol edilir
7. Sprint ACTIVE durumuna alınır
8. Sprint sonunda COMPLETED yapılır
```

### 9.2 Task Yaşam Döngüsü

```
BACKLOG → TODO → IN_PROGRESS → IN_REVIEW → DONE
                ↘ BLOCKED ↗
```

---

## 10. Fonksiyonel Olmayan Gereksinimler

| ID | Gereksinim | Hedef |
|----|------------|-------|
| NFR-01 | Sayfa yüklenme | < 2 sn (100 task) |
| NFR-02 | Efor güncelleme | < 500 ms |
| NFR-03 | Eşzamanlı kullanıcı | En az 10 kullanıcı |
| NFR-04 | Responsive | Desktop öncelikli, tablet destekli |
| NFR-05 | Erişilebilirlik | Temel klavye navigasyonu |
| NFR-06 | Audit | Task durum ve efor değişiklik logu (Faz 2) |

---

## 11. Teknik Notlar (Öneri)

Proje skill dosyalarına göre:

| Katman | Teknoloji |
|--------|-----------|
| Backend | Java 21, Spring Boot 3.3.x, Maven |
| Veritabanı | H2 (dev), production DB TBD |
| Frontend | React, TypeScript, CSS (BEM) |
| API | REST, JSON |

> **Açık soru:** Tek repo (monolith + SPA) mi, ayrı frontend/backend repo mu?

---

## 12. MVP Ekran Listesi

| # | Ekran | Açıklama |
|---|-------|----------|
| 1 | Sprint Planlama | Ana board + kapasite paneli |
| 2 | Sprint Yönetimi | Sprint CRUD listesi |
| 3 | Task Detay | Modal veya ayrı sayfa |
| 4 | Kullanıcı Yönetimi | Kullanıcı CRUD + rol atama |

---

## 13. Açık Sorular (Detaylandırılacak)

Aşağıdaki maddeleri doldurduğunuzda doküman v1.0'a yükseltilebilir:

- [x] Bir kullanıcı birden fazla role sahip olabilir mi? → **Evet.** Min 1, max 3 rol; kombinasyonlar serbest (örn. sadece developer veya analist + tester)
- [ ] Yetki modeli (admin/planlayıcı/üye) gerekli mi?
- [ ] Efor birimi saat mi, story point mi, ikisi de mi?
- [ ] Sprint süresi sabit mi (2 hafta) yoksa değişken mi?
- [ ] Task atamasında birden fazla developer olunca efor nasıl bölünecek?
- [ ] Kapasite aşımında kayıt engellensin mi?
- [ ] Backlog sprint dışında ayrı mı tutulacak?
- [ ] Kimlik doğrulama / login gerekli mi (MVP'de)?
- [ ] Raporlama ihtiyacı var mı (burndown, velocity)?
- [ ] Entegrasyon ihtiyacı var mı (Jira, Teams vb.)?

---

## 14. Sonraki Adımlar

1. Bu dokümandaki açık soruların yanıtlanması
2. Wireframe / mockup onayı
3. API endpoint tasarımı
4. Veritabanı şema finalizasyonu
5. MVP geliştirme sprint'inin planlanması

---

## 15. Revizyon Geçmişi

| Versiyon | Tarih | Değişiklik | Yazar |
|----------|-------|------------|-------|
| 0.1 | 21.05.2026 | İlk taslak | — |
| 0.2 | 21.05.2026 | Çoklu rol modeli eklendi (min 1, max 3 rol; kapasite kişi bazında) | — |
