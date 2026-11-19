package main.java.model;

// records a student's module attempt and optional mark.
public class ModuleRegistration {
    private int enrollmentId;
    private String moduleCode;
    private int year;
    private Integer mark;

    public ModuleRegistration() {}

    public ModuleRegistration(int enrollmentId, String moduleCode, int year, Integer mark) {
        this.enrollmentId = enrollmentId;
        this.moduleCode = moduleCode;
        this.year = year;
        this.mark = mark;
    }

    public int getEnrollmentId() {return enrollmentId;}
    public void setEnrollmentId(int enrollmentId) {this.enrollmentId = enrollmentId;}

    public String getModuleCode() {return moduleCode;}
    public void setModuleCode(String moduleCode) {this.moduleCode = moduleCode;}

    public int getYear() {return year;}
    public void setYear(int year) {this.year = year;}

    public Integer getMark() {return mark;}
    public void setMark(Integer mark) {this.mark = mark;}
}
