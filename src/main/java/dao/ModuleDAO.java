package main.java.dao;

import main.java.model.Module;

import java.util.List;

// defines module persistence operations.
public interface ModuleDAO {
    void saveModule(Module module);

    Module getModuleByCode(String moduleCode);

    List<Module> getAllModules();
}
