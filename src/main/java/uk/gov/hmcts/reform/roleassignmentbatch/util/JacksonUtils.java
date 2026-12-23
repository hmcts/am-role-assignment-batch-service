package uk.gov.hmcts.reform.roleassignmentbatch.util;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;

import tools.jackson.core.TokenStreamFactory;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Named
@Singleton
public class JacksonUtils {

    public static final JsonFactory jsonFactory = JsonFactory.builder()
            // Change per-factory setting to prevent use of `String.intern()` on symbols
            .disable(TokenStreamFactory.Feature.INTERN_PROPERTY_NAMES)
            .build();
    public static final ObjectMapper MAPPER = JsonMapper.builder(jsonFactory)
            .configure(MapperFeature.DEFAULT_VIEW_INCLUSION, true)
            .configure(JsonReadFeature.ALLOW_UNQUOTED_PROPERTY_NAMES, true)
            .configure(JsonReadFeature.ALLOW_SINGLE_QUOTES, true)
            .build();

    private JacksonUtils() {
    }

    public static Map<String, JsonNode> convertValue(Object from) {
        return MAPPER.convertValue(from, new TypeReference<HashMap<String, JsonNode>>() {
        });
    }

    public static JsonNode convertValueJsonNode(Object from) {
        return MAPPER.convertValue(from, JsonNode.class);
    }

    public static TypeReference<HashMap<String, JsonNode>> getHashMapTypeReference() {
        return new TypeReference<HashMap<String, JsonNode>>() {
        };
    }
}
