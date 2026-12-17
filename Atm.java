import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;

class Hesap {
	static final int GUNLUK_LIMIT = 7500;

	private final String kullaniciAdi;
	private final String parola;
	private long bakiye;
	private long bugunCekilen;
	private LocalDate sonCekimGunu;

	public Hesap(String kullaniciAdi, String parola, long bakiye) {
		this.kullaniciAdi = kullaniciAdi;
		this.parola = parola;
		this.bakiye = bakiye;
	}

	public boolean girisDogruMu(String kullaniciAdi, String parola) {
		return this.kullaniciAdi.equals(kullaniciAdi) && this.parola.equals(parola);
	}

	public long getBakiye() {
		return bakiye;
	}

	public void paraYatir(int tutar) {
		tutarKontrol(tutar);
		bakiye += tutar;
	}

	public void paraCek(int tutar, LocalDate bugun) {
		tutarKontrol(tutar);
		// Yeni günde limit sıfırlanır
		long cekilen = bugun.equals(sonCekimGunu) ? bugunCekilen : 0;
		if (cekilen + tutar > GUNLUK_LIMIT) {
			throw new IllegalArgumentException("Günlük çekim limiti " + GUNLUK_LIMIT
					+ " TL. Bugün çekebileceğiniz tutar: " + (GUNLUK_LIMIT - cekilen) + " TL");
		}
		if (tutar > bakiye) {
			throw new IllegalArgumentException("Yetersiz bakiye. Bakiyeniz: " + bakiye + " TL");
		}
		bakiye -= tutar;
		bugunCekilen = cekilen + tutar;
		sonCekimGunu = bugun;
	}

	private static void tutarKontrol(int tutar) {
		if (tutar <= 0) {
			throw new IllegalArgumentException("Tutar sıfırdan büyük olmalı.");
		}
	}
}

public class Atm {
	private static final int GIRIS_HAKKI = 3;
	private final Scanner scanner;

	public Atm(Scanner scanner) {
		this.scanner = scanner;
	}

	private String sor(String soru) {
		System.out.print(soru + ": ");
		return scanner.nextLine().trim();
	}

	private int tutarSor(String soru) {
		try {
			return Integer.parseInt(sor(soru));
		} catch (NumberFormatException hata) {
			throw new IllegalArgumentException("Tutarı tam sayı olarak girin. Örnek: 250");
		}
	}

	private boolean girisYap(Hesap hesap) {
		for (int kalan = GIRIS_HAKKI - 1; kalan >= 0; kalan--) {
			String kullaniciAdi = sor("Kullanıcı adı");
			String parola = sor("Parola");
			if (hesap.girisDogruMu(kullaniciAdi, parola)) {
				System.out.println("Giriş başarılı.");
				return true;
			}
			System.out.println("Giriş başarısız. Kalan giriş hakkı: " + kalan);
		}
		System.out.println("Giriş hakkınız bitti.");
		return false;
	}

	public void calis(Hesap hesap) {
		System.out.println("Bankamıza hoş geldiniz");
		System.out.println("*******************************");
		if (!girisYap(hesap)) {
			return;
		}
		while (true) {
			System.out.println("*******************************");
			System.out.println("1. Bakiye görüntüleme");
			System.out.println("2. Para yatırma");
			System.out.println("3. Para çekme");
			System.out.println("Çıkış için q");
			String islem = sor("İşlem seçiniz");
			try {
				switch (islem) {
				case "1":
					break;
				case "2":
					hesap.paraYatir(tutarSor("Yatırmak istediğiniz tutar"));
					break;
				case "3":
					hesap.paraCek(tutarSor("Çekmek istediğiniz tutar"), LocalDate.now());
					break;
				case "q":
				case "Q":
					System.out.println("Programdan çıkılıyor.");
					return;
				default:
					throw new IllegalArgumentException("Yanlış işlem seçtiniz.");
				}
				System.out.println("Bakiyeniz: " + hesap.getBakiye() + " TL");
			} catch (IllegalArgumentException hata) {
				System.out.println(hata.getMessage());
			}
		}
	}

	public static void main(String[] args) {
		// Deneme hesabı, gerçek bir hesap değildir
		try {
			new Atm(new Scanner(System.in)).calis(new Hesap("demo", "1234", 10000));
		} catch (NoSuchElementException girisBitti) {
			System.out.println("\nProgramdan çıkılıyor.");
		}
	}
}
