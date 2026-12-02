package model;

import model.resources.Cargo;
import model.resources.ResourceType;

//sets up amount of resources based on difficulty
public class CargoPreset {
    public static Cargo create(GamePreset preset){
        Cargo cargo = new Cargo();

        if (preset == GamePreset.EXPEDITION) {
            cargo.add(ResourceType.RATIONS, 280);
            cargo.add(ResourceType.FUEL, 260);
            cargo.add(ResourceType.OXYGEN, 280);
            cargo.add(ResourceType.PARTS, 30);
            cargo.add(ResourceType.CREDITS, 250);
        } else if (preset == GamePreset.SETTLER) {
            cargo.add(ResourceType.RATIONS, 180);
            cargo.add(ResourceType.FUEL, 160);
            cargo.add(ResourceType.OXYGEN, 180);
            cargo.add(ResourceType.PARTS, 15);
            cargo.add(ResourceType.CREDITS, 120);
        } else if (preset == GamePreset.MERCENARY) {
            cargo.add(ResourceType.RATIONS, 110);
            cargo.add(ResourceType.FUEL, 90);
            cargo.add(ResourceType.OXYGEN, 110);
            cargo.add(ResourceType.PARTS, 10);
            cargo.add(ResourceType.CREDITS, 40);
        }
        return cargo;
    }
}
