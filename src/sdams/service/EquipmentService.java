package sdams.service;

import sdams.enums.EquipmentCondition;
import sdams.model.Equipment;
import sdams.util.IdGenerator;
import sdams.util.InvalidInputException;

import java.util.List;
import java.util.Locale;

public class EquipmentService extends BaseService<Equipment> {

    protected String getFileName() {
        return "data/equipment.txt";
    }

    protected Equipment parse(String line) {
        return Equipment.fromFileString(line);
    }

    public void addEquipment(String name, int quantity, EquipmentCondition condition) {
        addEquipment(name, "", quantity, condition);
    }

    public void addEquipment(String name, String category, int quantity,
                             EquipmentCondition condition) {
        String id = IdGenerator.next("EQP", getFileName());
        add(new Equipment(id, name, category, quantity, condition));
    }

    public void updateEquipment(String id, String name, int quantity,
                                EquipmentCondition condition) {
        Equipment existing = requireEquipment(id);
        updateEquipment(id, name, existing.getCategory(), quantity, condition);
    }

    public void updateEquipment(String id, String name, String category, int quantity,
                                EquipmentCondition condition) {
        update(new Equipment(id, name, category, quantity, condition));
    }

    @Override
    public void add(Equipment equipment) {
        super.add(validate(equipment, null));
    }

    @Override
    public void update(Equipment equipment) {
        requireEquipment(equipment.getId());
        super.update(validate(equipment, equipment.getId()));
    }

    @Override
    public List<Equipment> search(String idOrName) {
        String term = idOrName == null ? "" : idOrName.strip().toLowerCase(Locale.ROOT);
        return getAll().stream()
                .filter(item -> item.getId().toLowerCase(Locale.ROOT).contains(term)
                        || item.getName().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    public List<Equipment> getLowStock(int threshold) {
        return getAll().stream().filter(item -> item.getQuantity() < threshold).toList();
    }

    private Equipment requireEquipment(String id) {
        Equipment item = getById(id);
        if (item == null) {
            throw new InvalidInputException("Equipment item not found.");
        }
        return item;
    }

    private Equipment validate(Equipment equipment, String currentId) {
        String name = equipment.getName();
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Enter an equipment name.");
        }
        String category = equipment.getCategory() == null ? "" : equipment.getCategory();
        if (hasInvalidCharacters(name) || hasInvalidCharacters(category)) {
            throw new InvalidInputException("Use single-line names and categories without the | character.");
        }
        if (equipment.getQuantity() < 0) {
            throw new InvalidInputException("Quantity must be zero or more.");
        }
        if (equipment.getCondition() == null) {
            throw new InvalidInputException("Select an equipment condition.");
        }
        String cleanName = name.strip();
        for (Equipment item : getAll()) {
            if (item.getId().equals(currentId)) {
                continue;
            }
            if (item.getId().equals(equipment.getId())) {
                throw new InvalidInputException("Equipment ID is already in use.");
            }
            if (item.getName().strip().equalsIgnoreCase(cleanName)) {
                throw new InvalidInputException("An equipment item already uses that name.");
            }
        }
        return new Equipment(equipment.getId(), cleanName, category.strip(),
                equipment.getQuantity(), equipment.getCondition());
    }

    private boolean hasInvalidCharacters(String value) {
        return value.contains("|") || value.contains("\n") || value.contains("\r");
    }
}
