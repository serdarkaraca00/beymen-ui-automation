# Beymen UI Automation

Java 17 + **Maven** + **Selenium** + **JUnit 5** + **Log4J**.  
OOP ve **Page Object Pattern** kullanıldı.

## Senaryo (özet)
- beymen.com açılır, ana sayfa doğrulanır  
- Excel’den **şort** okunur → aranır → temizlenir  
- Excel’den **gömlek** okunur → aranır (**Enter**)  
- Sonuçlardan **rastgele ürün** seçilir  
- Ürün adı/fiyatı **txt** dosyasına yazılır  
- Sepete eklenir, **ürün sayfası fiyatı = sepet fiyatı** karşılaştırılır  
- Adet **2** yapılır ve doğrulanır  
- Ürün silinir, **sepet boş** doğrulanır
