
package com.iesadep.biblioteca;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private Firestore db = FirestoreClient.getFirestore();

    @GetMapping
    public ResponseEntity<?> list() throws Exception {
        List<Map<String, Object>> res = new ArrayList<>();
        for (DocumentSnapshot d : db.collection("books").get().get().getDocuments()) {
            Map<String, Object> m = new HashMap<>();
            if (d.getData() != null) m.putAll(d.getData());
            m.put("id", d.getId());
            res.add(m);
        }
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) throws Exception {
        String isbn = String.valueOf(body.get("isbn"));
        String sede = String.valueOf(body.get("sede"));
        Long cantidadNueva = Long.parseLong(String.valueOf(body.getOrDefault("cantidad", "1")));

        ApiFuture<Void> txResult = db.runTransaction(transaction -> {
            Query query = db.collection("books")
                    .whereEqualTo("isbn", isbn)
                    .whereEqualTo("sede", sede);

            List<QueryDocumentSnapshot> docs = query.get().get().getDocuments();

            if (!docs.isEmpty()) {
                DocumentSnapshot doc = docs.get(0);
                Long cantidadActual = Long.parseLong(String.valueOf(doc.get("cantidad")));
                Long nuevaCantidad = cantidadActual + cantidadNueva;
                transaction.update(doc.getReference(), "cantidad", nuevaCantidad);
            } else {
                Map<String, Object> nuevo = new HashMap<>(body);
                transaction.set(db.collection("books").document(), nuevo);
            }
            return null;
        });

        txResult.get();
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Map<String, Object> body) throws Exception {
        db.collection("books").document(id).set(body).get();
        return ResponseEntity.ok(Map.of("updated", id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) throws Exception {
        db.collection("books").document(id).delete().get();
        return ResponseEntity.ok(Map.of("deleted", id));
    }
}
