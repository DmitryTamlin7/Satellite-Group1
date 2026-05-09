package satellite.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import satellite.service.TelemetryClientService;

@Component
public class TelemetryStartup implements CommandLineRunner {

    private final TelemetryClientService telemetryClientService;

    public TelemetryStartup(TelemetryClientService telemetryClientService) {
        this.telemetryClientService = telemetryClientService;
    }

    @Override
    public void run(String... args) {
        telemetryClientService.subscribeToTelemetry(1L, "Astra-1");
    }
}