import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Scanner;

public class AtmTest {
	static void kontrol(boolean dogru, String aciklama) {
		if (!dogru) {
			throw new AssertionError(aciklama);
		}
	}

	static void reddedilir(Runnable islem, String mesaj) {
		try {
			islem.run();
		} catch (IllegalArgumentException hata) {
			kontrol(hata.getMessage().contains(mesaj), "beklenmeyen mesaj: " + hata.getMessage());
			return;
		}
		throw new AssertionError("reddedilmeliydi: " + mesaj);
	}

	static String calistir(Hesap hesap, String girilenler) throws Exception {
		PrintStream ekran = System.out;
		ByteArrayOutputStream cikti = new ByteArrayOutputStream();
		System.setOut(new PrintStream(cikti, true, "UTF-8"));
		try {
			new Atm(new Scanner(girilenler)).calis(hesap);
		} finally {
			System.setOut(ekran);
		}
		return cikti.toString("UTF-8");
	}

	public static void main(String[] args) throws Exception {
		LocalDate bugun = LocalDate.of(2026, 1, 31);

		// Eksi veya sıfır tutar bakiyeyi değiştirmez
		Hesap hesap = new Hesap("demo", "1234", 10000);
		for (int tutar : new int[] {0, -500, Integer.MIN_VALUE}) {
			reddedilir(() -> hesap.paraCek(tutar, bugun), "sıfırdan büyük");
			reddedilir(() -> hesap.paraYatir(tutar), "sıfırdan büyük");
		}
		kontrol(hesap.getBakiye() == 10000, "bakiye değişmez");

		// Limit tek işleme değil, günün toplamına uygulanır
		hesap.paraCek(5000, bugun);
		reddedilir(() -> hesap.paraCek(2501, bugun), "çekebileceğiniz tutar: 2500");
		hesap.paraCek(2500, bugun);
		reddedilir(() -> hesap.paraCek(1, bugun), "çekebileceğiniz tutar: 0");
		kontrol(hesap.getBakiye() == 2500, "7500 çekildi");

		// Ertesi gün limit yenilenir, bakiyeden fazlası yine çekilemez
		reddedilir(() -> hesap.paraCek(2501, bugun.plusDays(1)), "Yetersiz bakiye");
		hesap.paraCek(2500, bugun.plusDays(1));
		kontrol(hesap.getBakiye() == 0, "bakiyenin tamamı çekilebilir");

		// Büyük yatırmalar taşma yapmaz
		hesap.paraYatir(Integer.MAX_VALUE);
		hesap.paraYatir(Integer.MAX_VALUE);
		kontrol(hesap.getBakiye() == 2L * Integer.MAX_VALUE, "taşma yok");

		// Üç yanlış girişte kapanır, üçüncü hakta doğru giriş kabul edilir
		String yanlis = "demo\nyanlis\n";
		kontrol(calistir(new Hesap("demo", "1234", 1), yanlis + yanlis + yanlis).contains("hakkınız bitti"), "üç hak");
		kontrol(calistir(new Hesap("demo", "1234", 1), yanlis + yanlis + "demo\n1234\nq\n").contains("Giriş başarılı"),
				"son hak");

		// Menüde hatalı giriş programı çökertmez
		Hesap menuHesabi = new Hesap("demo", "1234", 1000);
		String ekran = calistir(menuHesabi, "demo\n1234\n9\n2\nabc\n2\n99999999999\n2\n500\n3\n-5\n3\n200\n1\nq\n");
		kontrol(ekran.split("tam sayı olarak", -1).length - 1 == 2, "harf ve çok büyük sayı");
		kontrol(ekran.contains("Yanlış işlem"), "yanlış işlem");
		kontrol(menuHesabi.getBakiye() == 1300, "1000 + 500 - 200");

		System.out.println("Bütün testler geçti");
	}
}
