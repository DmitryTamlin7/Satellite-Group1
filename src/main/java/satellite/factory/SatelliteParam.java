package satellite.factory;

import lombok.AllArgsConstructor;
import lombok.Data;
import satellite.domain.SatelliteType;

@Data
@AllArgsConstructor
public abstract class SatelliteParam {
    private SatelliteType type;
    String name;
    double batteryLevel;
}
