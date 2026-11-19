package main.java.db.mysql;

import main.java.dao.ModuleDAO;
import main.java.model.Module;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ModuleDAOMySQL implements ModuleDAO {

    @Override
    public void saveModule(Module module) {
        // store the module definition used by registrations.
        String sql = """
                INSERT INTO Module (module_code, title, cat_points)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, module.getModuleCode());
            statement.setString(2, module.getModuleName());
            statement.setInt(3, module.getCatPoints());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save module " + module.getModuleCode(), exception);
        }
    }

    @Override
    public Module getModuleByCode(String moduleCode) {
        // use the module code as the natural lookup key.
        String sql = """
                SELECT module_code, title, cat_points
                FROM Module
                WHERE module_code = ?
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, moduleCode);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new Module(
                        resultSet.getString("module_code"),
                        resultSet.getString("title"),
                        resultSet.getInt("cat_points")
                );
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve module " + moduleCode, exception);
        }
    }

    @Override
    public List<Module> getAllModules() {
        // sort codes so module selectors are predictable.
        String sql = """
                SELECT module_code, title, cat_points
                FROM Module
                ORDER BY module_code
                """;
        List<Module> modules = new ArrayList<>();

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                modules.add(new Module(
                        resultSet.getString("module_code"),
                        resultSet.getString("title"),
                        resultSet.getInt("cat_points")
                ));
            }
            return modules;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve modules", exception);
        }
    }
}
