
package com.krishan.taskflow;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private EditText taskInput;
    private TextView taskCount;
    private RecyclerView recyclerView;

    private final List<Task> tasks = new ArrayList<>();
    private TaskAdapter adapter;

    private android.content.SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        taskCount = findViewById(R.id.taskCount);
        recyclerView = findViewById(R.id.recyclerView);

        Button addButton = findViewById(R.id.addButton);

        preferences = getSharedPreferences("TaskFlowData", MODE_PRIVATE);

        loadTasks();

        adapter = new TaskAdapter(tasks, () -> {
            saveTasks();
            updateTaskCount();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addTask());

        updateTaskCount();
    }

    private void addTask() {
        String title = taskInput.getText().toString().trim();

        if (title.isEmpty()) {
            taskInput.setError("Enter a task");
            return;
        }

        tasks.add(0, new Task(title, false));
        adapter.notifyItemInserted(0);
        recyclerView.scrollToPosition(0);

        taskInput.setText("");
        saveTasks();
        updateTaskCount();

        Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
    }

    private void saveTasks() {
        JSONArray array = new JSONArray();

        try {
            for (Task task : tasks) {
                JSONObject object = new JSONObject();
                object.put("title", task.getTitle());
                object.put("completed", task.isCompleted());
                array.put(object);
            }

            preferences.edit()
                    .putString("tasks", array.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        String json = preferences.getString("tasks", "[]");

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                tasks.add(new Task(
                        object.getString("title"),
                        object.getBoolean("completed")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateTaskCount() {
        int completed = 0;

        for (Task task : tasks) {
            if (task.isCompleted()) {
                completed++;
            }
        }

        taskCount.setText(completed + " of " + tasks.size() + " tasks completed");
    }
}
