package com.tencent.ppocrv5ncnn.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class DbManager {
    private DatabaseHelper dbHelper;

    public DbManager(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void addDepartment(String name) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_DEPARTMENT_NAME, name);
        db.insert(DatabaseHelper.TABLE_DEPARTMENTS, null, values);
        db.close();
    }

    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_DEPARTMENTS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_DEPARTMENT_ID));
                String name = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_DEPARTMENT_NAME));
                departments.add(new Department(id, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return departments;
    }

    public int getDepartmentsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT count(*) FROM " + DatabaseHelper.TABLE_DEPARTMENTS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public Department getDepartmentById(int departmentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_DEPARTMENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(departmentId)};
        Cursor cursor = db.query(DatabaseHelper.TABLE_DEPARTMENTS, null, selection, selectionArgs, null, null, null);

        Department department = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_DEPARTMENT_ID));
            String name = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_DEPARTMENT_NAME));
            department = new Department(id, name);
        }
        cursor.close();
        db.close();
        return department;
    }

    public void addStaff(String name, String info, int departmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_STAFF_NAME, name);
        values.put(DatabaseHelper.COLUMN_STAFF_INFO, info);
        values.put(DatabaseHelper.COLUMN_STAFF_DEPARTMENT_ID, departmentId);
        db.insert(DatabaseHelper.TABLE_STAFF, null, values);
        db.close();
    }

    public List<Staff> getStaffByDepartment(int departmentId) {
        List<Staff> staffList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_STAFF_DEPARTMENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(departmentId)};
        Cursor cursor = db.query(DatabaseHelper.TABLE_STAFF, null, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID));
                String name = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_STAFF_NAME));
                String info = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_STAFF_INFO));
                staffList.add(new Staff(id, name, info, departmentId));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return staffList;
    }
}
