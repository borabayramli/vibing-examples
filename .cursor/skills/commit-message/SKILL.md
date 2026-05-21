---
name: commit-message
description: Git commit mesajları oluşturur. Kullanıcı commit yapmak istediğinde, değişiklikleri analiz edip Türkçe commit mesajı önerir.
---

# Commit Mesajı Oluşturma

## Kullanım

Commit mesajı oluştururken:

1. `git diff --staged` ile staged değişiklikleri analiz et
2. Değişikliklerin amacını anla
3. Türkçe, açık ve öz bir mesaj oluştur

## Format

Commit mesajları şu yapıda olmalı:

```
[Kısa özet - maksimum 50 karakter]

[Opsiyonel: Detaylı açıklama - neden bu değişiklik yapıldı]
```

## Örnekler

**Örnek 1 - Basit değişiklik:**
```
Kullanıcı giriş formu eklendi
```

**Örnek 2 - Detaylı açıklama ile:**
```
Veritabanı bağlantı hatası düzeltildi

Timeout süresi 30 saniyeden 60 saniyeye çıkarıldı.
Yoğun saatlerde bağlantı kopması sorunu çözüldü.
```

**Örnek 3 - Birden fazla değişiklik:**
```
Profil sayfası güncellendi

- Avatar yükleme özelliği eklendi
- Şifre değiştirme formu düzenlendi
- Hata mesajları Türkçeleştirildi
```

## Kurallar

- Mesajlar Türkçe yazılmalı
- İlk satır 50 karakteri geçmemeli
- Fiiller geniş zaman veya geçmiş zaman olabilir (tutarlı ol)
- Teknik jargon yerine anlaşılır ifadeler tercih et
- "Düzeltildi", "Eklendi", "Güncellendi", "Kaldırıldı" gibi fiiller kullan
