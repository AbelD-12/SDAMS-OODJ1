package sdams.service;

import sdams.enums.AttendanceStatus;
import sdams.enums.Discipline;
import sdams.enums.ClassStatus;
import sdams.model.Attendance;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AttendanceService extends BaseService<Attendance> {

    private final BookingService bookingService;
    private final ClassService classService;
    private final UserService userService;

    public AttendanceService() {
        bookingService = new BookingService();
        classService = new ClassService();
        userService = new UserService();
    }

    @Override
    protected String getFileName() {
        return "data/attendance.txt";
    }

    @Override
    protected Attendance parse(String line) {
        return Attendance.fromFileString(line);
    }

    /**
     * Records attendance for a student.
     * If the student already has an attendance record for the class,
     * the existing record is updated instead.
     */
    public void record(String classId, String studentId, AttendanceStatus status) {

        ClassSession classSession = classService.getById(classId);

        if (classSession == null) {
            throw new IllegalArgumentException("Class not found.");
        }

        if (classSession.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Attendance cannot be recorded before the class date."
            );
        }

        List<String> registeredStudents =
                bookingService.getRegisteredStudentIds(classId);

        if (!registeredStudents.contains(studentId)) {
            throw new IllegalArgumentException(
                    "Student is not registered and paid for this class."
            );
        }

        for (Attendance attendance : getAll()) {

            if (attendance.getClassId().equals(classId)
                    && attendance.getStudentId().equals(studentId)) {

                attendance.setStatus(status);
                attendance.setDate(classSession.getDate());

                super.update(attendance);
                return;
            }
        }

        String attendanceId =
                IdGenerator.next("ATD", getFileName());

        Attendance attendance = new Attendance(
                attendanceId,
                classId,
                studentId,
                status,
                classSession.getDate()
        );

        super.add(attendance);
    }

    /**
     * Updates an existing attendance record.
     */
    public void update(String attendanceId, AttendanceStatus status) {

        Attendance attendance = getById(attendanceId);

        if (attendance == null) {
            throw new IllegalArgumentException(
                    "Attendance record not found."
            );
        }

        attendance.setStatus(status);

        super.update(attendance);
    }

    /**
     * Returns true when the student attended the class.
     * PRESENT and LATE count as attendance.
     */
    public boolean hasAttended(String studentId, String classId) {

        for (Attendance attendance : getAll()) {

            if (attendance.getStudentId().equals(studentId)
                    && attendance.getClassId().equals(classId)) {

                return attendance.getStatus() == AttendanceStatus.PRESENT
                        || attendance.getStatus() == AttendanceStatus.LATE;
            }
        }

        return false;
    }

    /**
     * Returns all attendance records for a class.
     */
    public List<Attendance> getByClass(String classId) {

        List<Attendance> result = new ArrayList<>();

        for (Attendance attendance : getAll()) {

            if (attendance.getClassId().equals(classId)) {
                result.add(attendance);
            }
        }

        return result;
    }

    /**
     * Searches attendance records using student, class, instructor,
     * discipline and date filters.
     *
     * Empty/null filters are ignored.
     */
    public List<Attendance> search(
            String student,
            String classId,
            String instructor,
            Discipline discipline,
            LocalDate date) {

        List<Attendance> result = new ArrayList<>();

        String studentKeyword =
                student == null ? "" : student.trim().toLowerCase();

        String classKeyword =
                classId == null ? "" : classId.trim().toLowerCase();

        String instructorKeyword =
                instructor == null ? "" : instructor.trim().toLowerCase();

        for (Attendance attendance : getAll()) {

            boolean matches = true;

            // Student filter
            if (!studentKeyword.isEmpty()) {

                User studentUser =
                        userService.getById(attendance.getStudentId());

                boolean studentMatches =
                        attendance.getStudentId()
                                .toLowerCase()
                                .contains(studentKeyword);

                if (studentUser != null) {
                    studentMatches = studentMatches
                            || studentUser.getName()
                            .toLowerCase()
                            .contains(studentKeyword);
                }

                if (!studentMatches) {
                    matches = false;
                }
            }

            // Class filter
            if (!classKeyword.isEmpty()
                    && !attendance.getClassId()
                    .toLowerCase()
                    .contains(classKeyword)) {

                matches = false;
            }

            ClassSession classSession =
                    classService.getById(attendance.getClassId());

            // Instructor and discipline filters
            if (classSession == null) {
                continue;
            }

            if (!instructorKeyword.isEmpty()) {

                User instructorUser =
                        userService.getById(classSession.getInstructorId());

                boolean instructorMatches =
                        classSession.getInstructorId()
                                .toLowerCase()
                                .contains(instructorKeyword);

                if (instructorUser != null) {
                    instructorMatches = instructorMatches
                            || instructorUser.getName()
                            .toLowerCase()
                            .contains(instructorKeyword);
                }

                if (!instructorMatches) {
                    matches = false;
                }
            }

            if (discipline != null
                    && classSession.getDiscipline() != discipline) {

                matches = false;
            }

            // Date filter
            if (date != null
                    && !attendance.getDate().equals(date)) {

                matches = false;
            }

            if (matches) {
                result.add(attendance);
            }
        }

        return result;
    }

    /**
     * Returns attendance totals grouped by student.
     *
     * Array positions:
     * 0 = PRESENT
     * 1 = ABSENT
     * 2 = LATE
     */
    public Map<String, int[]> summaryByStudent() {

        Map<String, int[]> summary = new LinkedHashMap<>();

        for (Attendance attendance : getAll()) {

            int[] counts =
                    summary.computeIfAbsent(
                            attendance.getStudentId(),
                            key -> new int[3]
                    );

            addStatusCount(counts, attendance.getStatus());
        }

        return summary;
    }

    /**
     * Returns attendance totals grouped by class.
     *
     * Array positions:
     * 0 = PRESENT
     * 1 = ABSENT
     * 2 = LATE
     */
    public Map<String, int[]> summaryByClass() {

        Map<String, int[]> summary = new LinkedHashMap<>();

        for (Attendance attendance : getAll()) {

            int[] counts =
                    summary.computeIfAbsent(
                            attendance.getClassId(),
                            key -> new int[3]
                    );

            addStatusCount(counts, attendance.getStatus());
        }

        return summary;
    }

    private void addStatusCount(
            int[] counts,
            AttendanceStatus status) {

        if (status == AttendanceStatus.PRESENT) {
            counts[0]++;
        } else if (status == AttendanceStatus.ABSENT) {
            counts[1]++;
        } else if (status == AttendanceStatus.LATE) {
            counts[2]++;
        }
    }
}