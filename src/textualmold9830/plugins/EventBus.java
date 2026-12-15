package textualmold9830.plugins;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

//Slightly inspired by Bukkit, I never looked at it's code for any of this, if this sucks it's because I made it
public class EventBus {
    static ArrayList<Listener> listeners = new ArrayList<>();
    static HashMap<Listener, ArrayList<Method>> listenerMethodsMap = new HashMap<>();
    protected static void fireEvent(Event event) {
        for (Listener listener : listeners) {
            for (Method method : listenerMethodsMap.get(listener)) {
                if (method.getParameterCount() == 1 && method.getParameterTypes()[0].equals(event.getClass())){
                    try {
                        method.invoke(listener, event);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }
    protected static void registerListener(Listener listener) {
        listeners.add(listener);
        listenerMethodsMap.putIfAbsent(listener, new ArrayList<>());
        for (Method method : listener.getClass().getDeclaredMethods() ) {
            if (method.getParameterCount() == 1 && method.isAnnotationPresent(EventListener.class)) {
                try {
                    method.setAccessible(true);
                } catch (SecurityException ignored) {
                    //ignored
                }
                listenerMethodsMap.get(listener).add(method);
            }
        }
    }
    protected static void unregisterListener(Listener listener) {
        listeners.remove(listener);
        listenerMethodsMap.remove(listener);
    }

}

