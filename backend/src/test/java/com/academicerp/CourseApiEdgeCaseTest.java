package com.academicerp;

import com.academicerp.security.AuthUser;
import com.academicerp.security.JwtService;
import com.academicerp.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Deliverable 1e/1f: every expected error must give a clean 4xx with the ApiError shape, never a 500.
 * Each case is one bad request and the status + field it must report. Runs against local MySQL;
 * @Transactional rolls everything back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CourseApiEdgeCaseTest {

    private static final String SLOT = "{\"day\":\"MONDAY\",\"time\":\"09:00\",\"room\":\"R1\",\"building\":\"B1\"}";

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;
    private String admin;

    @BeforeEach
    void token() {
        admin = "Bearer " + jwtService.issue(new AuthUser("itsrajputaman1206@gmail.com", "Admin", Role.ADMIN));
    }

    /** A valid body; each case swaps one part of it. */
    private static String body(String code, String name, String credits, String schedules, String extra) {
        return "{\"courseCode\":" + code + ",\"name\":" + name + ",\"year\":2026,\"term\":\"FALL\","
                + "\"credits\":" + credits + ",\"capacity\":40,\"specialisationId\":1,"
                + "\"schedules\":" + schedules + extra + "}";
    }

    private static String valid(String extra) {
        return body("\"ZZ901\"", "\"Edge\"", "3", "[" + SLOT + "]", extra);
    }

    static Stream<Arguments> badRequests() {
        String a101 = "\"" + "a".repeat(101) + "\"";
        return Stream.of(
                // name, body, expected status, field expected in fieldErrors (or null)
                Arguments.of("missing code", body("null", "\"X\"", "3", "[" + SLOT + "]", ""), 400, "courseCode"),
                Arguments.of("bad code pattern", body("\"CS-1\"", "\"X\"", "3", "[" + SLOT + "]", ""), 400, "courseCode"),
                Arguments.of("duplicate code", body("\"CS501\"", "\"X\"", "3", "[" + SLOT + "]", ""), 409, "courseCode"),
                Arguments.of("duplicate code lower-case", body("\"cs501\"", "\"X\"", "3", "[" + SLOT + "]", ""), 409, "courseCode"),
                Arguments.of("blank name", body("\"ZZ901\"", "\"   \"", "3", "[" + SLOT + "]", ""), 400, "name"),
                Arguments.of("name too long", body("\"ZZ901\"", a101, "3", "[" + SLOT + "]", ""), 400, "name"),
                Arguments.of("credits 0", body("\"ZZ901\"", "\"X\"", "0", "[" + SLOT + "]", ""), 400, "credits"),
                Arguments.of("credits 11", body("\"ZZ901\"", "\"X\"", "11", "[" + SLOT + "]", ""), 400, "credits"),
                Arguments.of("credits decimal", body("\"ZZ901\"", "\"X\"", "2.5", "[" + SLOT + "]", ""), 400, "credits"),
                Arguments.of("credits text", body("\"ZZ901\"", "\"X\"", "\"abc\"", "[" + SLOT + "]", ""), 400, "credits"),
                Arguments.of("credits overflow", body("\"ZZ901\"", "\"X\"", "99999999999", "[" + SLOT + "]", ""), 400, "credits"),
                Arguments.of("no schedule", body("\"ZZ901\"", "\"X\"", "3", "[]", ""), 400, "schedules"),
                Arguments.of("null schedule", body("\"ZZ901\"", "\"X\"", "3", "null", ""), 400, "schedules"),
                Arguments.of("clashing slots", body("\"ZZ901\"", "\"X\"", "3", "[" + SLOT + "," + SLOT + "]", ""), 400, "schedules"),
                Arguments.of("bad day", body("\"ZZ901\"", "\"X\"", "3",
                        "[{\"day\":\"FUNDAY\",\"time\":\"09:00\",\"room\":\"R1\",\"building\":\"B\"}]", ""), 400, "schedules[0].day"),
                Arguments.of("bad time", body("\"ZZ901\"", "\"X\"", "3",
                        "[{\"day\":\"MONDAY\",\"time\":\"25:99\",\"room\":\"R1\",\"building\":\"B\"}]", ""), 400, "schedules[0].time"),
                Arguments.of("blank room", body("\"ZZ901\"", "\"X\"", "3",
                        "[{\"day\":\"MONDAY\",\"time\":\"09:00\",\"room\":\" \",\"building\":\"B\"}]", ""), 400, "schedules[0].room"),
                Arguments.of("bad term", valid(",\"term\":\"WINTER\""), 400, "term"),
                Arguments.of("unknown specialisation", valid(",\"specialisationId\":999"), 400, "specialisationId"),
                Arguments.of("unknown faculty", valid(",\"facultyId\":999"), 400, "facultyId"),
                Arguments.of("admin as faculty", valid(",\"facultyId\":1"), 400, "facultyId"),
                Arguments.of("unknown prerequisite", valid(",\"prerequisiteIds\":[1,999]"), 400, "prerequisiteIds"),
                Arguments.of("duplicate prerequisite", valid(",\"prerequisiteIds\":[1,1]"), 400, "prerequisiteIds"),
                Arguments.of("null prerequisite", valid(",\"prerequisiteIds\":[null]"), 400, "prerequisiteIds[0]"),
                Arguments.of("malformed JSON", "{\"courseCode\": ", 400, null),
                Arguments.of("JSON array body", "[]", 400, null)
        );
    }

    @ParameterizedTest(name = "{0} -> {2}")
    @MethodSource("badRequests")
    void badRequest_neverGives500(String name, String json, int status, String field) throws Exception {
        var result = mvc.perform(post("/api/courses").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.message").isNotEmpty());
        if (field != null) {
            result.andExpect(jsonPath("$.fieldErrors['" + field + "']").isNotEmpty());
        }
    }

    @Test
    void validCourse_withSurroundingSpacesAndLowerCase_isNormalised() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("\"  zz902 \"", "\"  Café 🚀  \"", "3",
                                "[{\"day\":\"FRIDAY\",\"time\":\"14:00:45\",\"room\":\"r9\",\"building\":\"B\"}]", "")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("ZZ902"))
                .andExpect(jsonPath("$.name").value("Café 🚀"))
                .andExpect(jsonPath("$.schedules[0].time").value("14:00"))
                .andExpect(jsonPath("$.schedules[0].room").value("R9"));
    }

    @Test
    void emptyBody_is400() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongContentType_is415() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", admin)
                        .contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void unknownCourseId_is404_andBadId_is400() throws Exception {
        mvc.perform(get("/api/courses/999999").header("Authorization", admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/courses/abc").header("Authorization", admin)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/courses/99999999999").header("Authorization", admin)).andExpect(status().isBadRequest());
    }

    @Test
    void wrongMethod_is405_andUnknownUrl_is404() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/courses/1")
                .header("Authorization", admin)).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/nothing-here").header("Authorization", admin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("No static resource")));
    }
}
