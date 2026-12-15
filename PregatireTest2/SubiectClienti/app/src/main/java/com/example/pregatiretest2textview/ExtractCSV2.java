package com.example.pregatiretest2textview;

import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractCSV2 extends AsyncTask<URL,Void,String> {
    List listaObiecte=new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        try{
            connection = (HttpURLConnection) urls[0].openConnection();
            connection.setRequestMethod("GET");
            InputStream ist= connection.getInputStream();

            InputStreamReader isr= new InputStreamReader(ist);
            BufferedReader br= new BufferedReader(isr);

            String linie=null;
            String rezultat="";

            while((linie=br.readLine())!=null)
            {
                String[] valori=linie.split(",");

                String nume=valori[0].trim();
                String dataContract=valori[1].trim();
                String tipAbonament=valori[2].trim();
                float pret=Float.parseFloat(valori[3].trim());

                boolean extraOptiuni=false;//cu if uri

                Client clientNou= new Client(nume,dataContract,tipAbonament,pret,extraOptiuni);
                listaObiecte.add(clientNou);
                //rezultat+=linie;
            }

            //parsareJSON(rezultat);
            return rezultat;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

}
