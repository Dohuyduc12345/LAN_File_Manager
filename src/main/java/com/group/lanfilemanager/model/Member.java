package com.group.lanfilemanager.model;

import java.util.ArrayList;
import java.util.List;

public class Member extends User {
    // Quan hệ sở hữu 1-1 với PersonalStorage và truy cập 0..* - 1..* với SharedStorage
    private PersonalStorage personalStorage;
    private List<SharedStorage> accessibleSharedStorages = new ArrayList<>();

    public Member() {
        super();
    }

    public Member(int id, String username, String password, boolean isLocked) {
        super(id, username, password, isLocked);
    }

    public PersonalStorage getPersonalStorage() { return personalStorage; }
    public void setPersonalStorage(PersonalStorage personalStorage) { this.personalStorage = personalStorage; }

    public List<SharedStorage> getAccessibleSharedStorages() { return accessibleSharedStorages; }
}