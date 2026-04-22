package satellite.repository;

import org.springframework.stereotype.Service;
import satellite.domain.SatelliteConstellation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class ConstellationRepository {

    private final Map<String, SatelliteConstellation> constellations = new HashMap<>();

    public void addConstellation(SatelliteConstellation constellation) {
        constellations.put(constellation.getConstellationName(), constellation);
        System.out.println("Созранена группировка: " + constellation.getConstellationName());
    }

    public SatelliteConstellation getConstellation(String name){
        SatelliteConstellation constellation = constellations.get(name);
        if (constellation == null){
            throw new RuntimeException("Группировка не найдена: " + name);
        }
        return constellation;
    }

    public Optional<SatelliteConstellation> findByName(String name) {
        return Optional.ofNullable(constellations.get(name));
    }



    public Map<String, SatelliteConstellation> getAllConstellation(){
        return new HashMap<>(constellations);
    }

    public boolean containsConstellation(String name){
        return constellations.containsKey(name);
    }

    public void removeConstellation(String name) {
        constellations.remove(name);
        System.out.println("Удалена Группировка: " + name);
    }


}
