package com.example.pregatiretest2textview;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

//o sa scriu cum ar arata main pentru varainta cu butoane nu cu meniu
public class DespreActivity extends AppCompatActivity {


    List<Client> listaClienti= new ArrayList<>();
    //declar global si l;istview si textview
    ListView listView;

    TextView tvDespre;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_despre);

        //DECLAR BUTOANELE
        Button btnIncarca=findViewById(R.id.btnIncarca);
        Button btnSave=findViewById(R.id.btnSave);
        Button btnIncarcaDB=findViewById(R.id.btnIncarcaDB);
        Button btnDespre=findViewById(R.id.btnDespre);

        tvDespre=findViewById(R.id.tvDespre);
        int numarClienti;
        ClientiDB database= ClientiDB.getInstanta(getApplicationContext());
        numarClienti=database.getClientDao().getTotalCount();
        String rez="";
        rez=rez+numarClienti;
        tvDespre.setText(rez);

        //onClickListenere
        btnIncarca.setOnClickListener(v -> {
            //4
            Toast.makeText(this, "Incarcare din JSON", Toast.LENGTH_SHORT).show();
//            incarcareJSON();
        });
        btnSave.setOnClickListener(v -> {

        });
        btnIncarcaDB.setOnClickListener(v -> {

        });
        btnDespre.setOnClickListener(v -> {
            Intent intent = new Intent(DespreActivity.this,MainActivity.class);
            startActivity(intent);
        });

//       listView = findViewById(R.id.listView);

    }

    private void incarcareJSON() {
        ExtractJSON taskJSON = new ExtractJSON() {
            @Override
            protected void onPostExecute(String s) {
                listaClienti.clear();
                listaClienti.addAll(this.listaObiecte);


                //afisare ListView
                ArrayAdapter<Client> adapter = new ArrayAdapter<>(getApplicationContext(), android.R.layout.simple_list_item_1,listaClienti);
                listView.setAdapter(adapter);

                Toast.makeText(DespreActivity.this, "Incarcat "+listaClienti.size()+ " Clienti", Toast.LENGTH_SHORT).show();

            }
        };

        try {
            taskJSON.execute(new URL("https://pastebin.com/raw/bm3Sk7cv"));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


}