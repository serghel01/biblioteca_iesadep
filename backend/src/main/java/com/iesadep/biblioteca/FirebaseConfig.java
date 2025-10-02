
package com.iesadep.biblioteca;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
@Configuration
public class FirebaseConfig {
    @PostConstruct
    public void init() throws Exception {
        String json = System.getenv("FIREBASE_CREDENTIALS_JSON");
        if (json == null || json.isEmpty()) {
            System.out.println("FIREBASE_CREDENTIALS_JSON not set");
            return;
        }
        InputStream serviceAccount = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        FirebaseOptions options = FirebaseOptions.builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
        if (FirebaseApp.getApps().isEmpty()) { FirebaseApp.initializeApp(options); System.out.println("Firebase initialized"); }
    }
}
