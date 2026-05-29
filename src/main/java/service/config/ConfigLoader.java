package service.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.Map;

public class ConfigLoader {

    public static Map<String, Object> load(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(new File(path), Map.class);

        } catch (Exception e) {
            throw new RuntimeException("Config load error", e);
        }
    }
}