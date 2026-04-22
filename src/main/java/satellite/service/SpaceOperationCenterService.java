package satellite.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import satellite.dto.AddSatelliteRequest;
import satellite.aspect.LogExecutionTime;
import satellite.dto.MissionRequest;
import satellite.domain.Satellite;
import satellite.factory.SatelliteParam;
import satellite.repository.ConstellationRepository;

/**
 Сервис по добавлению спутников в группировку + исполенние работ всех миссий представляет собой
 паттерн FACADE который инкапсулирует ConstellationService и SatelliteService
 */

@Service
@RequiredArgsConstructor
public class SpaceOperationCenterService {
    private final ConstellationService constellationService;
    private final SatelliteServiceImpl satelliteService;
    private final ConstellationRepository repository;

    @LogExecutionTime
    public void addSatellite(AddSatelliteRequest request){
        Satellite satellite = satelliteService.createSatellite(request.getSatelliteParam());
        constellationService.addSatelliteToConstellation(request.getConstellationName(), satellite);
    }

    @LogExecutionTime
    public void executeMission(MissionRequest request){
        constellationService.activateAllSatellite(request.getConstellationName());
        constellationService.executeConstellationMission(request.getConstellationName());
    }

    public void createConstellation(String name){
        constellationService.createAndSaveConstellation(name);
    }

    public void getSystemStatus(String name) {
        repository.findByName(name)
                .ifPresentOrElse(constellationService::showConstellationStatus,
                        () -> System.out.println("Группировка не найдена"));
    }

    public void removeSatellite(String conName, String satName){
        constellationService.removeSatellite(conName, satName);
    }

    public void quicStart(String name, SatelliteParam param){
        constellationService.createAndSaveConstellation(name);
        addSatellite(new AddSatelliteRequest(name, param));
    }
}
