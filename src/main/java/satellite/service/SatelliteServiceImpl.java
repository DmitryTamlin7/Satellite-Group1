package satellite.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import satellite.exeption.SpaceOperationException;
import satellite.domain.Satellite;
import satellite.factory.SatelliteFactory;
import satellite.factory.SatelliteParam;
import satellite.repository.SatelliteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SatelliteServiceImpl implements SatelliteService {

    private final List<SatelliteFactory> factories;
    private final SatelliteRepository repository;

    @Override
    public Satellite createSatellite(SatelliteParam param) {
        for (SatelliteFactory factory : factories){
            if (factory.isSatelliteTypeSupported(param.getType())){
                return factory.createSatelliteWithParameter(param);
            }
        }
        throw new SpaceOperationException("Фабрика типа " + param.getType() + " Не найдена");
    }

    @Transactional
    public void activateAllInConstellation(String constellationName) {
        List<Satellite> satellites = repository.findAllByConstellationConstellationName(constellationName);
        System.out.println("Активация спутников из " + constellationName + "\n");

        satellites.forEach(s->{
            if (s.activate()) {
                System.out.println(s.getName() + " Успешно активирован");
            }
            else {
                System.out.println(s.getName() + " Ошибка активации");
            }
        });
        repository.saveAll(satellites);
    }

    @Transactional
    public void executeMissionsInConstellation(String constellationName){
        List<Satellite> satellites = repository.findAllByConstellationConstellationName(constellationName);
        System.out.println("Выполнение миссий " + constellationName + "\n");

        satellites.forEach(Satellite::performMission);
        repository.saveAll(satellites);
    }


}
