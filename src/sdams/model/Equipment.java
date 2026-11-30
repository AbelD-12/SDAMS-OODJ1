package sdams.model;

import sdams.enums.EquipmentCondition;
import sdams.util.Storable;

/**
 * Represents one item in the equipment inventory.
 */
public class Equipment implements Storable {

    private final String equipId;
    private final String name;
    private final String category;
    private final int quantity;
    private final EquipmentCondition condition;

    public Equipment(String id, String name, int quantity,
                     EquipmentCondition condition) {
        this(id, name, "", quantity, condition);
    }

    public Equipment(String id, String name, String category, int quantity,
                     EquipmentCondition condition) {
        this.equipId = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.condition = condition;
    }

    public String getId() {
        return equipId;
    }

    public String getEquipId() {
        return equipId;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public String toFileString() {
        return String.join("|", equipId, name, Integer.toString(quantity), condition.name(), category);
    }

    public static Equipment fromFileString(String line) {
        String[] fields = line.split("\\|", -1);

        if (fields.length != 4 && fields.length != 5) {
            throw new IllegalArgumentException("Invalid equipment record.");
        }

        return new Equipment(
                fields[0],
                fields[1],
                fields.length == 5 ? fields[4] : "",
                Integer.parseInt(fields[2]),
                EquipmentCondition.valueOf(fields[3])
        );
    }

    public String toString() {
        return toFileString();
    }
}