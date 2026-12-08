package com.example.modeltest3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

public class AddActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);
        Intent intent =getIntent();

        EditText etNume = findViewById(R.id.etNume);
        EditText etPret = findViewById(R.id.etPret);
        EditText etLungime=findViewById(R.id.etLungime);
        EditText etLatime=findViewById(R.id.etLatime);
        RadioGroup radioGroup=findViewById(R.id.radioGroup);
        Button btnAdauga = findViewById(R.id.btnAdauga);


        btnAdauga.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                if(etNume.getText().toString().trim().isEmpty())
                {
                    etNume.setError("Nu GOL!");
                }
                else if(etPret.getText().toString().trim().isEmpty())
                {
                    etPret.setError("Nu GOL!");
                }
                else if(etLungime.getText().toString().trim().isEmpty())
                {
                    etLungime.setError("Nu GOL!");
                }
                else if(etLatime.getText().toString().trim().isEmpty())
                {
                    etLatime.setError("Nu GOL!");

                }
                else
                {
                   String nume = etNume.getText().toString();
                   float pret=Float.parseFloat(etPret.getText().toString());
                   int lungime=Integer.parseInt(etLungime.getText().toString());
                   int latime=Integer.parseInt(etLatime.getText().toString());

                   boolean isSport=false;
                   if(radioGroup.getCheckedRadioButtonId()==R.id.rbDa)
                   {
                       isSport=true;
                   }

                   Masina masinaNoua = new Masina(nume,pret,lungime,latime,isSport);
                   intent.putExtra("masinaNoua",masinaNoua);
                   setResult(RESULT_OK,intent);
                   finish();

                }

            }
        });


    }
}