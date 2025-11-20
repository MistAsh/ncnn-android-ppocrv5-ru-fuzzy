package com.tencent.ppocrv5ncnn;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.tencent.ppocrv5ncnn.db.DbManager;
import com.tencent.ppocrv5ncnn.db.Department;
import com.tencent.ppocrv5ncnn.db.Staff;

import java.util.List;
import java.util.stream.Collectors;

public class DepartmentActivity extends Activity {

    private DbManager dbManager;
    private int departmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_department);

        dbManager = new DbManager(this);
        departmentId = getIntent().getIntExtra("departmentId", -1);

        if (departmentId != -1) {
            Department department = dbManager.getDepartmentById(departmentId);
            if (department != null) {
                TextView departmentName = findViewById(R.id.department_name);
                departmentName.setText(department.getName());

                List<Staff> staffList = dbManager.getStaffByDepartment(departmentId);
                ListView staffListView = findViewById(R.id.staff_list);

                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        staffList.stream().map(Staff::getName).collect(Collectors.toList()));

                staffListView.setAdapter(adapter);

                staffListView.setOnItemClickListener((parent, view, position, id) -> {
                    Staff selectedStaff = staffList.get(position);
                    new AlertDialog.Builder(DepartmentActivity.this)
                            .setTitle(selectedStaff.getName())
                            .setMessage(selectedStaff.getInfo())
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                });
            }
        }
    }
}
