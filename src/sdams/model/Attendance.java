package sdams.model;

import sdams.enums.AttendanceStatus;
import sdams.util.Storable;

import java.time.LocalDate;

public class Attendance implements Storable {

    private String attendanceId;
    private String classId;
    private String studentId;
    private AttendanceStatus status;
    private LocalDate date;

    public Attendance(String attendanceId,
                      String classId,
                      String studentId,
                      AttendanceStatus status,
                      LocalDate date) {
        this.attendanceId = attendanceId;
        this.classId = classId;
        this.studentId = studentId;
        this.status = status;
        this.date = date;
    }

    @Override
    public String getId() {
        return attendanceId;
    }

    public String getAttendanceId() {
        return attendanceId;
    }

    public String getClassId() {
        return classId;
    }

    public String getStudentId() {
        return studentId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toFileString() {
        return attendanceId + "|"
                + classId + "|"
                + studentId + "|"
                + status.name() + "|"
                + date;
    }

    public static Attendance fromFileString(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 5) {
            throw new IllegalArgumentException(
                    "Invalid attendance record: " + line
            );
        }

        return new Attendance(
                parts[0],
                parts[1],
                parts[2],
                AttendanceStatus.valueOf(parts[3]),
                LocalDate.parse(parts[4])
        );
    }

    @Override
    public String toString() {
        return toFileString();
    }
}