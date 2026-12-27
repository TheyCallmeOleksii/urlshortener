package com.example.urlshortener;

import com.example.urlshortener.url.ShortCodeGenerator;
import com.example.urlshortener.url.ShortUrl;
import com.example.urlshortener.url.ShortUrlRepository;
import com.example.urlshortener.user.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UrlShortenerIntegrationTest {

    @SuppressWarnings("unused")
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    @MockitoSpyBean
    private ShortCodeGenerator shortCodeGenerator;

    @Test
    void ownerCanManageLinkAndVisitorCanOpenIt() throws Exception {
        String token = register("owner");
        String code = createLink(token);

        mockMvc.perform(get("/" + code))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("https://www.google.com"));

        mockMvc.perform(withToken(get("/api/v1/urls"), token))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mockMvc.perform(withToken(get("/api/v1/urls/active"), token))
                .andExpect(jsonPath("$.content.length()").value(1));

        mockMvc.perform(updateRequest(code, token))
                .andExpect(jsonPath("$.originalUrl").value("https://github.com"));

        mockMvc.perform(get("/" + code))
                .andExpect(redirectedUrl("https://github.com"));
        mockMvc.perform(withToken(get("/api/v1/urls/" + code), token))
                .andExpect(jsonPath("$.clickCount").value(2));

        mockMvc.perform(withToken(delete("/api/v1/urls/" + code), token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/" + code))
                .andExpect(status().isNotFound());
    }

    @Test
    void strangerCannotAccessForeignLink() throws Exception {
        String ownerToken = register("victim");
        String strangerToken = register("stranger");
        String code = createLink(ownerToken);

        mockMvc.perform(withToken(get("/api/v1/urls/" + code), strangerToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(updateRequest(code, strangerToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(withToken(delete("/api/v1/urls/" + code), strangerToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(withToken(get("/api/v1/urls/" + code), ownerToken))
                .andExpect(jsonPath("$.originalUrl").value("https://www.google.com"));
    }

    @Test
    void newCodeIsGeneratedWhenDatabaseRejectsDuplicate() throws Exception {
        String token = register("collider");
        doReturn("same123", "same123", "next456").when(shortCodeGenerator).generate();

        String first = createLink(token);
        String second = createLink(token);

        mockMvc.perform(withToken(get("/api/v1/urls/" + first), token))
                .andExpect(jsonPath("$.shortCode").value("same123"));
        mockMvc.perform(withToken(get("/api/v1/urls/" + second), token))
                .andExpect(jsonPath("$.shortCode").value("next456"));
    }

    @Test
    void expiredLinkReturnsGone() throws Exception {
        register("expired");
        shortUrlRepository.save(ShortUrl.builder()
                .shortCode("old1234")
                .originalUrl("https://www.google.com")
                .createdAt(Instant.now().minus(2, ChronoUnit.DAYS))
                .expiresAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .user(userRepository.findByUsername("expired").orElseThrow())
                .build());

        mockMvc.perform(get("/old1234"))
                .andExpect(status().isGone());
    }

    @Test
    void wrongRequestsAreRejected() throws Exception {
        register("student");

        mockMvc.perform(authRequest("register", "student", "Password1"))
                .andExpect(status().isConflict());
        mockMvc.perform(authRequest("register", "other", "weak"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(authRequest("login", "student", "Wrong1234"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(authRequest("login", "student", "Password1"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/urls"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication is required"));
        mockMvc.perform(withToken(get("/api/v1/urls"), "bad-token"))
                .andExpect(status().isUnauthorized());
    }

    private String register(String username) throws Exception {
        String response = mockMvc.perform(authRequest("register", username, "Password1"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.token");
    }

    private String createLink(String token) throws Exception {
        String response = mockMvc.perform(withToken(post("/api/v1/urls"), token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://www.google.com\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.shortCode");
    }

    private MockHttpServletRequestBuilder updateRequest(String code, String token) {
        return withToken(put("/api/v1/urls/" + code), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"originalUrl\":\"https://github.com\"}");
    }

    private MockHttpServletRequestBuilder authRequest(String action, String username, String password) {
        return post("/api/v1/auth/" + action)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password));
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }
}