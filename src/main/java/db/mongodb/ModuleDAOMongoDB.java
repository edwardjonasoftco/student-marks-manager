package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.ModuleDAO;
import main.java.model.Module;

import java.util.ArrayList;
import java.util.List;

// stores module definitions and maps them to domain objects.
public class ModuleDAOMongoDB implements ModuleDAO {

    private final MongoCollection<Document> modules;

    public ModuleDAOMongoDB() {
        modules = MongoConnectionManager.getInstance().getDatabase().getCollection("modules");
    }

    @Override
    public void saveModule(Module module) {
        try {
            modules.insertOne(new Document("moduleCode", module.getModuleCode())
                    .append("title", module.getModuleName())
                    .append("catPoints", module.getCatPoints()));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to save module " + module.getModuleCode(), exception);
        }
    }

    @Override
    public Module getModuleByCode(String moduleCode) {
        try {
            Document document = modules.find(Filters.eq("moduleCode", moduleCode)).first();
            return document == null ? null : mapModule(document);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve module " + moduleCode, exception);
        }
    }

    @Override
    public List<Module> getAllModules() {
        try {
            // sort module codes for predictable selector values.
            List<Module> result = new ArrayList<>();
            for (Document document : modules.find().sort(Sorts.ascending("moduleCode"))) {
                result.add(mapModule(document));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve modules", exception);
        }
    }

    private Module mapModule(Document document) {
        // translate mongodb field names into the module model.
        return new Module(
                document.getString("moduleCode"),
                document.getString("title"),
                document.getInteger("catPoints")
        );
    }
}
