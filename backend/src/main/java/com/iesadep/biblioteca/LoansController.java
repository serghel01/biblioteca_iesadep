
package com.iesadep.biblioteca;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/loans")
public class LoansController {

    private Firestore db = FirestoreClient.getFirestore();

    @GetMapping
    public ResponseEntity<?> list() throws Exception {
        List<Map<String, Object>> res = new ArrayList<>();
        for (DocumentSnapshot d : db.collection("loans").get().get().getDocuments()) {
            Map<String, Object> m = new HashMap<>();
            if (d.getData() != null) m.putAll(d.getData());
            m.put("id", d.getId());
            res.add(m);
        }
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) throws Exception {
        String libroId = String.valueOf(body.get("libroId"));
        Long cantidadSolicitada = 1L;

        ApiFuture<Void> txResult = db.runTransaction(transaction -> {
            DocumentReference bookRef = db.collection("books").document(libroId);
            DocumentSnapshot snapshot = transaction.get(bookRef).get();

            if (!snapshot.exists()) {
                throw new RuntimeException("Libro no encontrado");
            }

            Long cantidadActual = Long.parseLong(String.valueOf(snapshot.get("cantidad")));
            if (cantidadActual < cantidadSolicitada) {
                throw new RuntimeException("No hay ejemplares disponibles");
            }

            transaction.update(bookRef, "cantidad", cantidadActual - cantidadSolicitada);

            body.put("devuelto", false);
            transaction.set(db.collection("loans").document(), body);

            return null;
        });

        txResult.get();
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<?> markReturn(@PathVariable String id) throws Exception {
        ApiFuture<Void> txResult = db.runTransaction(transaction -> {
            DocumentReference loanRef = db.collection("loans").document(id);
            DocumentSnapshot loanSnap = transaction.get(loanRef).get();

            if (!loanSnap.exists()) throw new RuntimeException("Préstamo no encontrado");
            if (Boolean.TRUE.equals(loanSnap.getBoolean("devuelto"))) return null;

            transaction.update(loanRef, "devuelto", true);

            String libroId = String.valueOf(loanSnap.get("libroId"));
            DocumentReference bookRef = db.collection("books").document(libroId);
            DocumentSnapshot bookSnap = transaction.get(bookRef).get();

            if (bookSnap.exists()) {
                Long cantidadActual = Long.parseLong(String.valueOf(bookSnap.get("cantidad")));
                transaction.update(bookRef, "cantidad", cantidadActual + 1);
            }

            return null;
        });

        txResult.get();
        return ResponseEntity.ok(Map.of("returned", id));
    }
}
