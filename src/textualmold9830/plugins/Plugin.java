package textualmold9830.plugins;

public interface Plugin {
    void initialize();

    default void shutdown(){}
}
