
package com.iesadep.biblioteca;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping public ResponseEntity<?> list() throws Exception{ Firestore db=FirestoreClient.getFirestore(); List<Map<String,Object>> res=new ArrayList<>(); for(DocumentSnapshot d: db.collection("users").get().get().getDocuments()){ Map<String,Object> m=new HashMap<>(); if(d.getData()!=null) m.putAll(d.getData()); m.put("id", d.getId()); res.add(m);} return ResponseEntity.ok(res); }
    @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,Object> body) throws Exception{ Firestore db=FirestoreClient.getFirestore(); String docId = String.valueOf(body.get("documento")); if(docId==null) db.collection("users").add(body).get(); else db.collection("users").document(docId).set(body).get(); return ResponseEntity.ok(Map.of("ok",true)); }
    @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable String id,@RequestBody Map<String,Object> body) throws Exception{ Firestore db=FirestoreClient.getFirestore(); db.collection("users").document(id).set(body).get(); return ResponseEntity.ok(Map.of("updated",id)); }
    @PostMapping("/import") public ResponseEntity<?> importBulk(@RequestBody List<Map<String,Object>> rows) throws Exception{ Firestore db=FirestoreClient.getFirestore(); for(Map<String,Object> r: rows){ String docId = String.valueOf(r.getOrDefault("Documento", r.get("documento"))); if(docId==null) db.collection("users").add(r).get(); else db.collection("users").document(docId).set(r).get(); } return ResponseEntity.ok(Map.of("imported", rows.size())); }
    @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable String id) throws Exception{ Firestore db=FirestoreClient.getFirestore(); db.collection("users").document(id).delete().get(); return ResponseEntity.ok(Map.of("deleted",id)); }
}
