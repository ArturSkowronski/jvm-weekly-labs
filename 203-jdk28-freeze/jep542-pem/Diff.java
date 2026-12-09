import java.nio.file.*; import java.security.*;
public class Diff { public static void main(String[] a) throws Exception {
  PrivateKey p = PEMDecoder.of().decode(Files.readString(Path.of("key-openssl.pem")), PrivateKey.class);
  Files.writeString(Path.of("key-java.pem"), PEMEncoder.of().encodeToString(p));
  KeyPair kp = (KeyPair) PEMDecoder.of().decode(Files.readString(Path.of("key-openssl.pem")));
  Files.writeString(Path.of("keypair-java.pem"), PEMEncoder.of().encodeToString(kp));
}}
