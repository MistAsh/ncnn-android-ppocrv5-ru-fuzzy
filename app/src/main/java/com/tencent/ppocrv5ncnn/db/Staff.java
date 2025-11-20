package com.tencent.ppocrv5ncnn.db;

public class Staff {
    private int id;
    private String name;
    private String info;
    private int departmentId;

    public Staff(int id, String name, String info, int departmentId) {
        this.id = id;
        this.name = name;
        this.info = info;
        this.departmentId = departmentId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getInfo() {
        return info;
    }

    public int getDepartmentId() {
        return departmentId;
    }
}
