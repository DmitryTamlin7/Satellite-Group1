package satellite.service;



import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import satellite.aspect.LogExecutionTime;
import satellite.domain.Satellite;
import satellite.domain.SatelliteConstellation;
import satellite.dto.EventType;
import satellite.dto.SatelliteEvent;
import satellite.repository.ConstellationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConstellationService {
    private final ConstellationRepository repository;
    private final KafkaProducerService kafkaProducerService;


    @Transactional
    @LogExecutionTime
    public void createAndSaveConstellation(String name){
        if (repository.existsByConstellationName(name)){
            throw new RuntimeException("Группировка с таким именем уже есть");
        }
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        repository.save(constellation);
        System.out.println("Группировка " + constellation.getConstellationName() + " Сохранена в БД");
    }

    @Transactional
    @LogExecutionTime
    public void addSatelliteToGroup(String groupName, Satellite satellite){
        SatelliteConstellation constellation = repository.findByConstellationName(groupName)
                .orElseThrow(() -> new RuntimeException("Группировка не найдена: " + groupName));

        constellation.addSatellite(satellite);
        repository.save(constellation);
    }

    @Transactional
    @LogExecutionTime
    public SatelliteConstellation getConstellation(String name){
        return repository.findByConstellationName(name)
                .orElseThrow(() -> new RuntimeException("Группировки не существует"));
    }

    public List<SatelliteConstellation> getAll(){
        return repository.findAll();
    }

    @Transactional
    @LogExecutionTime
    public void removeConstellation(String name){
        if (!repository.existsByConstellationName(name)){
            throw new RuntimeException("Нет такой группировки нечего удалять");
        }
        repository.deleteByConstellationName(name);
        System.out.println("Группировка " + name + " Удалена");
    }

    @Transactional
    @LogExecutionTime
    public void removeSatellite(String conName, String satName){
        SatelliteConstellation constellation = getConstellation(conName);
        Satellite satelliteToDelete = constellation.getSatellites().stream()
                .filter(s -> s.getName().equals(satName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Спутник не найден в группировке"));
        Long deletedId = satelliteToDelete.getId();
        constellation.getSatellites().remove(satelliteToDelete);
        repository.save(constellation);
        SatelliteEvent event = new SatelliteEvent(
                deletedId,
                satName,
                EventType.DELETED
        );
        kafkaProducerService.sendSatelliteEvent(event);

        System.out.println("Спутник " + satName + " успешно выведен из группировки");
    }

    public String showConstellationStatus(String name) {
        SatelliteConstellation constellation = repository.findByConstellationName(name)
                .orElseThrow(() -> new RuntimeException("Группировка не найдена: " + name));
        StringBuilder sb = new StringBuilder();
        sb.append("=== СТАТУС ГРУППИРОВКИ: ").append(constellation.getConstellationName()).append(" ===\n");
        sb.append("Количество спутников: ").append(constellation.getSatellites().size()).append("\n");

        constellation.getSatellites().forEach(s ->
                sb.append(s.getBaseDetails()).append("\n")
        );
        return sb.toString();
    }
}


