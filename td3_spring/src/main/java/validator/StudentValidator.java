package validator;

import exception.BadRequestException;
import model.Student;
import java.util.List;

public class StudentValidator {

    public void validate(List<Student> students) {
        for (Student student : students) {
            if (student.reference() == null || student.reference().isBlank()) {
                throw new BadRequestException("Student.reference cannot be null or blank");
            }
            if (student.firstName() == null || student.firstName().isBlank()) {
                throw new BadRequestException("Student.firstName cannot be null or blank");
            }
            if (student.lastName() == null || student.lastName().isBlank()) {
                throw new BadRequestException("Student.lastName cannot be null or blank");
            }
        }
    }
}