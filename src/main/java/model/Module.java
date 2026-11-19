package main.java.model;

// represents a module offered by one or more courses.
public class Module {
    private String moduleCode;
    private String title;
    private int catPoints;

    //default constructor
    public Module() {}

    public Module(String moduleCode, String title, int catPoints) {
        this.moduleCode = moduleCode;
        this.title = title;
        this.catPoints = catPoints;
    }

    //getters and connectors
    public String getModuleCode() {return moduleCode;}
    public void setModuleCode(String moduleCode) {this.moduleCode = moduleCode;}

    public String getModuleName() {return title;}
    public void setModuleName(String moduleName) {this.title = moduleName;}

    public int getCatPoints() {return catPoints;}
    public void setCatPoints(int catPoints) {this.catPoints = catPoints;}
}
