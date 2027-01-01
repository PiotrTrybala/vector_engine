package pl.piotrtrybala.database.engine;

import pl.piotrtrybala.Main;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

public class ContextFactory {
    public static SSLContext authenticatedContext(String protocol) throws GeneralSecurityException, IOException {
        SSLContext sslContext = SSLContext.getInstance(protocol);
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (InputStream keystoreFile =
                     Main.class.getClassLoader().getResourceAsStream("keystore.p12")) {
            if (keystoreFile == null) {
                throw new IOException("keystore.p12 not found on the classpath");
            }
            ks.load(keystoreFile, "password".toCharArray());
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, "password".toCharArray());
            sslContext.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
            return sslContext;
        }
    }
}
