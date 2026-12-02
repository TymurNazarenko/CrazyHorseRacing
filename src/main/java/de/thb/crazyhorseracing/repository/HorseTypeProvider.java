package de.thb.crazyhorseracing.repository;

import de.thb.crazyhorseracing.entity.game.Game;
import de.thb.crazyhorseracing.entity.game.HorseType;
import de.thb.crazyhorseracing.entity.Player;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class HorseTypeProvider {
    @Getter
    private List<HorseType> horseTypes;

    @PostConstruct
    public void load() {
        GenericJSONReader JSONReader = new GenericJSONReader();
        List<String> files = JSONReader.getJSONFilesInDirectoryDecorated("./src/main/resources/horses", "HorseTypeProvider");
        horseTypes = JSONReader.parseJSONFiles(files, HorseTypeDTO.class, new HorseTypeDTOMapper(), "HorseTypeProvider");
        System.out.println("Loaded " + horseTypes.size() + " horse types");

        horseTypes.sort(Comparator.comparingLong(HorseType::id));

        if (!horseTypes.isEmpty()) {
            Game.setDefaultHorseType(getHorseById(1));
        }
    }

    public HorseType getHorseById(long id) {
        return horseTypes.stream().filter(h -> h.id() == id).findFirst().orElse(null);
    }
}
