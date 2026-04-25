package satellite.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import satellite.dto.AddSatelliteRequest;
import satellite.aspect.LogExecutionTime;
import satellite.dto.MissionRequest;
import satellite.domain.Satellite;
import satellite.factory.SatelliteParam;



/**
 Сервис по добавлению спутников в группировку + исполенние работ всех миссий представляет собой
 паттерн FACADE который инкапсулирует ConstellationService и SatelliteService
 */

@Service
@RequiredArgsConstructor
public class SpaceOperationCenterService {
    private final ConstellationService constellationService;
    private final SatelliteServiceImpl satelliteService;


    @LogExecutionTime
    public void addSatellite(AddSatelliteRequest request){
        Satellite satellite = satelliteService.createSatellite(request.getSatelliteParam());
        constellationService.addSatelliteToGroup(request.getConstellationName(), satellite);
    }

    @LogExecutionTime
    public void executeMission(MissionRequest request){
        satelliteService.activateAllInConstellation(request.getConstellationName());
        satelliteService.executeMissionsInConstellation(request.getConstellationName());
    }

    public void createConstellation(String name){
        constellationService.createAndSaveConstellation(name);
    }

    public String getSystemStatus(String name) {
        return constellationService.showConstellationStatus(name);
    }

    public void removeSatellite(String conName, String satName){
        constellationService.removeSatellite(conName, satName);
    }

    public void quicStart(String name, SatelliteParam param){
        constellationService.createAndSaveConstellation(name);
        addSatellite(new AddSatelliteRequest(name, param));
    }
}
