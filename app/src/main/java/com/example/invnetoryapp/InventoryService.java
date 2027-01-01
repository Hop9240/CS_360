package com.example.invnetoryapp;

import java.util.ArrayList;

public class InventoryService {
    private final ArrayList<InventoryList> lists = new ArrayList<>();

    public void addInventoryItem(InventoryList newItem) {
        lists.add(newItem);
    }

    public ArrayList<InventoryList> getLists() {
        return lists;
    }
}

class InventoryList {
    private final long rowId;
    private final String materialName;
    private final String materialId;
    private final int materialQuantity;

    public InventoryList( long rowId, String materialName, String materialId, int materialQuantity) {
        this.rowId = rowId;
        this.materialName = materialName;
        this.materialId = materialId;
        this.materialQuantity = materialQuantity;
    }

    public String getMaterialName() {
        return materialName;
    }

    public String getMaterialId() {
        return materialId;
    }

    public int getMaterialQuantity() {
        return materialQuantity;
    }
    public long getRowId(){
        return rowId;
    }
}
