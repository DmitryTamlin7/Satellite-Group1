package satellite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import satellite.dto.AddSatelliteRequest;
import satellite.dto.MissionRequest;
import satellite.service.SpaceOperationCenterService;

/***
 * Контроллер связывает запросы от HTTP с фасадом
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SpaceOperationController {

    private final SpaceOperationCenterService facade;

    @PostMapping("/constellations")
    public ResponseEntity<String> createConstellation(@RequestParam String name){
        facade.createConstellation(name);
        return ResponseEntity.ok("Группировка " + name + " Создана");
    }

    @PostMapping("/add-satellites")
    public ResponseEntity<Void> addSatellites(@RequestBody AddSatelliteRequest request){
        facade.addSatellite(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/missions")
    public ResponseEntity<Void> executeMissions(@RequestBody MissionRequest request){
        facade.executeMission(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/overview")
    public ResponseEntity<String> getSystemOverview(@RequestParam String name) {
         facade.getSystemStatus(name);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/constellations/{constellationName}/satellites/{satelliteName}")
    public ResponseEntity<Void> decommissionSatellite(
            @PathVariable String constellationName,
            @PathVariable String satelliteName) {
        facade.removeSatellite(constellationName, satelliteName);
        return ResponseEntity.noContent().build();
    }
}
