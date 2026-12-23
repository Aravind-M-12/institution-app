package com.example.institution;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class InstitutionIsolationIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context).build();
    }

    @Test
    void flywayCreatesInstitutionCourseAndStaffRoleTables() {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_NAME IN ('INSTITUTIONS', 'COURSES', 'STAFF_ROLES')
                """,
                Integer.class
        );
        assertEquals(3, count);
    }

    @Test
    void usingInstitutionBIdForInstitutionARecordReturns404NotFound() throws Exception {
        long institutionAId = createInstitution("Alpha Academy", "ALPHA");
        long institutionBId = createInstitution("Beta Institute", "BETA");

        long courseAId = createCourse(institutionAId, "Java Backend", "JAVA-101", "COURSE");
        long staffRoleAId = createStaffRole(institutionAId, "Alice", "alice@alpha.edu", "INSTRUCTOR");

        // Institution A can access its own records
        mockMvc.perform(get("/api/courses/{id}", courseAId)
                        .header("X-Institution-Id", institutionAId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) courseAId)))
                .andExpect(jsonPath("$.institutionId", is((int) institutionAId)));

        // Institution B accessing Institution A's course or staff role gets 404 Not Found
        mockMvc.perform(get("/api/courses/{id}", courseAId)
                        .header("X-Institution-Id", institutionBId))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/courses/{id}", courseAId)
                        .header("X-Institution-Id", institutionBId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/staff-roles/{id}", staffRoleAId)
                        .header("X-Institution-Id", institutionBId))
                .andExpect(status().isNotFound());
    }

    @Test
    void staffCanOnlySeeRecordsOfTheirOwnInstitution() throws Exception {
        long institutionAId = createInstitution("Alpha Academy", "ALPHA-2");
        long institutionBId = createInstitution("Beta Institute", "BETA-2");

        createCourse(institutionAId, "Spring Boot Batch", "SB-01", "BATCH");
        createCourse(institutionBId, "Python Data Batch", "PY-01", "BATCH");

        createStaffRole(institutionAId, "Alice", "alice@alpha2.edu", "ADMIN");
        createStaffRole(institutionBId, "Bob", "bob@beta2.edu", "COORDINATOR");

        mockMvc.perform(get("/api/courses")
                        .header("X-Institution-Id", institutionAId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId", is((int) institutionAId)))
                .andExpect(jsonPath("$[0].code", is("SB-01")));

        mockMvc.perform(get("/api/courses")
                        .header("X-Institution-Id", institutionBId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId", is((int) institutionBId)))
                .andExpect(jsonPath("$[0].code", is("PY-01")));

        mockMvc.perform(get("/api/staff-roles")
                        .header("X-Institution-Id", institutionAId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId", is((int) institutionAId)))
                .andExpect(jsonPath("$[0].staffEmail", is("alice@alpha2.edu")));

        mockMvc.perform(get("/api/staff-roles")
                        .header("X-Institution-Id", institutionBId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].institutionId", is((int) institutionBId)))
                .andExpect(jsonPath("$[0].staffEmail", is("bob@beta2.edu")));
    }

    private long createInstitution(String name, String code) throws Exception {
        String body = """
                {"name":"%s","code":"%s"}
                """.formatted(name, code);
        MvcResult result = mockMvc.perform(post("/api/institutions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private long createCourse(long institutionId, String name, String code, String type) throws Exception {
        String body = """
                {"name":"%s","code":"%s","type":"%s"}
                """.formatted(name, code, type);
        MvcResult result = mockMvc.perform(post("/api/courses")
                        .header("X-Institution-Id", institutionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private long createStaffRole(long institutionId, String staffName, String staffEmail, String roleName)
            throws Exception {
        String body = """
                {"staffName":"%s","staffEmail":"%s","roleName":"%s"}
                """.formatted(staffName, staffEmail, roleName);
        MvcResult result = mockMvc.perform(post("/api/staff-roles")
                        .header("X-Institution-Id", institutionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
