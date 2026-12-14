package textualmold9830.plugins;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.jar.JarFile;

public class PluginLoader {
    static ArrayList<URLClassLoader> loaders = new ArrayList<>();
    private static final String PLUGINS_DIRECTORY = "plugins";


    public static HashMap<Plugin, PluginManifest> loadPlugins() throws IOException, ClassNotFoundException {
        HashMap<Plugin, PluginManifest> plugins = new HashMap<>();
        File[] pluginFiles = new File(PLUGINS_DIRECTORY).listFiles();
        for (File file : pluginFiles) {
            if (file.getName().endsWith(".jar")) {
                JarFile jar = new JarFile(file);
                PluginManifest pluginManifest = new PluginManifest(new String(jar.getInputStream(jar.getJarEntry("plugin.properties")).readAllBytes()));
                URLClassLoader loader = new URLClassLoader(new URL[]{file.toURI().toURL()});
                loaders.add(loader);
                Class<?> pluginClass = loader.loadClass(pluginManifest.mainClass());
                if (pluginClass.isAssignableFrom(Plugin.class)) {
                    try {
                        Plugin plugin = (Plugin) pluginClass.getDeclaredConstructor().newInstance();
                        plugins.put(plugin, pluginManifest);
                    } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                             NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        return plugins;
    }
    public static Class<?> classForName(String name){
        Class<?> clazz = null;
        for (ClassLoader loader: loaders){
            try {
                Class<?> temp = loader.loadClass(name);
                if (temp != null){
                    clazz = temp;
                    System.out.println("Found class in plugin: " + name);
                    break;
                }
            } catch (ClassNotFoundException e) {
                //There will be plugins without that class
            }
        }
        return clazz;
    }
}
