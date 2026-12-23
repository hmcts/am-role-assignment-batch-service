package uk.gov.hmcts.reform.roleassignmentbatch.util;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import uk.gov.hmcts.reform.roleassignmentbatch.entities.RoleAssignmentHistory;
import uk.gov.hmcts.reform.roleassignmentbatch.helper.TestDataBuilder;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.gov.hmcts.reform.roleassignmentbatch.helper.TestDataBuilder.TEST_ACTOR_ID;

class JacksonUtilsTest {

    @Test
    void convertValue() throws IOException {

        // GIVEN
        JsonNode input = TestDataBuilder.buildAttributesFromFile();

        // WHEN
        Map<String, JsonNode> jsonNodeMap = JacksonUtils.convertValue(input);

        // THEN
        assertNotNull(jsonNodeMap);
        assertEquals("north-east",jsonNodeMap.get("region").asText());
        assertEquals("divorce",jsonNodeMap.get("jurisdiction").asText());

    }

    @Test
    void convertObjectIntoJsonNode() throws IOException {

        // GIVEN
        RoleAssignmentHistory input = TestDataBuilder.buildRoleAssignmentHistory();

        // WHEN
        JsonNode jsonNode = JacksonUtils.convertValueJsonNode(input);

        // THEN
        assertNotNull(jsonNode);
        assertNotNull(jsonNode.findValue("actorId"));
        assertEquals(TEST_ACTOR_ID, jsonNode.findValue("actorId").asText());
        assertTrue(jsonNode.has("actorId"));
        assertFalse(jsonNode.has("actor_id"));

    }

    @Test
    void getHashMapTypeReference() {
        assertNotNull(JacksonUtils.getHashMapTypeReference());
    }

    @Test
    void readsUnquotedFieldNamesAndSingleQuotes() {
        JsonNode unquoted = JacksonUtils.MAPPER.readTree("{region:'north-east',jurisdiction:\"divorce\"}");
        assertEquals("north-east", unquoted.get("region").asText());
        assertEquals("divorce", unquoted.get("jurisdiction").asText());
    }

    @Test
    void roundTripsRoleAssignmentHistoryWithCamelCaseNamesAndTimestamps() throws IOException {
        RoleAssignmentHistory input = TestDataBuilder.buildRoleAssignmentHistory();

        String json = JacksonUtils.MAPPER.writeValueAsString(input);
        JsonNode tree = JacksonUtils.MAPPER.readTree(json);

        assertTrue(tree.has("actorId"));
        assertFalse(tree.has("actor_id"));
        assertTrue(tree.has("actorIDType"));
        assertFalse(tree.has("actor_idtype"));
        assertTrue(tree.has("beginTime"));
        assertTrue(tree.has("endTime"));
        assertTrue(tree.has("created"));

        RoleAssignmentHistory restored = JacksonUtils.MAPPER.readValue(json, RoleAssignmentHistory.class);
        assertEquals(TEST_ACTOR_ID, restored.getActorId());
        assertEquals(input.getActorIDType(), restored.getActorIDType());
        assertEquals(input.getStatus(), restored.getStatus());
        assertEquals(input.getStatusSequence(), restored.getStatusSequence());
        assertEquals(input.getBeginTime().getTime(), restored.getBeginTime().getTime());
        assertEquals(input.getEndTime().getTime(), restored.getEndTime().getTime());
        assertEquals(input.getCreated().getTime(), restored.getCreated().getTime());
        assertEquals(input.isReadOnly(), restored.isReadOnly());
    }

    @Test
    void roundTripsAttributesFixture() throws IOException {
        JsonNode input = TestDataBuilder.buildAttributesFromFile();
        String json = JacksonUtils.MAPPER.writeValueAsString(input);
        JsonNode restored = JacksonUtils.MAPPER.readTree(json);

        assertEquals("north-east", restored.get("region").asText());
        assertEquals("divorce", restored.get("jurisdiction").asText());
        assertEquals("SALARIED", restored.get("contractType").asText());
        assertFalse(restored.has("contract_type"));
    }

}
