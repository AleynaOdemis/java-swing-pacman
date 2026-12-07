# Pacman

Java Swing ile yazılmış bir Pacman oyunu.

## Özellikler

- Üç harita boyutu: küçük (20×15), orta (30×20), büyük (40×25)
- Her biri ayrı thread'de hareket eden hayaletler
- Rastgele güçlendirmeler (power-up)
- Kaydedilen yüksek skor listesi
- Müzik ve ses efektleri

## Gereksinimler

- JDK 14 veya üzeri

## Çalıştırma

Komutları projenin ana klasöründe çalıştırın. Oyun, `assets/` klasörünü bulunduğunuz klasöre göre arar.

```
javac -encoding UTF-8 -d out src/*.java
```

```
java -cp out GameLauncher
```

**IntelliJ IDEA ile:** projeyi açın, `src` klasörünü *Mark Directory as → Sources Root* olarak işaretleyin ve `GameLauncher` sınıfını çalıştırın.

## Kontroller

| Tuş | İşlev |
| --- | --- |
| Ok tuşları | Pacman'i yönlendirir |
| E | Skor kaydetme penceresini açar |

## Kurallar

Oyuna 3 canla başlarsınız. Haritadaki tüm noktaları yerseniz kazanırsınız, canlarınız biterse kaybedersiniz.

- Nokta: 10 puan
- Yenebilir durumdaki hayalet: 200 puan; art arda yedikçe değeri artar (200, 400, 600…)

## Güçlendirmeler

Hayaletler oyun sırasında zaman zaman güçlendirme bırakır.

| Güçlendirme | Etkisi |
| --- | --- |
| Hayalet yeme | Hayaletler 10 saniye boyunca yenebilir olur |
| Hız | Pacman 5 saniye boyunca hızlanır |
| Can | Bir can ekler |
| Yavaşlatma | Hayaletler 5 saniye boyunca yavaşlar |
| Dondurma | Hayaletler 5 saniye boyunca durur |
| Skor çarpanı | 10 saniye boyunca puanlar ikiye katlanır |

## Proje yapısı

```
assets/   haritalar, görseller ve sesler
src/      Java kaynak kodu
```
