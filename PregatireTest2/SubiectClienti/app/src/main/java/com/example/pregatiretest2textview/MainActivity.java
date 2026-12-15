package com.example.pregatiretest2textview;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    TextView tvRezultat;
    TextView tvDespre;
    List<Client> listaClienti = new ArrayList<>();
    public static final String URL_FISIER="https://pastebin.com/raw/bm3Sk7cv";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvRezultat=findViewById(R.id.tvRezultat);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu,menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId()==R.id.opt_incarca)
        {
            //TODO 4.
            Toast.makeText(this, "Incarcare in Lista", Toast.LENGTH_SHORT).show();
            incarcaFisierLista();
            return true;
        }
        else if(item.getItemId()==R.id.opt_save)
        {
            Toast.makeText(this, "Salvare in BD", Toast.LENGTH_SHORT).show();
            //TODO 5.
            saveBD();
            return true;
        }
        else if(item.getItemId()==R.id.opt_sort)
        {
            //TODO 6.
            ClientiDB database = ClientiDB.getInstanta(getApplicationContext());
            List<Client> listaSortata= database.getClientDao().getAllSorted();

            String rez="";

            for (int i = 0; i < listaSortata.size(); i++)
            {
             rez=rez+listaSortata.get(i).toString()+"\n\n";
            }

            tvRezultat.setText(rez);


            return true;
        }
        else if(item.getItemId()==R.id.opt_despre)
        {
            //TODO 5. -- PORNIRE DESPRE
            Intent intent=new Intent(MainActivity.this,DespreActivity.class);
            startActivity(intent);

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void saveBD()
    {
       ClientiDB database = ClientiDB.getInstanta(getApplicationContext()); //creez instanta DB
       database.getClientDao().insert(listaClienti);//prin interfata apelez insertul

        Toast.makeText(this, "Am salvat "+ listaClienti.size()+" Elemente in DB", Toast.LENGTH_SHORT).show();
    }

    //DACA AVEAM CSV faceam EXACT LA FEL dar cu CSV in loc de JSON ofc
    private void incarcaFisierLista() {
     // @SuppressLint("StaticFieldLeak")->asta nu trebuie, da ca sa nu mai fie galben si ascunde
        @SuppressLint("StaticFieldLeak")
        ExtractJSON taskJSON= new ExtractJSON() {

            @Override
            protected void onPostExecute(String s) //postexecute ca sa se realizeze dupa blocul try cand am datele deja
            {
                listaClienti.clear(); //Golesc lista de ce era inainte in ea
                listaClienti.addAll(this.listaObiecte); //adaug toate elementele citite din CSV/JSON

                Toast.makeText(MainActivity.this, "Am incarcat "+ listaClienti.size()+" Obiecte", Toast.LENGTH_SHORT).show();
                //Afisare in textView

//                String rezultat="";
//                for (int i = 0; i <listaClienti.size() ; i++) {
//                    rezultat=rezultat+listaClienti.get(i).toString()+"\n\n";
//                }
//
//                tvRezultat.setText(rezultat);A
            }
        };

        try{
            taskJSON.execute(new URL(URL_FISIER));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


}
//
//tvRezultate.setText("text);
//
//// CAZ B: Dacă subiectul cere ListView în loc de TextView:
//ArrayAdapter<Student> adapter = new ArrayAdapter<>(
//        getApplicationContext(),
//        android.R.layout.simple_list_item_1,
//        listaDinDB
//);
//
//        listView.setAdapter(adapter);
