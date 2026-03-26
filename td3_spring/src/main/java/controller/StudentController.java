package controller;

import exception.BadRequestException;
import model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.StudentService;
import validator.StudentValidator;

import java.util.List;

@RestController
public class StudentController {

    private final StudentService studentService;
    private final StudentValidator studentValidator;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
        this.studentValidator = new StudentValidator();
    }

    @PostMapping("/students")
    public ResponseEntity<?> createStudents(@RequestBody List<Student> newStudents) {
        try {
            studentValidator.validate(newStudents);

            List<Student> allStudents = studentService.addStudents(newStudents);

            return ResponseEntity
                    .status(HttpStatus.CREATED)            // 201
                    .header("Content-Type", "application/json")
                    .body(allStudents);

        } catch (BadRequestException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .header("Content-Type", "text/plain")
                    .body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("Content-Type", "text/plain")
                    .body("An internal server error occurred: " + e.getMessage());
        }
    }
    @GetMapping("/students")
    public ResponseEntity<?> getStudents(
            @RequestHeader(value = "Accept", required = false) String acceptHeader) {
        try {
            if (acceptHeader == null || acceptHeader.isBlank()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .header("Content-Type", "text/plain")
                        .body("Header 'Accept' is required");
            }

            List<Student> students = studentService.getAllStudents();

            if (acceptHeader.equals("application/json")) {
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .header("Content-Type", "application/json")
                        .body(students);

            } else if (acceptHeader.equals("text/plain")) {
                StringBuilder sb = new StringBuilder();
                for (Student s : students) {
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
                return ResponseEntity
                        .status(HttpStatus.NOT_IMPLEMENTED)
                        .header("Content-Type", "text/plain")
                        .body("Accept header value '" + acceptHeader + "' is not supported. Use 'text/plain' or 'application/json'");
            }

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("Content-Type", "text/plain")
                    .body("An internal server error occurred: " + e.getMessage());
        }
    }
}