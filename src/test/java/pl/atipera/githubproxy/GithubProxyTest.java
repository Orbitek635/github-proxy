package pl.atipera.githubproxy;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;


import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GithubProxyTest {

    @LocalServerPort
    int port;

    static WireMockServer wireMockServer;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMockServer.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("github.base-url", () -> wireMockServer.baseUrl());
    }

    @Test
    /** happy path */
    void appTestingHappyPath() throws Exception {

        /** Stub 1: repos */
        wireMockServer.stubFor(
                get(urlEqualTo("/users/octocat/repos"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
[
  {
    "name": "demo-repo",
    "fork": false,
    "owner": {
      "login": "octocat"
    }
  }
]
"""))
        );

        // Stub 2: branches
        wireMockServer.stubFor(
                get(urlEqualTo("/repos/octocat/demo-repo/branches"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
[
  {
    "name": "main",
    "commit": {
      "sha": "abc123"
    }
  }
]
"""))
        );

        // Act
        URI uri = URI.create("http://localhost:" + port + "/users/octocat");
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setRequestMethod("GET");

        int status = connection.getResponseCode();
        byte[] byteStream = connection.getInputStream().readAllBytes();
        String responseBody = new String(byteStream, StandardCharsets.UTF_8);
        // Assert
        assertThat(status).isBetween(200, 500);
        assertThat(responseBody).contains("repositoryName");
        assertThat(responseBody).contains("demo-repo");
        assertThat(responseBody).contains("ownerLogin");
        assertThat(responseBody).contains("octocat");
        assertThat(responseBody).contains("lastCommitSha");
        assertThat(responseBody).contains("abc123");
    }

    @Test
/** fork filtering */
    void forksAreFilteredOut() throws Exception {

        /** Stub 1: filteringForks */
        wireMockServer.stubFor(
                get(urlEqualTo("/users/octocat/repos"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                                        [
                                          {
                                            "name": "good-repo",
                                            "fork": false,
                                            "owner": {
                                              "login": "octocat"
                                            }
                                          },
                                         {
                                            "name": "forked-repo",
                                            "fork": true,
                                            "owner": {
                                              "login": "octocat"
                                            }
                                          }
                                          ]
                                        """))
        );
        /** Stub 2: StubBrancheswithoutForks */
        wireMockServer.stubFor(get(urlEqualTo("/repos/octocat/good-repo/branches"))
                        .willReturn(aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                                        [
                                          {
                                            "name": "main",
                                            "commit": {
                                              "sha": "abc123"
                                            }
                                          }
                                        ]
                                        """))
        );

        // Act
        URI uri = URI.create("http://localhost:" + port + "/users/octocat");
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setRequestMethod("GET");

        int status = connection.getResponseCode();
        byte[] byteStream = connection.getInputStream().readAllBytes();
        String responseBody = new String(byteStream, StandardCharsets.UTF_8);
        // Assert
        assertThat(status).isBetween(200, 500);
        assertThat(responseBody).contains("good-repo");
        assertThat(responseBody).doesNotContain("forked-repo");
    }
@Test
/** 404 error handling */
void returns404WhenUserNotFound() throws Exception {

    wireMockServer.stubFor(
            get(urlEqualTo("/users/ghost/repos"))
                    .willReturn(aResponse()
                            .withStatus(404)
                            .withHeader("Content-Type", "application/json")
                            .withBody("")
                    ));
    // Act
    URI uri = URI.create("http://localhost:" + port + "/users/ghost");
    HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
    connection.setRequestMethod("GET");

    int status = connection.getResponseCode();
    byte[] byteStream = connection.getErrorStream().readAllBytes();
    String responseBody = new String(byteStream, StandardCharsets.UTF_8);
    // Assert
    assertThat(status).isEqualTo(404);
    assertThat(responseBody).contains("status");
    assertThat(responseBody).contains("message");
}}