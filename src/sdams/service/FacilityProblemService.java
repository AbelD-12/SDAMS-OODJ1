package sdams.service;

import sdams.enums.ProblemStatus;
import sdams.model.FacilityProblem;
import sdams.util.IdGenerator;
import sdams.util.FileHandler;
import sdams.util.InvalidInputException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacilityProblemService
        extends BaseService<FacilityProblem> {

    @Override
    protected String getFileName() {
        return "data/facility_problems.txt";
    }

    @Override
    protected FacilityProblem parse(String line) {
        return FacilityProblem.fromFileString(line);
    }

    public void reportProblem(String instructorId,
                              String facilityName,
                              String description) {

        validateDetails(instructorId, facilityName, description);
        String id = IdGenerator.next("PRB", getFileName());
        FacilityProblem problem = new FacilityProblem(id, instructorId, facilityName.trim(),
                description.trim(), LocalDate.now(), ProblemStatus.REPORTED);
        List<String> lines = FileHandler.readLines(getFileName());
        lines.add(problem.toFileString());
        FileHandler.writeLines(getFileName(), lines);
    }

    private void validateDetails(String instructorId, String facilityName, String description) {
        if (instructorId == null || instructorId.isBlank() || facilityName == null || facilityName.isBlank()
                || description == null || description.isBlank()) {
            throw new InvalidInputException(
                    "Please fill in all fields.");
        }

        if (facilityName.contains("|")
                || description.contains("|")
                || facilityName.contains("\n")
                || facilityName.contains("\r")
                || description.contains("\n")
                || description.contains("\r")) {
            throw new InvalidInputException(
                    "Invalid characters in input.");
        }

    }

    public void revise(String instructorId, String problemId, String facilityName, String description) {
        FacilityProblem problem = requireEditable(instructorId, problemId);
        validateDetails(instructorId, facilityName, description);
        problem.setFacilityName(facilityName.trim());
        problem.setDescription(description.trim());
        update(problem);
    }

    public void remove(String instructorId, String problemId) {
        requireEditable(instructorId, problemId);
        delete(problemId);
    }

    private FacilityProblem requireEditable(String instructorId, String problemId) {
        FacilityProblem problem = getById(problemId);
        if (problem == null || !problem.getInstructorId().equals(instructorId)) {
            throw new InvalidInputException("Select one of your reports.");
        }
        if (problem.getStatus() != ProblemStatus.REPORTED) {
            throw new InvalidInputException("Only newly reported problems can be edited or deleted.");
        }
        return problem;
    }

    public List<FacilityProblem> getByInstructor(
            String instructorId) {

        List<FacilityProblem> results = new ArrayList<>();

        for (FacilityProblem problem : getAll()) {
            if (problem.getInstructorId().equals(instructorId)) {
                results.add(problem);
            }
        }

        return results;
    }

    public void updateStatus(String problemId, ProblemStatus status) {
        FacilityProblem problem = requireProblem(problemId);
        saveProgress(problem, status, problem.getRemarks());
    }

    public void updateProgress(String problemId, ProblemStatus status, String remarks) {
        saveProgress(requireProblem(problemId), status, remarks);
    }

    private void saveProgress(FacilityProblem problem, ProblemStatus status, String remarks) {
        problem.setStatus(status);
        problem.setRemarks(remarks);
        update(problem);
    }

    @Override
    public void update(FacilityProblem problem) {
        ProblemStatus current = requireProblem(problem.getId()).getStatus();
        ProblemStatus requested = problem.getStatus();
        if (requested == null || (requested != current && requested != nextStatus(current))) {
            throw new InvalidInputException("Status must progress from REPORTED to IN_PROGRESS to RESOLVED.");
        }

        String remarks = problem.getRemarks() == null ? "" : problem.getRemarks();
        if (remarks.contains("|") || remarks.contains("\n") || remarks.contains("\r")) {
            throw new InvalidInputException("Enter single-line remarks without the | character.");
        }
        if (requested == ProblemStatus.RESOLVED && remarks.isBlank()) {
            throw new InvalidInputException("Enter remarks before saving a resolved problem.");
        }
        problem.setRemarks(remarks.strip());
        super.update(problem);
    }

    public static ProblemStatus nextStatus(ProblemStatus status) {
        return switch (status) {
            case REPORTED -> ProblemStatus.IN_PROGRESS;
            case IN_PROGRESS -> ProblemStatus.RESOLVED;
            case RESOLVED -> null;
        };
    }

    private FacilityProblem requireProblem(String id) {
        FacilityProblem problem = getById(id);
        if (problem == null) {
            throw new InvalidInputException("Facility problem not found.");
        }
        return problem;
    }
}
