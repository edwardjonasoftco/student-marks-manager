package main.java.model;

public class ModuleRegistration {
    private int enrollmentId;
    private String moduleCode;
    private int year;
    private int mark;

    public ModuleRegistration() {}

    public ModuleRegistration(int enrollmentId, String moduleCode, int year, int mark) {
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

    public int getMark() {return mark;}
    public void setMark(int mark) {this.mark = mark;}
}
