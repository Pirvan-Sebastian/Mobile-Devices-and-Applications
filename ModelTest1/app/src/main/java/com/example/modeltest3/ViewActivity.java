package com.example.modeltest3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ViewActivity extends AppCompatActivity {

    List<Masina> listaMasini = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view);

        Intent intent = getIntent();
        ListView listView = findViewById(R.id.listView1);

        if(intent.hasExtra("listaMasini"))
        {
            listaMasini = (List<Masina>) intent.getSerializableExtra("listaMasini");
            ArrayAdapter<Masina> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,listaMasini);
            listView.setAdapter(adapter);
        }


//----------------On click toString()-------------------------------------

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Masina masina = listaMasini.get(position);
                Toast.makeText(ViewActivity.this, masina.toString2(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}