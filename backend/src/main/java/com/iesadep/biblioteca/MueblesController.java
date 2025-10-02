
package com.iesadep.biblioteca;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/muebles")
public class MueblesController {
    @GetMapping public ResponseEntity<?> list() throws Exception{ Firestore db=FirestoreClient.getFirestore(); List<Map<String,Object>> res=new ArrayList<>(); for(DocumentSnapshot d: db.collection("muebles").get().get().getDocuments()){ Map<String,Object> m=new HashMap<>(); if(d.getData()!=null) m.putAll(d.getData()); m.put("id", d.getId()); res.add(m);} return ResponseEntity.ok(res); }
    @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,Object> body) throws Exception{ Firestore db=FirestoreClient.getFirestore(); db.collection("muebles").add(body).get(); return ResponseEntity.ok(Map.of("ok",true)); }
    @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable String id,@RequestBody Map<String,Object> body) throws Exception{ Firestore db=FirestoreClient.getFirestore(); db.collection("muebles").document(id).set(body).get(); return ResponseEntity.ok(Map.of("updated",id)); }
    @PostMapping("/import") public ResponseEntity<?> importBulk(@RequestBody List<Map<String,Object>> rows) throws Exception{ Firestore db=FirestoreClient.getFirestore(); for(Map<String,Object> r: rows) db.collection("muebles").add(r).get(); return ResponseEntity.ok(Map.of("imported", rows.size())); }
    @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable String id) throws Exception{ Firestore db=FirestoreClient.getFirestore(); db.collection("muebles").document(id).delete().get(); return ResponseEntity.ok(Map.of("deleted",id)); }
}
