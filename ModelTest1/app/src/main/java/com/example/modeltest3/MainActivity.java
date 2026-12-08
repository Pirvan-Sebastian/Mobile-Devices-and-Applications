package com.example.modeltest3;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_ADD = 100;
   List<Masina> listaMasini = new ArrayList<>();

    //-------------------------Option Menu ---------------------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu,menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId()==R.id.op_add)
        {
            Intent intent = new Intent(getApplicationContext(),AddActivity.class);
            startActivityForResult(intent,REQUEST_CODE_ADD);
            return true;
        }
        else if(item.getItemId()==R.id.op_view)
        {
            Intent intent = new Intent(getApplicationContext(), ViewActivity.class);
            intent.putExtra("listaMasini",(ArrayList<Masina>) listaMasini);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

//-------------------------Adaug masina noua din AddActivity in lisa de masini ---------------------------
    //Iau extra din AddActivity
    //data este intent ul primit practic
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode==RESULT_OK && data!=null)
        {
            Masina masina = (Masina) data.getSerializableExtra("masinaNoua");

            if(masina!=null)
            {
                listaMasini.add(masina);
                Toast.makeText(this, "Masina adaugata cu Succes!", Toast.LENGTH_SHORT).show();
            }
        }
    }
//-----------------------AFISARE MAIN--------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Masina masinaTest = new Masina("Test",1000,255,255,true);
        listaMasini.add(masinaTest);

        ListView listViewMain = findViewById(R.id.lwMain);
        if(listaMasini!=null)
        {
            ArrayAdapter<Masina> adapterMain = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaMasini);
           listViewMain.setAdapter(adapterMain);
        }


    }
}