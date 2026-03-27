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

    @PostMapping("/add-satellites")
    public ResponseEntity<Void> addSatellites(@RequestBody AddSatelliteRequest request){
        facade.addSatellite(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/missons")
    public ResponseEntity<Void> executeMissions(@RequestBody MissionRequest request){
        facade.executeMission(request);
        return ResponseEntity.ok().build();
    }
}
