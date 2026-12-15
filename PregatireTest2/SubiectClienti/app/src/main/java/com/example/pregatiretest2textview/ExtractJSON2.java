package com.example.pregatiretest2textview;

import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractJSON2 extends AsyncTask<URL,Void,String> {
    List<Client> listaObiecte= new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
         try{
             connection = (HttpURLConnection) urls[0].openConnection();
             connection.setRequestMethod("GET");
             InputStream ist= connection.getInputStream();

             InputStreamReader isr = new InputStreamReader(ist);
             BufferedReader br=new BufferedReader(isr);

             String linie=null;
             String rezultat="";

             while((linie=br.readLine())!=null)
             {
                 rezultat+=linie;
             }

             parsareJSON(rezultat);

             return rezultat;

         } catch (Exception e) {
             throw new RuntimeException(e);
         }
    }

    public void parsareJSON(String jsonStr)
    {
        try{
            JSONObject jsonObject = new JSONObject(jsonStr);
            JSONArray jsonArray = jsonObject.getJSONArray("clienti");

            for (int i = 0; i < jsonArray.length(); i++)
            {
                JSONObject obj = jsonArray.getJSONObject(i);

                String nume=obj.getString("Nume");
                String dataContract=obj.getString("DataContract");
                String tipAbonament=obj.getString("TipAbonament");
                float pret=Float.parseFloat(obj.getString("Pret"));

                boolean extraOptiuni=false;
                if(obj.getString("ExtraOptiuni")=="DA") extraOptiuni = true;
                if(obj.getString("ExtraOptiuni")=="NU") extraOptiuni = false;

                Client clientNou= new Client(nume,dataContract,tipAbonament,pret,extraOptiuni);
                listaObiecte.add(clientNou);
            }

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }


    }
}
