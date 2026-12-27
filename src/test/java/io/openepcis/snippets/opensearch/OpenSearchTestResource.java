package io.openepcis.snippets.opensearch;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Map;

/**
 * Starts a real single-node OpenSearch for tests, so the OpenSearch client,
 * its transport and the index setup are exercised end to end.
 */
public class OpenSearchTestResource implements QuarkusTestResourceLifecycleManager {

    private static final DockerImageName IMAGE = DockerImageName.parse("opensearchproject/opensearch:2.19.9");

    private GenericContainer<?> container;

    @Override
    public Map<String, String> start() {
        container = new GenericContainer<>(IMAGE)
                .withEnv("discovery.type", "single-node")
                .withEnv("DISABLE_SECURITY_PLUGIN", "true")
                .withEnv("DISABLE_INSTALL_DEMO_CONFIG", "true")
                .withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
                .withExposedPorts(9200)
                .waitingFor(Wait.forHttp("/_cluster/health").forPort(9200).forStatusCode(200))
                .withStartupTimeout(Duration.ofMinutes(3));
        container.start();
        return Map.of(
                "quarkus.opensearch.hosts", container.getHost() + ":" + container.getMappedPort(9200),
                "quarkus.opensearch.protocol", "http");
    }

    @Override
    public void stop() {
        if (container != null) {
            container.stop();
        }
    }
}
