package xyz.dicedpixels.tessel.config;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import xyz.dicedpixels.tessel.Tessel;

public interface Configs {
    Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();
    ClassValue<List<Field>> FIELDS = new ClassValue<>() {
        @Override
        protected List<Field> computeValue(Class<?> type) {
            return scan(type);
        }
    };
    Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static void copy(Object config, Object defaults) {
        var type = config.getClass();
        if (type != defaults.getClass()) {
            throw new IllegalArgumentException("Config defaults must be a %s".formatted(type.getName()));
        }
        for (var field : fields(type)) {
            var value = get(defaults, field);
            if (value == null) {
                Tessel.LOGGER.warn("Skipping config field '{}' with null default", field);
                continue;
            }
            var fieldType = field.getGenericType();
            // gson round trip so every config gets its own copy of mutable defaults
            set(config, field, GSON.fromJson(GSON.toJsonTree(value, fieldType), fieldType));
        }
    }

    private static List<Field> fields(Class<?> type) {
        return FIELDS.get(type);
    }

    static Path file(Path path, String name) {
        return path.resolve(name + ".json");
    }

    static Path file(String name) {
        return file(CONFIG_DIR, name);
    }

    static Path file(String directory, String name) {
        return file(CONFIG_DIR.resolve(directory), name);
    }

    private static @Nullable Object get(Object config, Field field) {
        try {
            return field.get(config);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static String key(Field field) {
        return FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES.translateName(field);
    }

    static Result load(Object config, Path file, Supplier<?> defaults) {
        // defaults applied first so keys missing from the file keep theirs
        copy(config, defaults.get());
        var result = Result.MISSING;
        if (Files.isRegularFile(file)) {
            var json = read(file);
            if (json != null) {
                result = load(config, file, json);
            } else {
                result = Result.INVALID;
            }
        }
        return result;
    }

    static Result load(Object config, Path file, JsonObject json) {
        var result = Result.LOADED;
        var fields = fields(config.getClass());
        // keys the config class does not declare usually mean a renamed or removed option
        for (var key : json.keySet()) {
            if (fields.stream().noneMatch(field -> key(field).equals(key))) {
                Tessel.LOGGER.warn("Unknown config key '{}' in '{}'", key, file);
            }
        }
        for (var field : fields) {
            var element = json.get(key(field));
            if (element != null) {
                try {
                    var value = GSON.fromJson(element, field.getGenericType());
                    if (value != null) {
                        set(config, field, value);
                    }
                } catch (JsonParseException exception) {
                    result = Result.INVALID;
                    Tessel.LOGGER.warn("[{}] Invalid value for '{}' in '{}', using default",
                        exception.getClass().getSimpleName(), key(field), file);
                }
            }
        }
        return result;
    }

    // null means missing or unreadable and the caller falls back to defaults
    private static @Nullable JsonObject read(Path file) {
        var result = (JsonObject) null;
        if (Files.isRegularFile(file)) {
            try (var reader = Files.newBufferedReader(file)) {
                var element = JsonParser.parseReader(reader);
                if (element.isJsonObject()) {
                    result = element.getAsJsonObject();
                } else {
                    Tessel.LOGGER.warn("Config '{}' is not a JSON object, using defaults", file);
                }
            } catch (IOException | JsonParseException exception) {
                Tessel.LOGGER.warn("[{}] Failed to read config '{}', using defaults",
                    exception.getClass().getSimpleName(), file);
            }
        }
        return result;
    }

    static void reset(Object config, Object defaults) {
        copy(config, defaults);
    }

    static void save(Object config, Path file) {
        var json = new JsonObject();
        for (var field : fields(config.getClass())) {
            var value = get(config, field);
            if (value == null) {
                Tessel.LOGGER.warn("Skipping null config field '{}'", field);
                continue;
            }
            json.add(key(field), GSON.toJsonTree(value, field.getGenericType()));
        }
        write(file, GSON.toJson(json));
    }

    private static List<Field> scan(Class<?> type) {
        // only writable instance fields count as config values
        var fields = new ArrayList<Field>();
        for (var field : type.getDeclaredFields()) {
            var modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers)) {
                continue;
            }
            if (Modifier.isFinal(modifiers)) {
                Tessel.LOGGER.warn("Skipping final config field '{}'", field);
                continue;
            }
            if (!field.trySetAccessible()) {
                Tessel.LOGGER.warn("Skipping inaccessible config field '{}'", field);
                continue;
            }
            fields.add(field);
        }
        return List.copyOf(fields);
    }

    private static void set(Object config, Field field, @Nullable Object value) {
        try {
            field.set(config, value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void write(Path file, String content) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, content);
        } catch (IOException exception) {
            Tessel.LOGGER.warn("[{}] Failed to save config '{}'", exception.getClass().getSimpleName(), file);
        }
    }

    enum Result {
        LOADED, MISSING, INVALID
    }
}
