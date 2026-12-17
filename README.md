<h1 align="center">🏧 ATM Simülasyonu</h1>

<p align="center">Giriş yapıp para yatırdığın, çektiğin ve bakiyeni gördüğün Java terminal programı.</p>

> Java'da nesne tabanlı programlamayı öğrenirken yaptığım bir proje. Gerçek bir bankayla bağlantısı yoktur.

## Neler yapar?

- Kullanıcı adı ve parola için 3 giriş hakkı verir.
- Günde en çok 7.500 TL çektirir. Limit tek işleme değil, o gün çekilen toplama uygulanır.
- Sıfır, eksi veya harfli tutarları ve bakiyeden fazla çekimi kabul etmez.

Bakiye ve günlük limit program açık kaldığı sürece tutulur, kapanınca sıfırlanır.

## Çalıştırma

Java 8 veya üstü yeterli, ek paket gerekmez.

```
javac -encoding UTF-8 *.java
java Atm
```

Deneme hesabı: kullanıcı adı `demo`, parola `1234`.

Testler:

```
java AtmTest
```

---

[Alaaddin Aksoy](https://github.com/alaaddin61)
