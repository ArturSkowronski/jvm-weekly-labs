import java.nio.file.*;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

// Tak to się robiło do tej pory (bez bibliotek)
public class OldWay {
    public static void main(String[] args) throws Exception {
        String pem = Files.readString(Path.of("key-openssl.pem"));
        String b64 = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(b64);
        PrivateKey key = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(der));
        System.out.println("old way: " + key.getAlgorithm());
    }
}
