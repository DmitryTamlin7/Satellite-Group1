package satellite.service;


import org.springframework.stereotype.Service;
import satellite.aspect.LogExecutionTime;
import satellite.domain.Satellite;
import satellite.domain.SatelliteConstellation;
import satellite.repository.ConstellationRepository;

@Service
public class ConstellationService {
    private final ConstellationRepository repository;

    public ConstellationService(ConstellationRepository repository) {
        this.repository = repository;
    }

    public void createAndSaveConstellation(String name){
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        repository.addConstellation(constellation);
    }

    @LogExecutionTime
    public void addSatelliteToConstellation(String constellationName, Satellite satelite) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        constellation.addSatellite(satelite);
        System.out.printf("Добавлен спутник %s в Группировку %s \n",
                satelite.getName(),
                constellation.getConstellationName());
    }


    @LogExecutionTime
    public void executeConstellationMission(String name){
        SatelliteConstellation constellation = repository.getConstellation(name);
        if (constellation != null) {
            System.out.println("\n=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: " + name + " ===") ;
            constellation.executeAllMission();
        } else {
            System.out.printf("Предупреждение: Группировка %s не найдена. Миссия отменена.\n", name);
        }
    }

    @LogExecutionTime
    public void activateAllSatellite(String constellationName){
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.printf("\nАктивация Спутников в Группировке %s ", constellation.getConstellationName());
        for (Satellite satelite : constellation.getSatelites()){
            satelite.activate();
        }
    }

    @LogExecutionTime
    public void showConstellationStatus(String constellationName){
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.printf("\n===СТАТУС ГРУППИРОВКИ: %s ====\n", constellation.getConstellationName());
        System.out.printf("Колличество спутников: %s\n", constellation.getSatelites().size());
        for (Satellite satelite : constellation.getSatelites()){
            System.out.println(satelite.getBaseDetails());
        }
    }

    @LogExecutionTime
    public void showConstellationStatus(SatelliteConstellation constellation) {
        System.out.printf("\n=== СТАТУС ГРУППИРОВКИ: %s ====\n", constellation.getConstellationName());
        System.out.printf("Количество спутников: %s\n", constellation.getSatelites().size());
        for (Satellite satellite : constellation.getSatelites()) {
            System.out.println(satellite.getBaseDetails());
        }
    }

    @LogExecutionTime
    public void removeSatellite(String conName, String satName){
        var constelation = repository.getConstellation(conName);
        if (constelation == null){
            throw new RuntimeException("Нет группировки с таким названием");
        }
        boolean removed = constelation.getSatelites().removeIf(s -> s.getName().equals(satName));
        if (removed) {
            System.out.printf(" Спутник %s успешно выведен из состава группировки %s\n",
                    satName, conName);
        } else {
            System.out.printf("Спутник %s не найден в группировке %s\n",
                    satName, conName);
            throw new RuntimeException("Спутник не найден");
        }
        System.out.println("Спутник " + satName + " выведен из эксплуатации в " + conName);
    }
}
