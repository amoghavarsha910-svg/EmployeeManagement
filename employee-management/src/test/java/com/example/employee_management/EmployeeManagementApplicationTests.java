package com.example.employee_management;

import com.example.employee_management.entity.Employee;
import com.example.employee_management.repository.EmployeeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeManagementApplicationTests {
    private static final String API = "/api/v1/employees";

    @Autowired private MockMvc mockMvc;
    @Autowired private EmployeeRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @AfterEach
    void removeSyntheticEmployees() {
        repository.deleteAll();
    }

    @Test
    void createListGetUpdateAndDeleteEmployee() throws Exception {
        String created = mockMvc.perform(post(API)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Avery Stone", LocalDate.now().minusYears(3), "Female", "68000.50")))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.empNo", notNullValue()))
                .andExpect(jsonPath("$.empName", is("Avery Stone")))
                .andExpect(jsonPath("$.doj", notNullValue()))
                .andExpect(jsonPath("$.gender", is("Female")))
                .andExpect(jsonPath("$.bsalary", is(68000.50)))
                .andReturn().getResponse().getContentAsString();

        Object empNoValue = com.jayway.jsonpath.JsonPath.read(created, "$.empNo");
        assertInstanceOf(Integer.class, empNoValue, "Generated empNo should be represented as an Integer");
        Integer empNo = (Integer) empNoValue;
        Employee persisted = repository.findById(empNo).orElseThrow();
        assertEquals("Avery Stone", persisted.getEmpName());
        assertEquals(LocalDate.now().minusYears(3), persisted.getDoj());
        assertEquals("Female", persisted.getGender());
        assertEquals(new BigDecimal("68000.50"), persisted.getBsalary());

        mockMvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].empNo", is(empNo)));
        mockMvc.perform(get(API + "/" + empNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empNo", is(empNo)))
                .andExpect(jsonPath("$.empName", is("Avery Stone")));
        mockMvc.perform(get(API + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", org.hamcrest.Matchers.containsString("999999")));

        mockMvc.perform(put(API + "/" + empNo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Avery Parker", LocalDate.now().minusYears(4), "Other", "72000.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empNo", is(empNo)))
                .andExpect(jsonPath("$.empName", is("Avery Parker")))
                .andExpect(jsonPath("$.gender", is("Other")))
                .andExpect(jsonPath("$.bsalary", is(72000.0)));
        mockMvc.perform(put(API + "/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Missing Person", LocalDate.now().minusYears(1), "Male", "50000.00")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(API + "/" + empNo)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mockMvc.perform(get(API + "/" + empNo)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankNameFutureDateAndNonPositiveSalaryWithCleanJson() throws Exception {
        assertInvalidPayload(employeeJson("   ", LocalDate.now().minusDays(1), "Female", "50000.00"), "empName");
        assertInvalidPayload(employeeJson("Future Date", LocalDate.now().plusDays(1), "Male", "50000.00"), "doj");
        assertInvalidPayload(employeeJson("Zero Salary", LocalDate.now().minusDays(1), "Other", "0.00"), "bsalary");
    }

    @Test
    void reportEndpointsReturnTheExpectedFilteredEmployees() throws Exception {
        repository.save(new Employee(null, "Alice North", LocalDate.now().minusYears(8), "Female", new BigDecimal("90000.00")));
        repository.save(new Employee(null, "alex River", LocalDate.now().minusYears(6), "Male", new BigDecimal("54000.00")));
        repository.save(new Employee(null, "Morgan Lee", LocalDate.now().minusYears(2), "Other", new BigDecimal("120000.00")));

        mockMvc.perform(get(API + "/reports/prefix").param("letter", "a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].empName", containsInAnyOrder("Alice North", "alex River")));
        mockMvc.perform(get(API + "/reports/experience").param("years", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get(API + "/reports/salary").param("minSalary", "80000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].bsalary", containsInAnyOrder(90000.0, 120000.0)));
    }

    @Test
    void staticFrontendAssetsExistReferenceEachOtherAndWireCrudAndReports() throws IOException {
        String html = resource("static/index.html");
        String css = resource("static/css/style.css");
        String js = resource("static/js/app.js");

        assertTrue(html.contains("href=\"css/style.css\""), "index.html should reference its relative stylesheet");
        assertTrue(html.contains("src=\"js/app.js\""), "index.html should reference its relative JavaScript");
        assertTrue(!css.isBlank(), "stylesheet should not be empty");
        assertTrue(js.contains("const API = '/api/v1/employees'"));
        assertTrue(js.contains("${API}/${empNo}"), "frontend should wire employee get/update/delete routes");
        assertTrue(js.contains("method: empNo ? 'PUT' : 'POST'"), "frontend should wire employee create/update routes");
        assertTrue(js.contains("${API}/reports/prefix?letter="));
        assertTrue(js.contains("${API}/reports/experience?years="));
        assertTrue(js.contains("${API}/reports/salary?minSalary="));
        assertTrue(html.contains("bootstrap@5.3.3"), "page should load Bootstrap 5 assets");
    }

    private void assertInvalidPayload(String payload, String field) throws Exception {
        mockMvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Validation failed")))
                .andExpect(jsonPath("$.path", is(API)))
                .andExpect(jsonPath("$.fieldErrors." + field, notNullValue()));
    }

    private String employeeJson(String name, LocalDate doj, String gender, String salary) {
        return "{\"empName\":\"" + name + "\",\"doj\":\"" + doj + "\",\"gender\":\"" + gender
                + "\",\"bsalary\":" + salary + "}";
    }

    private String resource(String path) throws IOException {
        try (var input = new ClassPathResource(path).getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
