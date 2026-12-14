package textualmold9830.plugins;

import com.watabou.pixeldungeon.BuildConfig;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PluginManager {

    private List<Plugin> plugins = new ArrayList<>();
    private HashMap<Plugin, PluginManifest> manifests = new HashMap<>();
    public void loadPlugins() {
        try {
            manifests = PluginLoader.loadPlugins();
            plugins = manifests.keySet().stream().toList();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        for (Plugin plugin : plugins) {
            createPluginFiles(plugin);
            plugin.initialize();
        }
    }

    public void shutdownPlugins() {
        for (Plugin plugin : plugins) {
            plugin.shutdown();
        }
    }
    public void registerListener(Listener listener) {
        EventBus.registerListener(listener);
    }

    public List<Plugin> getPlugins() {
        return plugins;
    }
    public void fireEvent(Event event) {
        EventBus.fireEvent(event);
        if (BuildConfig.EVENT_LOGGING) {
            try {
                System.out.println(event.getEventName());
                for (Field field : event.getClass().getFields()) {
                    System.out.println(field.getName() + ": " + field.get(event));
                }
            } catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    private void createPluginFiles(Plugin plugin) {
        PluginManifest manifest = manifests.get(plugin);
        String name = manifest.getName();
        Path.of("config/"+name).toFile().mkdir();
    }
    public String getConfigFolder(Plugin plugin) {
        PluginManifest manifest = manifests.get(plugin);
        return "config/"+manifest.getName();
    }
}
