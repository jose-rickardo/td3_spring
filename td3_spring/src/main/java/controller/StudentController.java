package controller;

import model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class StudentController {

    List<Student> studentsInMemory = new ArrayList<>();

    // A.b) POST /students
    @PostMapping("/students")
    public ResponseEntity<?> createStudents(
            @RequestBody List<Student> newStudents) {
        try {

            studentsInMemory.addAll(newStudents);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header("Content-Type", "application/json")
                    .body(studentsInMemory);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("Content-Type", "text/plain")
                    .body("Internal server error: " + e.getMessage());
        }
    }

    // A.c) GET /students
    @GetMapping("/students")
    public ResponseEntity<?> getStudents(
            @RequestHeader(value = "Accept", required = false) String acceptHeader) {
        try {

            // Accept absent → 400
            if (acceptHeader == null || acceptHeader.isBlank()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .header("Content-Type", "text/plain")
                        .body("Header 'Accept' is required");
            }

            if (acceptHeader.equals("application/json")) {
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .header("Content-Type", "application/json")
                        .body(studentsInMemory);

            } else if (acceptHeader.equals("text/plain")) {
                StringBuilder sb = new StringBuilder();
                for (Student s : studentsInMemory) {
                    sb.append(s.reference())
                            .append(" - ")
                            .append(s.firstName())
                            .append(" ")
                            .append(s.lastName())
                            .append("\n");
                }
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .header("Content-Type", "text/plain")
                        .body(sb.toString());

            } else {
                // Valeur non supportée → 501
                return ResponseEntity
                        .status(HttpStatus.NOT_IMPLEMENTED)
                        .header("Content-Type", "text/plain")
                        .body("Accept value '" + acceptHeader + "' is not supported. "
                                + "Use 'text/plain' or 'application/json'");
            }

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("Content-Type", "text/plain")
                    .body("Internal server error: " + e.getMessage());
        }
    }
}