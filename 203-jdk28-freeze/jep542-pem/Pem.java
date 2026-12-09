import java.nio.file.*;
import java.security.*;
import java.security.cert.X509Certificate;

public class Pem {
    public static void main(String[] args) throws Exception {
        System.out.println(Runtime.version());
        var dec = PEMDecoder.of();

        // 1. Klucz prywatny z openssl (PKCS#8), jedna linijka
        PrivateKey priv = dec.decode(Files.readString(Path.of("key-openssl.pem")), PrivateKey.class);
        System.out.println("private: " + priv.getAlgorithm() + " " + priv.getFormat());

        // 2. Bez podanej klasy: co dostajemy?
        BinaryEncodable any = dec.decode(Files.readString(Path.of("key-openssl.pem")));
        System.out.println("decode() bez klasy: " + any.getClass().getName());

        // 3. Certyfikat X.509
        var cert = dec.decode(Files.readString(Path.of("cert-openssl.pem")), X509Certificate.class);
        System.out.println("cert: " + cert.getSubjectX500Principal());

        // 4. Klucz publiczny i podpis, żeby sprawdzić, że para działa
        PublicKey pub = dec.decode(Files.readString(Path.of("pub-openssl.pem")), PublicKey.class);
        var s = Signature.getInstance("SHA256withECDSA");
        s.initSign(priv); s.update("jvm".getBytes()); byte[] sig = s.sign();
        s.initVerify(pub); s.update("jvm".getBytes());
        System.out.println("podpis openssl-key -> weryfikacja: " + s.verify(sig));

        // 5. Zapis do PEM i porównanie z plikiem openssl
        String ours = PEMEncoder.of().encodeToString(priv);
        System.out.println("encode == plik openssl: " + ours.strip().equals(Files.readString(Path.of("key-openssl.pem")).strip()));
        System.out.println(ours.lines().findFirst().orElse(""));

        // 6. Szyfrowany klucz prywatny i odczyt z hasłem
        String enc = PEMEncoder.of().withEncryption("lab-only".toCharArray()).encodeToString(priv);
        System.out.println(enc.lines().findFirst().orElse(""));
        PrivateKey back = PEMDecoder.of().withDecryption("lab-only".toCharArray()).decode(enc, PrivateKey.class);
        System.out.println("odszyfrowany == oryginał: " + java.util.Arrays.equals(back.getEncoded(), priv.getEncoded()));

        // 7. Śmieci przed nagłówkiem (np. komentarz w pliku)
        String withJunk = "# wygenerowane w labie\n" + Files.readString(Path.of("cert-openssl.pem"));
        var pemObj = dec.decode(withJunk);
        System.out.println("z komentarzem przed nagłówkiem: " + pemObj.getClass().getSimpleName());

        // 8. Zły typ
        try { dec.decode(Files.readString(Path.of("cert-openssl.pem")), PrivateKey.class); }
        catch (Exception e) { System.out.println("cert jako PrivateKey: " + e.getClass().getSimpleName() + ": " + e.getMessage()); }
    }
}
