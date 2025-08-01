import java.io.*;
import java.net.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class RickMortyKarakterYonetimi {
    private static final String DOSYA_ADI = "karakterler.txt";
    private static final String LOG_DOSYA = "log.txt";
    private static final String FAVORI_DOSYA = "favori_karakterler.txt";
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("=== Rick and Morty Karakter Yönetim Sistemi ===");
        System.out.println("Wubba Lubba Dub Dub!");
        
        while (true) {
            anaMenuGoster();
            int secim = scanner.nextInt();
            scanner.nextLine(); // Buffer temizle
            
            switch (secim) {
                case 1:
                    veriCek();
                    break;
                case 2:
                    listeleMenu();
                    break;
                case 3:
                    guncelleMenu();
                    break;
                case 4:
                    silMenu();
                    break;
                case 5:
                    favoriEkle();
                    break;
                case 6:
                    favorileriListele();
                    break;
                case 7:
                    favoriSil();
                    break;
                case 8:
                    istatistikleriGoster();
                    break;
                case 9:
                    logKayitlariniGoster();
                    break;
                case 10:
                    System.out.println("Güle güle! Peace among worlds!");
                    return;
                default:
                    System.out.println("Geçersiz seçim! Rick'in portalgunu bozma...");
            }
        }
    }
    
    private static void anaMenuGoster() {
        System.out.println("\n=== ANA MENÜ ===");
        System.out.println("1. Veri Çek (API'den karakterleri getir)");
        System.out.println("2. Listele");
        System.out.println("3. Güncelle");
        System.out.println("4. Sil");
        System.out.println("5. Favori Karakter Ekle");
        System.out.println("6. Favori Karakterleri Listele");
        System.out.println("7. Favori Karakter Sil");
        System.out.println("8. İstatistikleri Göster");
        System.out.println("9. Log Kayıtlarını Göster");
        System.out.println("10. Çıkış");
        System.out.print("Lütfen seçim yapınız: ");
    }
    
    private static void veriCek() {
        System.out.println("\n=== VERİ ÇEKME ===");
        try {
            String url = "https://rickandmortyapi.com/api/character";
            String jsonVeri = urldenVeriCek(url);
            
            if (jsonVeri == null) {
                logYaz("API'den veri çekilemedi");
                return;
            }
            
            karakterleriParseleVeYaz(jsonVeri);
            System.out.println("Karakterler başarıyla çekildi ve dosyaya yazıldı!");
            logYaz("Karakterler başarıyla API'den çekildi");
            
        } catch (Exception e) {
            System.out.println("Hata: " + e.getMessage());
            logYaz("Veri çekme hatası: " + e.getMessage());
        }
    }
    
    private static String urldenVeriCek(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
            );
            
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            return response.toString();
            
        } catch (Exception e) {
            System.out.println("URL'den veri çekme hatası: " + e.getMessage());
            return null;
        }
    }
    
    private static void karakterleriParseleVeYaz(String jsonVeri) {
        try {
            FileWriter writer = new FileWriter(DOSYA_ADI);
            
            // JSON'dan results kısmını bul
            String resultsKismi = jsonVeri.substring(
                jsonVeri.indexOf("\"results\":[") + 11,
                jsonVeri.lastIndexOf("]}")
            );
            
            // Her karakteri ayır
            String[] karakterler = resultsKismi.split("\\},\\{");
            
            for (String karakter : karakterler) {
                // JSON temizliği
                karakter = karakter.replace("{", "").replace("}", "");
                
                // Veri çıkarma
                String id = jsonDegerCikar(karakter, "id");
                String name = jsonDegerCikar(karakter, "name");
                String status = jsonDegerCikar(karakter, "status");
                String species = jsonDegerCikar(karakter, "species");
                String gender = jsonDegerCikar(karakter, "gender");
                String origin = jsonDegerCikar(karakter, "origin");
                
                // Dosya formatı: ID;Name;Status;Species;Gender;Origin
                String satirVerisi = id + ";" + name + ";" + status + ";" + 
                                   species + ";" + gender + ";" + origin + "\n";
                writer.write(satirVerisi);
            }
            
            writer.close();
            
        } catch (Exception e) {
            System.out.println("Veri yazma hatası: " + e.getMessage());
        }
    }
    
    private static String jsonDegerCikar(String json, String anahtar) {
        try {
            String arananDesen = "\"" + anahtar + "\":";
            int baslangic = json.indexOf(arananDesen);
            if (baslangic == -1) return "Bilinmiyor";
            
            baslangic += arananDesen.length();
            
            // Değer string mi yoksa object mi?
            if (json.charAt(baslangic) == '"') {
                // String değer
                baslangic++; // Tırnağı atla
                int bitis = json.indexOf("\"", baslangic);
                return json.substring(baslangic, bitis);
            } else if (json.charAt(baslangic) == '{') {
                // Object değer (origin için)
                int bitis = json.indexOf("}", baslangic);
                String objectKismi = json.substring(baslangic + 1, bitis);
                return jsonDegerCikar(objectKismi, "name");
            } else {
                // Sayı değer
                int bitis = json.indexOf(",", baslangic);
                if (bitis == -1) bitis = json.length();
                return json.substring(baslangic, bitis);
            }
        } catch (Exception e) {
            return "Bilinmiyor";
        }
    }
    
    private static void listeleMenu() {
        System.out.println("\n=== LİSTELEME MENÜSÜ ===");
        System.out.println("1. Duruma göre listele (Alive/Dead/Unknown)");
        System.out.println("2. Türe göre listele (Human/Alien/vb.)");
        System.out.println("3. Tüm karakterleri listele");
        System.out.println("4. Ana menüye dön");
        System.out.print("Seçiminiz: ");
        
        int secim = scanner.nextInt();
        scanner.nextLine();
        
        switch (secim) {
            case 1:
                System.out.print("Durum girin (Alive/Dead/Unknown): ");
                String durum = scanner.nextLine();
                durumGoreListele(durum);
                break;
            case 2:
                System.out.print("Tür girin (Human/Alien/vb.): ");
                String tur = scanner.nextLine();
                turGoreListele(tur);
                break;
            case 3:
                tumKarakterleriListele();
                break;
            case 4:
                return;
        }
    }
    
    private static void durumGoreListele(String durum) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            boolean bulundu = false;
            
            System.out.println("\n=== " + durum.toUpperCase() + " KARAKTERLER ===");
            System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n", 
                            "ID", "Ad", "Durum", "Tür", "Cinsiyet", "Köken");
            System.out.println("=".repeat(90));
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[2].equalsIgnoreCase(durum)) {
                    System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    bulundu = true;
                }
            }
            
            if (!bulundu) {
                System.out.println("Bu durumda karakter bulunamadı!");
            }
            
            reader.close();
            
        } catch (Exception e) {
            System.out.println("Listeleme hatası: " + e.getMessage());
        }
    }
    
    private static void turGoreListele(String tur) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            boolean bulundu = false;
            
            System.out.println("\n=== " + tur.toUpperCase() + " TÜRÜNDEN KARAKTERLER ===");
            System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n", 
                            "ID", "Ad", "Durum", "Tür", "Cinsiyet", "Köken");
            System.out.println("=".repeat(90));
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[3].toLowerCase().contains(tur.toLowerCase())) {
                    System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    bulundu = true;
                }
            }
            
            if (!bulundu) {
                System.out.println("Bu türde karakter bulunamadı!");
            }
            
            reader.close();
            
        } catch (Exception e) {
            System.out.println("Listeleme hatası: " + e.getMessage());
        }
    }
    
    private static void tumKarakterleriListele() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            
            System.out.println("\n=== TÜM KARAKTERLER ===");
            System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n", 
                            "ID", "Ad", "Durum", "Tür", "Cinsiyet", "Köken");
            System.out.println("=".repeat(90));
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6) {
                    System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                }
            }
            
            reader.close();
            
        } catch (Exception e) {
            System.out.println("Listeleme hatası: " + e.getMessage());
        }
    }
    
    private static void guncelleMenu() {
        System.out.println("\n=== GÜNCELLEME MENÜSÜ ===");
        System.out.print("Güncellenecek karakterin adını girin: ");
        String karakterAdi = scanner.nextLine();
        
        karakterGuncelle(karakterAdi);
    }
    
    private static void karakterGuncelle(String arananAd) {
        try {
            List<String> satirlar = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            boolean bulundu = false;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[1].toLowerCase().contains(arananAd.toLowerCase())) {
                    System.out.println("\nBulunan karakter:");
                    System.out.printf("ID: %s, Ad: %s, Durum: %s, Tür: %s, Cinsiyet: %s, Köken: %s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    
                    System.out.print("Bu karakteri güncellemek istiyor musunuz? (e/h): ");
                    String cevap = scanner.nextLine();
                    
                    if (cevap.equalsIgnoreCase("e")) {
                        System.out.print("Yeni durum (Alive/Dead/Unknown): ");
                        String yeniDurum = scanner.nextLine();
                        
                        parts[2] = yeniDurum;
                        line = String.join(";", parts);
                        bulundu = true;
                        
                        System.out.println("Karakter güncellendi!");
                        logYaz("Karakter güncellendi: " + parts[1]);
                    }
                }
                satirlar.add(line);
            }
            reader.close();
            
            if (bulundu) {
                FileWriter writer = new FileWriter(DOSYA_ADI);
                for (String satir : satirlar) {
                    writer.write(satir + "\n");
                }
                writer.close();
            } else {
                System.out.println("Karakter bulunamadı!");
            }
            
        } catch (Exception e) {
            System.out.println("Güncelleme hatası: " + e.getMessage());
        }
    }
    
    private static void silMenu() {
        System.out.println("\n=== SİLME MENÜSÜ ===");
        System.out.print("Silinecek karakterin adını girin: ");
        String karakterAdi = scanner.nextLine();
        
        karakterSil(karakterAdi);
    }
    
    private static void karakterSil(String arananAd) {
        try {
            List<String> satirlar = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            boolean bulundu = false;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[1].toLowerCase().contains(arananAd.toLowerCase())) {
                    System.out.println("\nBulunan karakter:");
                    System.out.printf("ID: %s, Ad: %s, Durum: %s, Tür: %s, Cinsiyet: %s, Köken: %s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    
                    System.out.print("Bu karakteri silmek istiyor musunuz? (e/h): ");
                    String cevap = scanner.nextLine();
                    
                    if (cevap.equalsIgnoreCase("e")) {
                        bulundu = true;
                        System.out.println("Karakter silindi!");
                        logYaz("Karakter silindi: " + parts[1]);
                        continue; // Bu satırı ekleme
                    }
                }
                satirlar.add(line);
            }
            reader.close();
            
            if (bulundu) {
                FileWriter writer = new FileWriter(DOSYA_ADI);
                for (String satir : satirlar) {
                    writer.write(satir + "\n");
                }
                writer.close();
            } else {
                System.out.println("Karakter bulunamadı!");
            }
            
        } catch (Exception e) {
            System.out.println("Silme hatası: " + e.getMessage());
        }
    }
    
    private static void favoriEkle() {
        System.out.println("\n=== FAVORİ KARAKTER EKLEME ===");
        System.out.print("Favorilere eklenecek karakterin adını girin: ");
        String karakterAdi = scanner.nextLine();
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            boolean bulundu = false;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[1].toLowerCase().contains(karakterAdi.toLowerCase())) {
                    System.out.println("\nBulunan karakter:");
                    System.out.printf("ID: %s, Ad: %s, Durum: %s, Tür: %s%n",
                                    parts[0], parts[1], parts[2], parts[3]);
                    
                    System.out.print("Bu karakteri favorilere eklemek istiyor musunuz? (e/h): ");
                    String cevap = scanner.nextLine();
                    
                    if (cevap.equalsIgnoreCase("e")) {
                        FileWriter writer = new FileWriter(FAVORI_DOSYA, true);
                        writer.write(line + "\n");
                        writer.close();
                        
                        System.out.println("Karakter favorilere eklendi!");
                        logYaz("Favorilere eklendi: " + parts[1]);
                        bulundu = true;
                        break;
                    }
                }
            }
            reader.close();
            
            if (!bulundu) {
                System.out.println("Karakter bulunamadı!");
            }
            
        } catch (Exception e) {
            System.out.println("Favori ekleme hatası: " + e.getMessage());
        }
    }
    
    private static void favorileriListele() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(FAVORI_DOSYA));
            String line;
            
            System.out.println("\n=== FAVORİ KARAKTERLER ===");
            System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n", 
                            "ID", "Ad", "Durum", "Tür", "Cinsiyet", "Köken");
            System.out.println("=".repeat(90));
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6) {
                    System.out.printf("%-5s %-25s %-10s %-15s %-10s %-20s%n",
                                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                }
            }
            
            reader.close();
            
        } catch (FileNotFoundException e) {
            System.out.println("Henüz favori karakter eklenmemiş!");
        } catch (Exception e) {
            System.out.println("Favori listeleme hatası: " + e.getMessage());
        }
    }
    
    private static void favoriSil() {
        System.out.println("\n=== FAVORİ KARAKTER SİLME ===");
        System.out.print("Favorilerden silinecek karakterin adını girin: ");
        String karakterAdi = scanner.nextLine();
        
        try {
            List<String> satirlar = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new FileReader(FAVORI_DOSYA));
            String line;
            boolean bulundu = false;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6 && parts[1].toLowerCase().contains(karakterAdi.toLowerCase())) {
                    System.out.println("\nBulunan favori karakter:");
                    System.out.printf("ID: %s, Ad: %s, Durum: %s, Tür: %s%n",
                                    parts[0], parts[1], parts[2], parts[3]);
                    
                    System.out.print("Bu karakteri favorilerden silmek istiyor musunuz? (e/h): ");
                    String cevap = scanner.nextLine();
                    
                    if (cevap.equalsIgnoreCase("e")) {
                        bulundu = true;
                        System.out.println("Karakter favorilerden silindi!");
                        logYaz("Favorilerden silindi: " + parts[1]);
                        continue;
                    }
                }
                satirlar.add(line);
            }
            reader.close();
            
            if (bulundu) {
                FileWriter writer = new FileWriter(FAVORI_DOSYA);
                for (String satir : satirlar) {
                    writer.write(satir + "\n");
                }
                writer.close();
            } else {
                System.out.println("Favorilerde bu karakter bulunamadı!");
            }
            
        } catch (FileNotFoundException e) {
            System.out.println("Henüz favori karakter eklenmemiş!");
        } catch (Exception e) {
            System.out.println("Favori silme hatası: " + e.getMessage());
        }
    }
    
    private static void istatistikleriGoster() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI));
            String line;
            
            int toplamKarakter = 0;
            int yasayanlar = 0;
            int olenler = 0;
            int bilinmeyenler = 0;
            int insanlar = 0;
            int yabancilar = 0;
            
            System.out.println("\n=== İSTATİSTİKLER ===");
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 6) {
                    toplamKarakter++;
                    
                    // Durum istatistikleri
                    if (parts[2].equalsIgnoreCase("Alive")) {
                        yasayanlar++;
                    } else if (parts[2].equalsIgnoreCase("Dead")) {
                        olenler++;
                    } else {
                        bilinmeyenler++;
                    }
                    
                    // Tür istatistikleri
                    if (parts[3].equalsIgnoreCase("Human")) {
                        insanlar++;
                    } else {
                        yabancilar++;
                    }
                }
            }
            reader.close();
            
            System.out.println("Toplam Karakter: " + toplamKarakter);
            System.out.println("Yaşayan: " + yasayanlar + " (" + String.format("%.1f", (yasayanlar * 100.0 / toplamKarakter)) + "%)");
            System.out.println("Ölen: " + olenler + " (" + String.format("%.1f", (olenler * 100.0 / toplamKarakter)) + "%)");
            System.out.println("Bilinmeyen: " + bilinmeyenler + " (" + String.format("%.1f", (bilinmeyenler * 100.0 / toplamKarakter)) + "%)");
            System.out.println("İnsan: " + insanlar + " (" + String.format("%.1f", (insanlar * 100.0 / toplamKarakter)) + "%)");
            System.out.println("Yabancı: " + yabancilar + " (" + String.format("%.1f", (yabancilar * 100.0 / toplamKarakter)) + "%)");
            
        } catch (Exception e) {
            System.out.println("İstatistik hatası: " + e.getMessage());
        }
    }
    
    private static void logKayitlariniGoster() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(LOG_DOSYA));
            String line;
            
            System.out.println("\n=== LOG KAYITLARI ===");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            reader.close();
            
        } catch (FileNotFoundException e) {
            System.out.println("Henüz log kaydı oluşturulmamış!");
        } catch (Exception e) {
            System.out.println("Log okuma hatası: " + e.getMessage());
        }
    }
    
    private static void logYaz(String mesaj) {
        try {
            FileWriter writer = new FileWriter(LOG_DOSYA, true);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String zaman = sdf.format(new Date());
            writer.write("[" + zaman + "] " + mesaj + "\n");
            writer.close();
        } catch (Exception e) {
            System.out.println("Log yazma hatası: " + e.getMessage());
        }
    }
}