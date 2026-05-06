# Petstore API Automation

REST Assured (Java) ile yazılmış Petstore API test otomasyon projesi.

## Proje Yapısı

```
petstore-api-automation/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── base/
│   │   │   │   └── BaseService.java        # REST Assured temel konfigürasyon
│   │   │   ├── config/
│   │   │   │   └── Config.java             # config.properties yükleyici
│   │   │   ├── models/
│   │   │   │   ├── Pet.java                # Pet veri modeli
│   │   │   │   ├── Order.java              # Order veri modeli
│   │   │   │   └── User.java               # User veri modeli
│   │   │   └── services/
│   │   │       ├── PetService.java         # /pet endpoint metodları
│   │   │       ├── StoreService.java       # /store endpoint metodları
│   │   │       └── UserService.java        # /user endpoint metodları
│   │   └── resources/
│   │       ├── config.properties           # API konfigürasyonu (git'e eklenmez)
│   │       ├── config.example.properties   # Örnek konfigürasyon
│   │       └── logback.xml                 # Log konfigürasyonu
│   └── test/
│       ├── java/
│       │   └── tests/
│       │       ├── PetTest.java            # Pet CRUD testleri
│       │       ├── StoreTest.java          # Store/Order CRUD testleri
│       │       └── UserTest.java           # User CRUD testleri
│       └── resources/
│           └── schemas/
│               ├── pet-schema.json         # Pet response schema
│               ├── order-schema.json       # Order response schema
│               └── user-schema.json        # User response schema
├── testng.xml                              # Test suite konfigürasyonu
├── pom.xml                                 # Maven bağımlılıkları
└── .gitignore
```

## Kurulum

### Gereksinimler
- Java 11+
- Maven 3.8+

### Konfigürasyon

```bash
cp src/main/resources/config.example.properties src/main/resources/config.properties
```

`config.properties` içeriği:
```properties
base.url=https://petstore.swagger.io/v2
connection.timeout=10000
read.timeout=10000
log.level=ALL
```

> **Not:** Petstore API herhangi bir API key veya token gerektirmez. Eğer authentication gerektiren bir API test edilecekse buraya `api.key` ve `api.token` alanları eklenebilir.

## Testleri Çalıştırma

```bash
# Tüm testleri çalıştır
mvn clean test

# Sadece Pet testlerini çalıştır
mvn clean test -Dtest=PetTest

# Sadece Store testlerini çalıştır
mvn clean test -Dtest=StoreTest

# Sadece User testlerini çalıştır
mvn clean test -Dtest=UserTest
```

## Allure Raporu

```bash
# Testleri çalıştır ve rapor oluştur
mvn clean test
mvn allure:report

# Raporu tarayıcıda aç
mvn allure:serve
```

## Test Senaryoları

### Pet Testleri (13 senaryo)
| # | Senaryo | Tip |
|---|---------|-----|
| 1 | Geçerli pet ekleme (POST /pet) | Pozitif |
| 2 | ID ile pet getirme (GET /pet/{id}) | Pozitif |
| 3 | Statüse göre pet arama - available | Pozitif |
| 4 | Statüse göre pet arama - pending | Pozitif |
| 5 | Pet güncelleme (PUT /pet) | Pozitif |
| 6 | Form data ile pet güncelleme | Pozitif |
| 7 | Var olmayan ID ile pet getirme → 404 | Negatif |
| 8 | Geçersiz (negatif) ID ile pet getirme | Negatif |
| 9 | Boş body ile pet ekleme | Negatif |
| 10 | Pet silme (DELETE /pet/{id}) | Pozitif |
| 11 | Var olmayan pet silme → 404 | Negatif |
| 12 | Geçersiz statüs ile pet arama | Negatif |
| 13 | Var olmayan pet güncelleme → 404 | Negatif |

### Store Testleri (8 senaryo)
| # | Senaryo | Tip |
|---|---------|-----|
| 1 | Sipariş oluşturma (POST /store/order) | Pozitif |
| 2 | ID ile sipariş getirme | Pozitif |
| 3 | Envanter getirme (GET /store/inventory) | Pozitif |
| 4 | Sipariş silme | Pozitif |
| 5 | Var olmayan sipariş getirme → 404 | Negatif |
| 6 | Aralık dışı ID ile sipariş getirme | Negatif |
| 7 | Var olmayan sipariş silme → 404 | Negatif |
| 8 | Geçersiz statüs ile sipariş oluşturma | Negatif |

### User Testleri (10 senaryo)
| # | Senaryo | Tip |
|---|---------|-----|
| 1 | Kullanıcı oluşturma (POST /user) | Pozitif |
| 2 | Username ile kullanıcı getirme | Pozitif |
| 3 | Geçerli kimlik bilgileriyle giriş | Pozitif |
| 4 | Kullanıcı güncelleme (PUT /user/{username}) | Pozitif |
| 5 | Çıkış (GET /user/logout) | Pozitif |
| 6 | Var olmayan kullanıcı getirme → 404 | Negatif |
| 7 | Geçersiz kimlik bilgileriyle giriş | Negatif |
| 8 | Var olmayan kullanıcı silme → 404 | Negatif |
| 9 | Kullanıcı silme | Pozitif |
| 10 | Boş username ile kullanıcı oluşturma | Negatif |

## Kullanılan Teknolojiler

- **Java 11** - Programlama dili
- **REST Assured 5.3.2** - API test framework
- **TestNG 7.8** - Test framework
- **Jackson 2.15** - JSON serializasyon/deserializasyon
- **Allure 2.24** - Test raporlama
- **Logback** - Loglama
- **JSON Schema Validator** - Response schema doğrulama